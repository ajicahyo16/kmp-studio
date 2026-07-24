package studio.app


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.coroutines.launch
import studio.context.ContextFormat
import studio.context.PromptContextExporter
import kotlinx.coroutines.delay
import studio.core.environment.AnimationScenario
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import studio.canvas.StudioCanvas
import studio.inspector.StudioInspector
import studio.sidebar.StudioSidebar
import studio.core.environment.RuntimeEnvironment
import studio.core.environment.CameraMock
import studio.core.environment.LocationMock
import studio.core.environment.SensorState
import studio.state.StudioStateHolder
import studio.state.StudioEventLogger
import studio.state.PreferencesStudioSettingsStore
import studio.state.InspectorDock
import studio.screenshot.ScreenshotController
import studio.devices.DeviceSetRegistry
import studio.devices.CalibratedProfileController
import studio.registry.StudioRegistry
import studio.core.api.DefaultStudioPreviewHost
import studio.core.api.StudioPreviewHost
import studio.control.StudioControlBridge
import studio.control.StudioControlServer
import studio.scenario.InteractionScenarioManager
import studio.error.StudioErrorChannel
import studio.error.StudioErrorWebSocketServer
import studio.error.StudioRuntimeError
import studio.context.ContextArtifacts
import studio.context.ContextMatrixSummary
import studio.matrix.MatrixCellStatus

@Composable
fun UiStudioApp(
    registry: StudioRegistry,
    previewHost: StudioPreviewHost = DefaultStudioPreviewHost,
) {
    val settingsStore = remember(registry) { PreferencesStudioSettingsStore(registry = registry) }
    val stateHolder = remember(registry) { StudioStateHolder(registry, settingsStore.load(), settingsStore::save) }
    val eventLogger = remember { StudioEventLogger() }
    val screenshotController = remember { ScreenshotController() }
    val snapshotController = remember { studio.semantic.SnapshotController() }
    val profileController = remember { CalibratedProfileController() }
    val errorChannel = remember { StudioErrorChannel() }
    val controlBridge = remember(registry) {
        StudioControlBridge(
            registry,
            stateHolder,
            eventLogger,
            screenshotController,
            snapshotController,
            errorsProvider = { errorChannel.history },
        )
    }
    val interactionScenarioManager = remember(controlBridge) {
        InteractionScenarioManager(controlBridge, eventLogger)
    }
    val controlServer = remember(controlBridge, interactionScenarioManager) {
        StudioControlServer(
            commandHandler = { command, args ->
                val response = errorChannel.handle(command, args)
                    ?: interactionScenarioManager.handle(command, args)
                    ?: controlBridge.execute(command, args)
                if (response.status >= 500) {
                    errorChannel.publish(StudioRuntimeError(
                        type = "ControlApiError",
                        exception = "CommandFailure",
                        message = "$command: ${response.body}",
                    ))
                }
                response
            },
            stateProvider = controlBridge::stateJson,
            catalogProvider = controlBridge::catalogJson,
            eventsProvider = controlBridge::eventsJson,
            errorsProvider = errorChannel::jsonArray,
            snapshotProvider = controlBridge::snapshot,
            inspectionProvider = controlBridge::inspectionResponse,
            violationsProvider = controlBridge::designChecksResponse,
            contextProvider = controlBridge::contextResponse,
            matrixProvider = controlBridge::matrixResponse,
        )
    }
    val errorWebSocketServer = remember(errorChannel) { StudioErrorWebSocketServer(errorChannel) }
    DisposableEffect(controlServer, errorWebSocketServer) {
        controlServer.start()
        errorWebSocketServer.start()
        onDispose {
            errorWebSocketServer.close()
            controlServer.close()
        }
    }
    val state = stateHolder.state

    fun currentPromptContext() = PromptContextExporter.build(
        screen = stateHolder.state.selectedScreenId,
        previewState = stateHolder.state.selectedPreviewStateId,
        device = stateHolder.state.selectedDeviceId,
        theme = if (stateHolder.state.darkTheme) "dark" else "light",
        fontScale = stateHolder.state.fontScale,
        inspection = snapshotController.inspectionSnapshot(),
        diagnostics = snapshotController.latestDesignChecks,
        events = eventLogger.events,
        errors = errorChannel.history,
        artifacts = ContextArtifacts(
            snapshotPath = snapshotController.latestExportPath,
            screenshotPath = screenshotController.result?.currentPath,
            baselinePath = screenshotController.result?.baselinePath,
            differencePath = screenshotController.result?.differencePath,
        ),
        matrix = ContextMatrixSummary(
            runId = controlBridge.matrix.runId,
            running = controlBridge.matrix.running,
            completedCells = controlBridge.matrix.completedCells,
            totalCells = controlBridge.matrix.totalCells,
            warningCells = controlBridge.matrix.result?.cells?.count { it.status == MatrixCellStatus.Warning } ?: 0,
            errorCells = controlBridge.matrix.result?.cells?.count { it.status == MatrixCellStatus.Error || it.status == MatrixCellStatus.ExecutionError } ?: 0,
            cancelled = controlBridge.matrix.result?.cancelled ?: false,
        ),
    )

    val scenarioCoroutineScope = rememberCoroutineScope()
    var scenarioJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    fun playScenario(scenario: AnimationScenario) {
        scenarioJob?.cancel()
        scenarioJob = scenarioCoroutineScope.launch {
            try {
                eventLogger.log("Scenario Runner", "Starting scenario: ${scenario.name}")
                stateHolder.setSelectedScenarioId(scenario.id)
                stateHolder.setScenarioRunning(true)
                stateHolder.selectPreviewState(scenario.initialStateId)
                stateHolder.setScenarioStepIndex(-1)
                stateHolder.clearScenarioAction()
                
                // Deterministic restart key increment
                stateHolder.triggerAnimationRestart()

                for ((index, step) in scenario.steps.withIndex()) {
                    delay(step.delayMs)
                    stateHolder.setScenarioStepIndex(index)
                    eventLogger.log("Scenario Runner", "Executing Step $index [Action: ${step.action}]")
                    stateHolder.triggerScenarioAction(step.action)

                    if (step.checkpointName != null) {
                        // Capture checkpoint
                        delay(100) // allow UI thread to dispatch recomposition
                        screenshotController.requestCapture()
                        eventLogger.log("Scenario Runner", "Capture requested for checkpoint: ${step.checkpointName}")
                    }
                }

                // Completed
                stateHolder.setScenarioStepIndex(scenario.steps.size)
                val finalState = scenario.expectedFinalStateId
                if (finalState != null) {
                    delay(300)
                    stateHolder.selectPreviewState(finalState)
                }
                eventLogger.log("Scenario Runner", "Scenario '${scenario.name}' completed successfully.")
            } catch (e: Exception) {
                eventLogger.log("Scenario Runner", "Error during execution: ${e.message}")
            } finally {
                stateHolder.setScenarioRunning(false)
                stateHolder.clearScenarioAction()
            }
        }
    }

    MaterialTheme(
        colorScheme = if (state.darkTheme) darkColorScheme() else lightColorScheme(),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEvent { handleShortcut(it, stateHolder) },
        ) {
            Column {
                Row(
                    modifier = Modifier.height(56.dp).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("KMP UI Studio", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${state.selectedScreenId} · ${state.selectedDeviceId}",
                        modifier = Modifier.weight(1f).padding(horizontal = 20.dp),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Button(onClick = stateHolder::requestSearch) { Text("Search") }
                    Button(
                        onClick = stateHolder::resetPreview,
                        modifier = Modifier.padding(start = 8.dp),
                    ) { Text("Reset") }
                    Button(
                        onClick = { stateHolder.setMultiDeviceMode(!state.multiDeviceMode) },
                        modifier = Modifier.padding(start = 8.dp),
                    ) { Text(if (state.multiDeviceMode) "Multi" else "Single") }
                    Button(
                        onClick = screenshotController::requestCapture,
                        modifier = Modifier.padding(start = 8.dp),
                    ) { Text("Capture") }
                    Button(
                        onClick = snapshotController::requestCapture,
                        modifier = Modifier.padding(start = 8.dp),
                    ) { Text("Snapshot") }
                }
                Row(modifier = Modifier.weight(1f)) {
                    if (state.sidebarCollapsed) {
                        Surface(
                            modifier = Modifier.width(52.dp).fillMaxHeight().padding(6.dp),
                            shape = RoundedCornerShape(16.dp),
                            tonalElevation = 3.dp,
                        ) {
                            Box(Modifier.fillMaxSize()) {
                                Button(
                                    onClick = { stateHolder.setSidebarCollapsed(false) },
                                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp),
                                ) { Text("›") }
                            }
                        }
                    } else {
                        Box(Modifier.width(state.sidebarWidthDp.dp).fillMaxHeight()) {
                            StudioSidebar(
                                registry = registry,
                                selectedScreenId = state.selectedScreenId,
                                searchRequestKey = state.searchRequestKey,
                                onScreenSelected = stateHolder::selectScreen,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Button(
                                onClick = { stateHolder.setSidebarCollapsed(true) },
                                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
                            ) { Text("‹") }
                            Box(
                                Modifier
                                    .align(Alignment.CenterEnd)
                                    .width(6.dp)
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                                    .pointerInput(Unit) {
                                        detectHorizontalDragGestures { _, dragAmount ->
                                            stateHolder.setSidebarWidth(stateHolder.state.sidebarWidthDp + dragAmount / density)
                                        }
                                    },
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            StudioCanvas(
                            registry = registry,
                            previewHost = previewHost,
                            selectedScreenId = state.selectedScreenId,
                            selectedPreviewStateId = state.selectedPreviewStateId,
                            selectedDeviceId = state.selectedDeviceId,
                            selectedDeviceIds = state.selectedDeviceIds,
                            multiDeviceMode = state.multiDeviceMode,
                            orientation = state.orientation,
                            scale = state.scale,
                            fitToCanvas = state.fitToCanvas,
                            canvasOffsetX = state.canvasOffsetX,
                            canvasOffsetY = state.canvasOffsetY,
                            showDeviceFrame = state.showDeviceFrame,
                            showSafeArea = state.showSafeArea,
                            showSystemBars = state.showSystemBars,
                            showGrid = state.showGrid,
                            keyboardVisible = state.keyboardVisible,
                            keyboardHeightDp = state.keyboardHeightDp,
                            keyboardBehavior = state.keyboardBehavior,
                            fontScale = state.fontScale,
                            locale = state.locale,
                            darkTheme = state.darkTheme,
                            materialYouEnabled = state.materialYouEnabled,
                            materialYouSeedArgb = state.materialYouSeedArgb,
                            materialYouStyle = state.materialYouStyle,
                            materialYouContrast = state.materialYouContrast,
                            accessibilityFilter = state.accessibilityFilter,
                            showTouchTargets = state.showTouchTargets,
                            showTextDiagnostics = state.showTextDiagnostics,
                            reduceMotion = state.reduceMotion,
                            animationPlaying = state.animationPlaying,
                            animationDurationMultiplier = state.animationDurationMultiplier,
                            animationRefreshRateHz = state.animationRefreshRateHz,
                            animationRestartKey = state.animationRestartKey,
                            scenarioRunning = state.scenarioRunning,
                            selectedScenarioId = state.selectedScenarioId,
                            scenarioStepIndex = state.scenarioStepIndex,
                            runtimeEnvironment = RuntimeEnvironment(
                                lifecycle = state.simulatedLifecycle,
                                cameraPermission = state.simulatedCameraPermission,
                                locationPermission = state.simulatedLocationPermission,
                                camera = CameraMock(
                                    isAvailable = state.simulatedCameraAvailable
                                ),
                                location = LocationMock(
                                    isAvailable = state.simulatedLocationAvailable,
                                    latitude = state.simulatedLatitude,
                                    longitude = state.simulatedLongitude
                                ),
                                sensors = SensorState(
                                    roll = state.simulatedRoll,
                                    pitch = state.simulatedPitch,
                                    yaw = state.simulatedYaw,
                                    accelerometerX = state.simulatedAccelerometerX,
                                    accelerometerY = state.simulatedAccelerometerY,
                                    accelerometerZ = state.simulatedAccelerometerZ,
                                    isProximityNear = state.simulatedProximityNear
                                ),
                                network = state.simulatedNetwork,
                                keyboardVisible = state.keyboardVisible
                            ),
                            previewInstanceKey = state.previewInstanceKey,
                            onEvent = eventLogger::log,
                            screenshotController = screenshotController,
                            snapshotController = snapshotController,
                            errorChannel = errorChannel,
                            onCanvasZoomChanged = stateHolder::setScale,
                            onCanvasPan = stateHolder::panCanvas,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .align(
                                    if (state.inspectorDock == InspectorDock.Right) {
                                        Alignment.CenterEnd
                                    } else {
                                        Alignment.CenterStart
                                    },
                                )
                                .padding(16.dp)
                                .width(if (state.inspectorCollapsed) 52.dp else state.inspectorWidthDp.dp)
                                .fillMaxHeight(),
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                                tonalElevation = 6.dp,
                                shadowElevation = 12.dp,
                            ) {
                                if (state.inspectorCollapsed) {
                                    Box(Modifier.fillMaxSize()) {
                                        Button(
                                            onClick = { stateHolder.setInspectorCollapsed(false) },
                                            modifier = Modifier.padding(6.dp).align(Alignment.TopCenter),
                                        ) { Text(if (state.inspectorDock == InspectorDock.Right) "‹" else "›") }
                                    }
                                } else {
                                    StudioInspector(
                                        registry = registry,
                                        state = state,
                                        onCollapse = { stateHolder.setInspectorCollapsed(true) },
                                        onDockChanged = stateHolder::setInspectorDock,
                                        onPreviewStateSelected = stateHolder::selectPreviewState,
                                        onDeviceSelected = stateHolder::selectDevice,
                                        onDeviceToggled = stateHolder::toggleDevice,
                                        onDeviceSetSelected = { setId ->
                                            DeviceSetRegistry.findById(setId)?.let { stateHolder.applyDeviceSet(it.deviceIds) }
                                        },
                                        onSelectAllDevices = stateHolder::selectAllDevices,
                                        onClearDeviceSelection = stateHolder::clearDeviceSelection,
                                        onFavoriteDeviceToggled = stateHolder::toggleFavoriteDevice,
                                        onMultiDeviceModeChanged = stateHolder::setMultiDeviceMode,
                                        onOrientationChanged = stateHolder::setOrientation,
                                        onScaleChanged = stateHolder::setScale,
                                        onFitToCanvasChanged = stateHolder::setFitToCanvas,
                                        onShowDeviceFrameChanged = stateHolder::setShowDeviceFrame,
                                        onShowSafeAreaChanged = stateHolder::setShowSafeArea,
                                        onShowSystemBarsChanged = stateHolder::setShowSystemBars,
                                        onShowGridChanged = stateHolder::setShowGrid,
                                        onKeyboardVisibleChanged = stateHolder::setKeyboardVisible,
                                        onKeyboardHeightChanged = stateHolder::setKeyboardHeight,
                                        onKeyboardBehaviorChanged = stateHolder::setKeyboardBehavior,
                                        onFontScaleChanged = stateHolder::setFontScale,
                                        onLocaleChanged = stateHolder::setLocale,
                                        onDarkThemeChanged = stateHolder::setDarkTheme,
                                        onMaterialYouEnabledChanged = stateHolder::setMaterialYouEnabled,
                                        onMaterialYouSeedChanged = stateHolder::setMaterialYouSeed,
                                        onMaterialYouStyleChanged = stateHolder::setMaterialYouStyle,
                                        onMaterialYouContrastChanged = stateHolder::setMaterialYouContrast,
                                        onAccessibilityFilterChanged = stateHolder::setAccessibilityFilter,
                                        onShowTouchTargetsChanged = stateHolder::setShowTouchTargets,
                                        onShowTextDiagnosticsChanged = stateHolder::setShowTextDiagnostics,
                                        onReduceMotionChanged = stateHolder::setReduceMotion,
                                        onAnimationPlayingChanged = stateHolder::setAnimationPlaying,
                                        onAnimationDurationMultiplierChanged = stateHolder::setAnimationDurationMultiplier,
                                        onAnimationRefreshRateHzChanged = stateHolder::setAnimationRefreshRateHz,
                                        onAnimationRestart = stateHolder::triggerAnimationRestart,
                                        onSimulatedLifecycleChanged = { lifecycle ->
                                            stateHolder.setSimulatedLifecycle(lifecycle)
                                            eventLogger.log("Simulated Runtime", "Lifecycle set to $lifecycle")
                                        },
                                        onSimulatedCameraPermissionChanged = { permission ->
                                            stateHolder.setSimulatedCameraPermission(permission)
                                            eventLogger.log("Simulated Runtime", "Camera permission set to $permission")
                                        },
                                        onSimulatedLocationPermissionChanged = { permission ->
                                            stateHolder.setSimulatedLocationPermission(permission)
                                            eventLogger.log("Simulated Runtime", "Location permission set to $permission")
                                        },
                                        onSimulatedCameraAvailableChanged = { available ->
                                            stateHolder.setSimulatedCameraAvailable(available)
                                            eventLogger.log("Simulated Runtime", "Camera availability set to $available")
                                        },
                                        onSimulatedLocationAvailableChanged = { available ->
                                            stateHolder.setSimulatedLocationAvailable(available)
                                            eventLogger.log("Simulated Runtime", "Location availability set to $available")
                                        },
                                        onSimulatedCoordinatesChanged = { lat, lon ->
                                            stateHolder.setSimulatedCoordinates(lat, lon)
                                            eventLogger.log("Simulated Runtime", "Coordinates set to $lat, $lon")
                                        },
                                        onSimulatedSensorsChanged = { roll, pitch, yaw, accelX, accelY, accelZ, proximity ->
                                            stateHolder.setSimulatedSensors(roll, pitch, yaw, accelX, accelY, accelZ, proximity)
                                            eventLogger.log("Simulated Runtime", "Sensors: R${roll.toInt()} P${pitch.toInt()} Y${yaw.toInt()} Accel(${accelX.toInt()}, ${accelY.toInt()}, ${accelZ.toInt()}) Prox($proximity)")
                                        },
                                        onSimulatedNetworkChanged = { network ->
                                            stateHolder.setSimulatedNetwork(network)
                                            eventLogger.log("Simulated Runtime", "Network set to $network")
                                        },
                                        onPlayScenario = ::playScenario,
                                        onResetScenario = {
                                            scenarioJob?.cancel()
                                            stateHolder.setSelectedScenarioId(null)
                                            eventLogger.log("Scenario Runner", "Scenario playback reset")
                                        },
                                        onSelectScenario = stateHolder::setSelectedScenarioId,
                                        events = eventLogger.events,
                                        onClearEvents = eventLogger::clear,
                                        errorChannel = errorChannel,
                                        snapshotController = snapshotController,
                                        onInspectionEnabledChanged = { enabled ->
                                            stateHolder.setInspectionEnabled(enabled)
                                            snapshotController.inspection.setEnabled(enabled)
                                        },
                                        contextContent = { format, template -> PromptContextExporter.render(currentPromptContext(), format, template) },
                                        onCopyAiContext = { format, template ->
                                            val content = PromptContextExporter.render(currentPromptContext(), format, template)
                                            Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(content), null)
                                        },
                                        onExportAiContext = { format, template ->
                                            val extension = if (format == ContextFormat.Json) "json" else "md"
                                            PromptContextExporter.export(
                                                currentPromptContext(),
                                                format,
                                                File("ai-context/context-${System.currentTimeMillis()}.$extension"),
                                                template,
                                            )
                                        },
                                        matrixController = controlBridge.matrix,
                                        onStartMatrix = {
                                            val current = stateHolder.state
                                            val states = registry.findById(current.selectedScreenId)?.previewStates?.map { it.id }.orEmpty()
                                            val devices = listOf(current.selectedDeviceId, "responsive-compact").distinct()
                                            controlBridge.execute("start-matrix-run", buildJsonObject {
                                                put("states", buildJsonArray { states.forEach { add(JsonPrimitive(it)) } })
                                                put("devices", buildJsonArray { devices.forEach { add(JsonPrimitive(it)) } })
                                                put("themes", buildJsonArray { add(JsonPrimitive("light")); add(JsonPrimitive("dark")) })
                                                put("fontScales", buildJsonArray { add(JsonPrimitive(1f)); add(JsonPrimitive(1.5f)); add(JsonPrimitive(2f)) })
                                            })
                                        },
                                        onApplyMatrixCell = { cell ->
                                            controlBridge.execute("apply-matrix-cell", buildJsonObject {
                                                put("state", cell.state); put("device", cell.device)
                                                put("theme", cell.theme); put("fontScale", cell.fontScale)
                                            })
                                        },
                                        onExportMatrix = {
                                            controlBridge.execute("export-matrix", buildJsonObject {
                                                put("output", "matrix-reports/matrix-${System.currentTimeMillis()}.json")
                                            })
                                        },
                                        screenshotController = screenshotController,
                                        profileController = profileController,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                            if (!state.inspectorCollapsed) {
                                Box(
                                    Modifier
                                        .align(
                                            if (state.inspectorDock == InspectorDock.Right) {
                                                Alignment.CenterStart
                                            } else {
                                                Alignment.CenterEnd
                                            },
                                        )
                                        .width(7.dp)
                                        .fillMaxHeight()
                                        .pointerInput(state.inspectorDock) {
                                            detectHorizontalDragGestures { _, dragAmount ->
                                                val direction = if (stateHolder.state.inspectorDock == InspectorDock.Right) -1 else 1
                                                stateHolder.setInspectorWidth(
                                                    stateHolder.state.inspectorWidthDp + direction * dragAmount / density,
                                                )
                                            }
                                        },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun handleShortcut(event: KeyEvent, stateHolder: StudioStateHolder): Boolean {
    if (event.type != KeyEventType.KeyDown || (!event.isMetaPressed && !event.isCtrlPressed)) return false
    val state = stateHolder.state
    return when (event.key) {
        Key.K -> { stateHolder.requestSearch(); true }
        Key.R -> { stateHolder.resetPreview(); true }
        Key.D -> { stateHolder.setDarkTheme(!state.darkTheme); true }
        Key.G -> { stateHolder.setShowGrid(!state.showGrid); true }
        Key.M -> { stateHolder.setMultiDeviceMode(!state.multiDeviceMode); true }
        Key.Zero -> { stateHolder.setFitToCanvas(true); true }
        Key.Plus, Key.Equals -> { stateHolder.setScale(state.scale + 0.1f); true }
        Key.Minus -> { stateHolder.setScale(state.scale - 0.1f); true }
        else -> false
    }
}
