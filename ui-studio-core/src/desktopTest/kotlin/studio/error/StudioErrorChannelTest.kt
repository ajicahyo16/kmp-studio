package studio.error

import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import studio.canvas.PreviewError

class StudioErrorChannelTest {
    @Test
    fun `history is structured newest first and bounded`() {
        val channel = StudioErrorChannel(capacity = 2)
        channel.publish(runtimeError("first"))
        channel.publish(runtimeError("second"))
        channel.publish(runtimeError("third"))

        assertEquals(listOf("third", "second"), channel.history.map { it.message })
        assertEquals(2, channel.jsonArray().size)
    }

    @Test
    fun `preview error includes source and stack trace`() {
        val channel = StudioErrorChannel()
        val exception = IllegalStateException("broken preview")
        exception.stackTrace = arrayOf(StackTraceElement("studio.Test", "render", "Screen.kt", 42))

        channel.publish(PreviewError("login", "error", exception, 0))

        val error = channel.history.single()
        assertEquals("PreviewCrash", error.type)
        assertEquals("login", error.screen)
        assertEquals("Screen.kt:42", error.source)
        assertTrue(error.stackTrace.isNotEmpty())
    }

    @Test
    fun `history exports as json`() {
        val channel = StudioErrorChannel()
        channel.publish(runtimeError("export me"))
        val output = Files.createTempDirectory("studio-errors-test").resolve("errors.json")

        channel.export(output)

        assertTrue(Files.readString(output).contains("export me"))
    }

    private fun runtimeError(message: String) = StudioRuntimeError(
        type = "TestError",
        exception = "TestException",
        message = message,
    )
}
