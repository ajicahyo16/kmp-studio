package studio.matrix

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.Serializable
import java.io.File
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import studio.diagnostics.DesignCheckResult

@Serializable
data class MatrixDefinition(
    val screen: String,
    val states: List<String>,
    val devices: List<String>,
    val themes: List<String>,
    val fontScales: List<Float>,
) {
    fun cells(): List<MatrixCellDefinition> = states.flatMap { state -> devices.flatMap { device -> themes.flatMap { theme -> fontScales.map { scale -> MatrixCellDefinition(state, device, theme, scale) } } } }
}

@Serializable
data class MatrixCellDefinition(val state: String, val device: String, val theme: String, val fontScale: Float)

@Serializable
enum class MatrixCellStatus { Ok, Warning, Error, ExecutionError, Cancelled }

data class MatrixArtifacts(
    val snapshotPath: String? = null,
    val screenshotPath: String? = null,
    val differencePath: String? = null,
)

@Serializable
data class MatrixCellResult(
    val definition: MatrixCellDefinition,
    val status: MatrixCellStatus,
    val diagnostics: DesignCheckResult? = null,
    val error: String? = null,
    val durationMs: Long = 0,
    val snapshotPath: String? = null,
    val screenshotPath: String? = null,
    val differencePath: String? = null,
)

@Serializable
data class MatrixRunResult(
    val version: Int = 1,
    val definition: MatrixDefinition,
    val cells: List<MatrixCellResult>,
    val cancelled: Boolean = false,
    val startedAt: Long = System.currentTimeMillis(),
    val finishedAt: Long? = null,
)

class StateMatrixRunner {
    suspend fun run(
        definition: MatrixDefinition,
        execute: suspend (MatrixCellDefinition) -> DesignCheckResult,
        onProgress: (completed: Int, total: Int) -> Unit = { _, _ -> },
        captureArtifacts: suspend (MatrixCellDefinition) -> MatrixArtifacts = { MatrixArtifacts() },
        perCellTimeoutMs: Long = 30_000,
        totalTimeoutMs: Long = 10 * 60_000,
    ): MatrixRunResult {
        require(definition.cells().size <= 256) { "Matrix is limited to 256 cells" }
        val cells = mutableListOf<MatrixCellResult>()
        var cancelled = false
        val definitions = definition.cells()
        val startedAt = System.currentTimeMillis()
        try {
            withTimeout(totalTimeoutMs.coerceAtLeast(100)) {
            definitions.forEachIndexed { index, cell ->
                currentCoroutineContext().ensureActive()
                val started = System.nanoTime()
                val result = try {
                    Result.success(withTimeout(perCellTimeoutMs.coerceAtLeast(100)) {
                        execute(cell) to captureArtifacts(cell)
                    })
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Throwable) {
                    Result.failure(error)
                }
                val duration = (System.nanoTime() - started) / 1_000_000
                cells += result.fold(
                    { (checks, artifacts) -> MatrixCellResult(
                        cell, status(checks), checks, durationMs = duration,
                        snapshotPath = artifacts.snapshotPath,
                        screenshotPath = artifacts.screenshotPath,
                        differencePath = artifacts.differencePath,
                    ) },
                    { error -> MatrixCellResult(cell, MatrixCellStatus.ExecutionError, error = error.message, durationMs = duration) },
                )
                onProgress(index + 1, definitions.size)
            }
            }
        } catch (_: CancellationException) {
            cancelled = true
        }
        if (cancelled && cells.size < definitions.size) {
            definitions.drop(cells.size).forEach { cells += MatrixCellResult(it, MatrixCellStatus.Cancelled, error = "Matrix run cancelled") }
        }
        return MatrixRunResult(
            definition = definition,
            cells = cells,
            cancelled = cancelled,
            startedAt = startedAt,
            finishedAt = System.currentTimeMillis(),
        )
    }

    fun export(result: MatrixRunResult, output: File): File {
        output.parentFile?.mkdirs()
        output.writeText(Json { prettyPrint = true }.encodeToString(result))
        return output
    }

    private fun status(checks: DesignCheckResult) = when {
        checks.violations.any { it.severity.name == "Error" } -> MatrixCellStatus.Error
        checks.violations.isNotEmpty() -> MatrixCellStatus.Warning
        else -> MatrixCellStatus.Ok
    }
}
