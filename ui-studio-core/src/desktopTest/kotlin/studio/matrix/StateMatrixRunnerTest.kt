package studio.matrix

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.delay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import studio.diagnostics.DesignCheckResult

class StateMatrixRunnerTest {
    @Test fun `runs bounded cartesian cells sequentially`() = runBlocking {
        val definition = MatrixDefinition("profile", listOf("a", "b"), listOf("phone"), listOf("light", "dark"), listOf(1f))
        val result = StateMatrixRunner().run(
            definition = definition,
            execute = { DesignCheckResult(emptyList(), emptyList()) },
        )
        assertEquals(4, result.cells.size)
        assertTrue(result.cells.all { it.status == MatrixCellStatus.Ok })
    }

    @Test fun `times out and marks remaining cells cancelled`() = runBlocking {
        val definition = MatrixDefinition("profile", listOf("a", "b"), listOf("phone"), listOf("light"), listOf(1f))
        val result = StateMatrixRunner().run(
            definition = definition,
            execute = { delay(200); DesignCheckResult(emptyList(), emptyList()) },
            perCellTimeoutMs = 20,
        )
        assertTrue(result.cancelled)
        assertEquals(2, result.cells.size)
        assertTrue(result.cells.all { it.status == MatrixCellStatus.Cancelled })
    }

    @Test fun `stores captured artifact paths`() = runBlocking {
        val definition = MatrixDefinition("profile", listOf("a"), listOf("phone"), listOf("light"), listOf(1f))
        val result = StateMatrixRunner().run(
            definition = definition,
            execute = { DesignCheckResult(emptyList(), emptyList()) },
            captureArtifacts = { MatrixArtifacts(snapshotPath = "snapshot.json", screenshotPath = "screen.png") },
        )
        assertEquals("snapshot.json", result.cells.single().snapshotPath)
        assertEquals("screen.png", result.cells.single().screenshotPath)
    }
}
