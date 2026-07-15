package studio.devices

data class DeviceSetDefinition(
    val id: String,
    val name: String,
    val deviceIds: Set<String>,
)

object DeviceSetRegistry {
    val sets = listOf(
        DeviceSetDefinition(
            id = "phone-qa",
            name = "Phone QA",
            deviceIds = setOf("iphone-mini", "iphone-390x844", "iphone-pro", "pixel-standard", "galaxy-standard"),
        ),
        DeviceSetDefinition(
            id = "responsive",
            name = "Responsive",
            deviceIds = setOf("responsive-compact", "responsive-medium", "responsive-expanded"),
        ),
        DeviceSetDefinition(
            id = "apple-phones",
            name = "Apple Phones",
            deviceIds = DeviceRegistry.devices.filter { it.manufacturer == "Apple" }.mapTo(linkedSetOf()) { it.id },
        ),
        DeviceSetDefinition(
            id = "android-phones",
            name = "Android Phones",
            deviceIds = DeviceRegistry.devices
                .filter { it.platform == studio.shared.environment.DevicePlatform.Android && it.category == DeviceCategory.Phone }
                .mapTo(linkedSetOf()) { it.id },
        ),
    )

    init {
        require(sets.map { it.id }.distinct().size == sets.size) { "Device set ids must be unique" }
        require(sets.all { it.deviceIds.isNotEmpty() }) { "Device sets must not be empty" }
        require(sets.flatMap { it.deviceIds }.all { DeviceRegistry.findById(it) != null }) {
            "Device sets contain unknown device ids"
        }
    }

    fun findById(id: String): DeviceSetDefinition? = sets.firstOrNull { it.id == id }
}
