package studio.matrix

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import studio.diagnostics.DesignCheckResult

class StateMatrixController {
    private val runner = StateMatrixRunner()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null

    var runId: String? by mutableStateOf(null)
        private set
    var result: MatrixRunResult? by mutableStateOf(null)
        private set
    var running: Boolean by mutableStateOf(false)
        private set
    var completedCells: Int by mutableStateOf(0)
        private set
    var totalCells: Int by mutableStateOf(0)
        private set
    var failure: String? by mutableStateOf(null)
        private set

    fun start(
        definition: MatrixDefinition,
        apply: (MatrixCellDefinition) -> Unit,
        runChecks: () -> DesignCheckResult?,
        restore: () -> Unit,
        captureArtifacts: (MatrixCellDefinition) -> MatrixArtifacts = { MatrixArtifacts() },
        perCellTimeoutMs: Long = 30_000,
        totalTimeoutMs: Long = 10 * 60_000,
    ): String {
        check(!running) { "A matrix run is already active" }
        require(definition.cells().isNotEmpty()) { "Matrix contains no cells" }
        val id = "matrix-${System.currentTimeMillis()}"
        runId = id
        running = true
        result = null
        failure = null
        completedCells = 0
        totalCells = definition.cells().size
        job = scope.launch {
            try {
                result = runner.run(
                    definition = definition,
                    execute = { cell ->
                        apply(cell)
                        runChecks() ?: error("Design checks require a captured semantic snapshot")
                    },
                    onProgress = { completed, total ->
                        completedCells = completed
                        totalCells = total
                    },
                    captureArtifacts = captureArtifacts,
                    perCellTimeoutMs = perCellTimeoutMs,
                    totalTimeoutMs = totalTimeoutMs,
                )
            } catch (error: Throwable) {
                failure = error.message ?: error::class.simpleName
            } finally {
                restore()
                running = false
            }
        }
        return id
    }

    fun cancel() {
        job?.cancel()
    }

    fun applyCell(cell: MatrixCellDefinition, apply: (MatrixCellDefinition) -> Unit) = apply(cell)

    fun export(output: File): File = runner.export(result ?: error("No matrix result is available"), output)
}
