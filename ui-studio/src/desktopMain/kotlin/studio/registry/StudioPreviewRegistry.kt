package studio.registry

class StudioRegistry(
    val previews: List<StudioScreenDefinition>,
) {
    init {
        require(previews.isNotEmpty()) { "Studio registry must not be empty" }
        require(previews.map { it.id }.distinct().size == previews.size) { "Preview ids must be globally unique" }
    }

    val defaultPreview: StudioScreenDefinition get() = previews.first()

    fun findById(id: String): StudioScreenDefinition? = previews.firstOrNull { it.id == id }

    fun search(query: String): List<StudioScreenDefinition> {
        val normalized = query.trim()
        if (normalized.isEmpty()) return previews
        return previews.filter {
            it.name.contains(normalized, ignoreCase = true) ||
                it.category.contains(normalized, ignoreCase = true) ||
                it.kind.name.contains(normalized, ignoreCase = true)
        }
    }

    fun grouped(query: String = ""): Map<StudioPreviewKind, Map<String, List<StudioScreenDefinition>>> =
        search(query).groupBy { it.kind }.mapValues { (_, definitions) -> definitions.groupBy { it.category } }
}

object StudioPreviewRegistry {
    val default = StudioRegistry(StudioScreenRegistry.screens + StudioComponentRegistry.components)
    val previews get() = default.previews
    fun findById(id: String) = default.findById(id)
    fun search(query: String) = default.search(query)
    fun grouped(query: String = "") = default.grouped(query)
}
