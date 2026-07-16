package studio.registry

object ProjectStudioRegistry {
    val registry = StudioRegistry(StudioScreenRegistry.screens + StudioComponentRegistry.components)
}
