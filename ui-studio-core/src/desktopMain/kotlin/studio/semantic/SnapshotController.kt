package studio.semantic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsOwner
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.text.AnnotatedString
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import studio.diagnostics.DesignCheckInput
import studio.diagnostics.DesignCheckResult
import studio.diagnostics.DesignRuleEngine
import studio.semantic.BoundsInfo
import studio.inspection.InspectionController
import studio.inspection.InspectionSelection
import studio.inspection.InspectionSnapshot
import studio.devices.DeviceInsets

/**
 * Controller for managing UI snapshot capture and export.
 * Provides API for AI agents to request semantic snapshots.
 */
class SnapshotController {
    private val capture = UISnapshotCapture()
    val inspection = InspectionController()
    var latestDesignChecks: DesignCheckResult? by mutableStateOf(null)
        private set
    @Volatile private var semanticsOwner: SemanticsOwner? = null
    @Volatile private var diagnosticDensity: Float = 1f
    @Volatile private var diagnosticSafeInsets: DeviceInsets? = null
    @Volatile private var diagnosticFontScale: Float = 1f
    @Volatile private var diagnosticViewport: BoundsInfo? = null
    
    /**
     * Latest captured snapshot. Null if no snapshot has been captured yet.
     */
    var latestSnapshot: UISnapshot? by mutableStateOf(null)
        private set

    /**
     * Incremented to trigger a new snapshot capture.
     */
    var captureRequest by mutableStateOf(0)
        private set

    /**
     * Status of the last capture operation.
     */
    var lastCaptureStatus by mutableStateOf<CaptureStatus>(CaptureStatus.Idle)
        private set

    /**
     * Directory where snapshots are exported.
     */
    var exportDirectory: File = File(System.getProperty("user.home"), "Desktop/studio-snapshots")
    var latestExportPath: String? by mutableStateOf(null)
        private set

    /**
     * Request a new snapshot capture.
     */
    fun requestCapture() {
        captureRequest++
        println("[Snapshot] Capture requested #$captureRequest")
    }

    /** Connects the preview composition to the semantic control API. */
    fun attachFromCoordinates(coordinates: LayoutCoordinates) {
        if (semanticsOwner != null || !coordinates.isAttached) return
        semanticsOwner = runCatching {
            val coordinator = coordinates.javaClass.methods
                .first { it.name == "getLayoutNode" && it.parameterCount == 0 }
                .invoke(coordinates)
            val owner = coordinator.javaClass.methods
                .first { it.name.startsWith("getOwner") && it.parameterCount == 0 }
                .invoke(coordinator)
            Class.forName("androidx.compose.ui.node.Owner")
                .getMethod("getSemanticsOwner")
                .invoke(owner) as SemanticsOwner
        }.onFailure { println("[Snapshot] Could not attach SemanticsOwner: ${it.message}") }.getOrNull()
    }

    fun tap(tag: String): Result<Unit> = runCatching {
        val node = findTaggedNode(tag) ?: error("No semantic element tagged '$tag'")
        val action = node.config.getOrNull(SemanticsActions.OnClick)?.action
            ?: error("Element '$tag' does not expose an OnClick action")
        check(action()) { "Element '$tag' rejected the click action" }
    }

    fun enterText(tag: String, text: String): Result<Unit> = runCatching {
        val node = findTaggedNode(tag) ?: error("No semantic element tagged '$tag'")
        val action = node.config.getOrNull(SemanticsActions.SetText)?.action
            ?: error("Element '$tag' does not expose a SetText action")
        check(action(AnnotatedString(text))) { "Element '$tag' rejected the text action" }
    }

    fun hasSemanticsOwner(): Boolean = semanticsOwner != null

    fun selectElement(identity: String): InspectionSelection = inspection.select(identity, latestSnapshot)

    fun selectElementAt(x: Float, y: Float): InspectionSelection = inspection.selectAt(x, y, latestSnapshot)
    fun hoverElementAt(x: Float, y: Float) = inspection.hoverAt(x, y, latestSnapshot)

    fun clearElementSelection() = inspection.clear()

    fun inspectionSnapshot(): InspectionSnapshot? = inspection.snapshot(latestSnapshot)

    fun configureDiagnostics(density: Float, safeInsets: DeviceInsets, fontScale: Float) {
        diagnosticDensity = density.coerceAtLeast(0.1f)
        diagnosticSafeInsets = safeInsets
        diagnosticFontScale = fontScale
    }

    fun updateDiagnosticViewport(bounds: BoundsInfo) {
        diagnosticViewport = bounds
        inspection.setViewport(bounds)
    }

    fun runDesignChecks(): DesignCheckResult? = latestSnapshot?.let { snapshot ->
        val root = diagnosticViewport ?: snapshot.root.bounds
        val safe = diagnosticSafeInsets?.let { insets ->
            BoundsInfo(
                left = root.left + insets.startDp * diagnosticDensity,
                top = root.top + insets.topDp * diagnosticDensity,
                right = root.right - insets.endDp * diagnosticDensity,
                bottom = root.bottom - insets.bottomDp * diagnosticDensity,
            )
        }
        DesignRuleEngine.evaluate(DesignCheckInput(snapshot, diagnosticDensity, safe, diagnosticFontScale, diagnosticViewport)).also { latestDesignChecks = it }
    }

    private fun findTaggedNode(tag: String): androidx.compose.ui.semantics.SemanticsNode? {
        val root = semanticsOwner?.unmergedRootSemanticsNode ?: return null
        val expected = "studio:$tag"
        fun visit(node: androidx.compose.ui.semantics.SemanticsNode): androidx.compose.ui.semantics.SemanticsNode? {
            if (node.config.getOrNull(SemanticsProperties.TestTag) == expected) return node
            node.children.forEach { child -> visit(child)?.let { return it } }
            return null
        }
        return visit(root)
    }

    /**
     * Perform snapshot capture with given parameters.
     * Should be called from composition when captureRequest changes.
     */
    suspend fun captureSnapshot(
        owner: SemanticsOwner,
        screenId: String,
        stateId: String,
        deviceId: String,
        theme: String
    ): Result<UISnapshot> = withContext(Dispatchers.Default) {
        runCatching {
            lastCaptureStatus = CaptureStatus.Capturing
            println("[Snapshot] Capturing snapshot for $screenId/$stateId on $deviceId ($theme)...")
            val snapshot = capture.capture(owner, screenId, stateId, deviceId, theme)
            latestSnapshot = snapshot
            inspection.update(snapshot)
            latestDesignChecks = runDesignChecks()
            lastCaptureStatus = CaptureStatus.Success(snapshot)
            
            // Auto-export to file
            exportToFile(snapshot).onSuccess { file ->
                latestExportPath = file.absolutePath
                println("[Snapshot] Exported to: ${file.absolutePath}")
            }.onFailure { error ->
                println("[Snapshot] Export failed: ${error.message}")
            }
            
            println("[Snapshot] Captured ${snapshot.metadata.totalElements} elements (${snapshot.metadata.taggedElements} tagged)")
            snapshot
        }.onFailure { error ->
            lastCaptureStatus = CaptureStatus.Error(error.message ?: "Unknown error")
            println("[Snapshot] Capture failed: ${error.message}")
            error.printStackTrace()
        }
    }

    suspend fun captureCurrent(
        screenId: String,
        stateId: String,
        deviceId: String,
        theme: String,
    ): Result<UISnapshot> {
        val owner = semanticsOwner ?: return Result.failure(IllegalStateException("Preview SemanticsOwner is not connected"))
        return captureSnapshot(owner, screenId, stateId, deviceId, theme)
    }

    /**
     * Export snapshot to JSON file.
     */
    suspend fun exportToFile(
        snapshot: UISnapshot,
        directory: File = exportDirectory
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            if (!directory.exists()) {
                directory.mkdirs()
            }
            
            val filename = buildString {
                append(snapshot.screenId)
                append("_")
                append(snapshot.stateId)
                append("_")
                append(snapshot.deviceId)
                append("_")
                append(snapshot.theme)
                append("_")
                append(snapshot.timestamp)
                append(".json")
            }
            
            val file = File(directory, filename)
            file.writeText(snapshot.toJson())
            file
        }
    }

    /**
     * Get the latest snapshot as JSON string.
     */
    fun getLatestSnapshotJson(): String? {
        return latestSnapshot?.toJson()
    }

    /**
     * Clear the latest snapshot.
     */
    fun clearSnapshot() {
        latestSnapshot = null
        lastCaptureStatus = CaptureStatus.Idle
    }

    sealed interface CaptureStatus {
        data object Idle : CaptureStatus
        data object Capturing : CaptureStatus
        data class Success(val snapshot: UISnapshot) : CaptureStatus
        data class Error(val message: String) : CaptureStatus
    }
}
