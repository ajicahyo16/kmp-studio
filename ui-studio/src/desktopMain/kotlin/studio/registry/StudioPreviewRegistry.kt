package studio.registry

object StudioPreviewRegistry {
    val previews: List<StudioScreenDefinition> =
        StudioScreenRegistry.screens + StudioComponentRegistry.components

    init {
        require(previews.map { it.id }.distinct().size == previews.size) { "Preview ids must be globally unique" }
    }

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
