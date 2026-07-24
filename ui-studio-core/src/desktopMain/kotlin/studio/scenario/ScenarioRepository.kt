package studio.scenario

import java.nio.file.Files
import java.nio.file.Path
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ScenarioRepository(
    private val root: Path = Path.of("studio-scenarios"),
) {
    private val json = Json { prettyPrint = true; classDiscriminator = "type" }

    fun save(scenario: InteractionScenario): Path {
        Files.createDirectories(root)
        val safeId = scenario.id.replace(Regex("[^a-zA-Z0-9_-]"), "-")
        val path = root.resolve("$safeId.json")
        Files.writeString(path, json.encodeToString(scenario))
        return path.toAbsolutePath()
    }

    fun load(id: String): InteractionScenario {
        val path = root.resolve("${id.replace(Regex("[^a-zA-Z0-9_-]"), "-")}.json")
        require(Files.exists(path)) { "Scenario '$id' does not exist" }
        return json.decodeFromString(Files.readString(path))
    }

    fun list(): List<InteractionScenario> {
        if (!Files.exists(root)) return emptyList()
        return Files.list(root).use { paths ->
            paths.filter { it.fileName.toString().endsWith(".json") }
                .sorted()
                .map { json.decodeFromString<InteractionScenario>(Files.readString(it)) }
                .toList()
        }
    }
}
