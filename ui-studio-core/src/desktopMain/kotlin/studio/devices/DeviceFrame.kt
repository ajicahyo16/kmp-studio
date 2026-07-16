package studio.devices


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import studio.core.environment.AppInsets
import studio.core.environment.AppWindowInfo
import studio.core.environment.DeviceOrientation
import studio.core.environment.LocalAppInsets
import studio.core.environment.LocalAppWindowInfo
import studio.core.environment.AnimationEnvironment
import studio.core.environment.LocalAnimationEnvironment
import studio.core.environment.RuntimeEnvironment
import studio.core.environment.LocalRuntimeEnvironment
import studio.core.environment.LocalScenarioAction
import studio.state.KeyboardBehavior
import studio.screenshot.ScreenshotMode
import studio.accessibility.AccessibilityFilter
import studio.accessibility.AccessibilityOverlay
import studio.accessibility.accessibilityFilter
import studio.core.theme.AppTheme
import studio.core.theme.MaterialYouStyle
import studio.core.theme.materialYouColorScheme
import studio.core.api.StudioPreviewEnvironment
import studio.core.api.StudioPreviewHost

@Composable
fun DeviceFrame(
    previewHost: StudioPreviewHost,
    device: DeviceModel,
    orientation: DeviceOrientation,
    showFrame: Boolean,
    showSystemBars: Boolean,
    showSafeArea: Boolean,
    showGrid: Boolean,
    keyboardVisible: Boolean,
    keyboardHeightDp: Int,
    keyboardBehavior: KeyboardBehavior,
    fontScale: Float,
    locale: String,
    accessibilityFilter: AccessibilityFilter,
    showTouchTargets: Boolean,
    showTextDiagnostics: Boolean,
    reduceMotion: Boolean,
    darkTheme: Boolean,
    materialYouEnabled: Boolean,
    materialYouSeedArgb: Long,
    materialYouStyle: MaterialYouStyle,
    materialYouContrast: Float,
    animationPlaying: Boolean,
    animationDurationMultiplier: Float,
    animationRefreshRateHz: Int,
    animationRestartKey: Int,
    runtimeEnvironment: RuntimeEnvironment,
    captureMode: ScreenshotMode? = null,
    captureModifier: Modifier = Modifier,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val configuration = device.configuration(orientation)
    val viewportWidth = configuration.widthDp.dp
    val viewportHeight = configuration.heightDp.dp
    val safeArea = configuration.safeDrawingInsets
    val outerRadius = device.outerCornerRadiusDp.dp
    val screenRadius = device.screenCornerRadiusDp.dp
    val framePadding = if (showFrame) 8.dp else 0.dp
    val keyboardHeight = keyboardHeightDp.dp
    val outerWidth = viewportWidth + framePadding * 2
    val outerHeight = viewportHeight + framePadding * 2

    val previewColorScheme = if (materialYouEnabled) {
        materialYouColorScheme(
            seed = Color(materialYouSeedArgb.toULong()),
            darkTheme = darkTheme,
            style = materialYouStyle,
            contrastLevel = materialYouContrast,
        )
    } else null
    AppTheme(darkTheme = darkTheme, colorScheme = previewColorScheme) {
      Box(
            modifier = modifier
                .requiredWidth(outerWidth)
                .requiredHeight(outerHeight)
                .then(if (captureMode == ScreenshotMode.DeviceFrame) captureModifier else Modifier)
                .then(
                    if (showFrame) {
                        Modifier
                            .shadow(18.dp, RoundedCornerShape(outerRadius))
                            .background(Color(0xFF191A1D), RoundedCornerShape(outerRadius))
                            .border(1.dp, Color(0xFF4B4D53), RoundedCornerShape(outerRadius))
                            .padding(framePadding)
                    } else {
                        Modifier
                    },
                ),
    ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(screenRadius))
                    .background(MaterialTheme.colorScheme.background)
                    .accessibilityFilter(accessibilityFilter)
                    .then(if (captureMode == ScreenshotMode.Viewport) captureModifier else Modifier),
            ) {
                val windowInfo = AppWindowInfo(
                        widthDp = viewportWidth,
                        heightDp = viewportHeight,
                        orientation = orientation,
                        platform = device.platform,
                        fontScale = fontScale,
                        locale = locale,
                        reduceMotion = reduceMotion,
                    )
                val animationEnvironment = AnimationEnvironment(
                        isPlaying = animationPlaying,
                        durationMultiplier = animationDurationMultiplier,
                        reduceMotion = reduceMotion,
                        refreshRateHz = animationRefreshRateHz,
                        restartKey = animationRestartKey,
                    )
                val appInsets = AppInsets(
                        top = safeArea.topDp.dp,
                        bottom = safeArea.bottomDp.dp,
                        start = safeArea.startDp.dp,
                        end = safeArea.endDp.dp,
                    )
                CompositionLocalProvider(
                    LocalAppWindowInfo provides windowInfo,
                    LocalAnimationEnvironment provides animationEnvironment,
                    LocalRuntimeEnvironment provides runtimeEnvironment,
                    LocalScenarioAction provides runtimeEnvironment.scenarioAction,
                    LocalAppInsets provides appInsets,
                    LocalDensity provides Density(LocalDensity.current.density, fontScale),
                ) {
                    val contentModifier = when {
                        !keyboardVisible -> Modifier.fillMaxSize()
                        keyboardBehavior == KeyboardBehavior.Resize ->
                            Modifier.fillMaxSize().padding(bottom = keyboardHeight)
                        keyboardBehavior == KeyboardBehavior.Pan ->
                            Modifier.fillMaxSize().offset(y = -(keyboardHeight / 2))
                        else -> Modifier.fillMaxSize()
                    }
                    previewHost(
                        StudioPreviewEnvironment(
                            windowInfo = windowInfo,
                            insets = appInsets,
                            animation = animationEnvironment,
                            runtime = runtimeEnvironment,
                            scenarioAction = runtimeEnvironment.scenarioAction,
                            colorScheme = MaterialTheme.colorScheme,
                        ),
                    ) {
                        Box(contentModifier) { content() }
                    }
                }

                AccessibilityOverlay(showTouchTargets, showTextDiagnostics)

                if (showSystemBars) {
                    StatusBarMock(
                        platform = device.platform,
                        height = configuration.systemBarInsets.topDp.dp,
                        foregroundColor = MaterialTheme.colorScheme.onBackground,
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter),
                    ) {
                        NavigationBarMock(
                            type = configuration.navigationType,
                            height = configuration.systemBarInsets.bottomDp.dp,
                            foregroundColor = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Box(modifier = Modifier.align(Alignment.TopCenter)) {
                        DeviceCutoutOverlay(configuration.cutout, viewportWidth)
                    }
                }

                if (showSafeArea) {
                    SafeAreaOverlay(
                        top = safeArea.topDp,
                        bottom = safeArea.bottomDp,
                        start = safeArea.startDp,
                        end = safeArea.endDp,
                    )
                }
                if (showGrid) GridOverlay(Modifier.fillMaxSize())
                if (keyboardVisible) {
                    SimulatedKeyboard(
                        height = keyboardHeight,
                        platform = device.platform,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
      }
    }
}

@Composable
private fun SafeAreaOverlay(top: Float, bottom: Float, start: Float, end: Float) {
    val color = Color(0xFF00A8FF).copy(alpha = 0.18f)
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(top.dp).background(color))
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(bottom.dp).background(color))
        Box(Modifier.align(Alignment.CenterStart).fillMaxHeight().width(start.dp).background(color))
        Box(Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(end.dp).background(color))
    }
}
