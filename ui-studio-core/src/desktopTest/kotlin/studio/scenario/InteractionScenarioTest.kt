package studio.scenario

import java.nio.file.Files
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import studio.control.ControlResponse
import studio.control.ok

class InteractionScenarioTest {
    @Test
    fun `dsl builds deterministic interaction flow`() {
        val scenario = studioScenario("sign-up-flow") {
            name = "Sign up flow"
            startAt("login", state = "empty")
            enterText("login.email", "darlin@example.com")
            tap("login.sign-up")
            expectScreen("sign-up")
            dragBack(0.5f)
            capture("predictive-back-halfway")
            completeBack()
        }

        assertEquals(7, scenario.steps.size)
        assertIs<InteractionStep.StartAt>(scenario.steps.first())
        assertEquals(0.5f, (scenario.steps[4] as InteractionStep.Back).progress)
        assertEquals(1f, (scenario.steps.last() as InteractionStep.Back).progress)
    }

    @Test
    fun `repository saves and loads scenario json`() {
        val repository = ScenarioRepository(Files.createTempDirectory("studio-scenario-test"))
        val expected = studioScenario("profile-flow") {
            startAt("profile-example", "empty")
            tap("profile.followButton")
            capture("followed")
        }

        val path = repository.save(expected)
        val actual = repository.load("profile-flow")

        assertTrue(Files.exists(path))
        assertEquals(expected, actual)
        assertEquals(listOf(expected), repository.list())
    }

    @Test
    fun `executor stops after failed expectation`() = runBlocking {
        var screen = "profile-example"
        val commands = mutableListOf<String>()
        val executor = InteractionScenarioExecutor(
            command = { command, args ->
                commands += command
                if (command == "select-screen") screen = args.getValue("id").toString().trim('"')
                ControlResponse(body = ok())
            },
            state = { buildJsonObject { put("screen", screen) } },
        )
        val scenario = studioScenario("failure") {
            startAt("profile-example")
            expectScreen("login")
            tap("never.executed")
        }

        val report = executor.run(scenario)

        assertFalse(report.success)
        assertEquals(2, report.steps.size)
        assertEquals(listOf("select-screen"), commands)
    }

    @Test
    fun `recorder captures successful control commands`() {
        val recorder = InteractionScenarioRecorder()
        recorder.start("recorded")
        recorder.record("select-screen", buildJsonObject { put("id", "profile-example") })
        recorder.record("tap", buildJsonObject { put("tag", "profile.followButton") })
        recorder.record("back", buildJsonObject { put("progress", 0.5f) })

        val scenario = recorder.stop()

        assertEquals(3, scenario.steps.size)
        assertIs<InteractionStep.Tap>(scenario.steps[1])
    }
}
