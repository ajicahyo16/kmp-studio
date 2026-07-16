package studio.devices


import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import studio.state.StudioStateHolder

class DeviceSetTest {
    @Test
    fun `all named sets contain valid devices`() {
        DeviceSetRegistry.sets.forEach { set ->
            assertTrue(set.deviceIds.isNotEmpty(), set.id)
            set.deviceIds.forEach { assertNotNull(DeviceRegistry.findById(it), "$set contains $it") }
        }
    }

    @Test
    fun `responsive set contains exact width classes`() {
        val set = DeviceSetRegistry.findById("responsive")!!
        val widths = set.deviceIds.map { DeviceRegistry.findById(it)!!.portrait.widthDp.toInt() }.toSet()

        assertEquals(setOf(360, 600, 840), widths)
    }

    @Test
    fun `applying set selects devices and enables multi mode`() {
        val holder = StudioStateHolder(studio.state.TestRegistry)
        val set = DeviceSetRegistry.findById("phone-qa")!!

        holder.applyDeviceSet(set.deviceIds)

        assertEquals(set.deviceIds, holder.state.selectedDeviceIds)
        assertTrue(holder.state.multiDeviceMode)
        assertTrue(holder.state.selectedDeviceId in set.deviceIds)
    }

    @Test
    fun `unknown and empty sets do not mutate state`() {
        val holder = StudioStateHolder(studio.state.TestRegistry)
        val initial = holder.state

        holder.applyDeviceSet(emptySet())
        holder.applyDeviceSet(setOf("missing"))

        assertEquals(initial, holder.state)
    }

    @Test
    fun `primary only preserves explicit primary`() {
        val holder = StudioStateHolder(studio.state.TestRegistry)
        val second = DeviceRegistry.devices[1].id
        holder.selectDevice(second)
        holder.selectAllDevices()

        holder.clearDeviceSelection()

        assertEquals(second, holder.state.selectedDeviceId)
        assertEquals(setOf(second), holder.state.selectedDeviceIds)
    }

    @Test
    fun `favorite toggle is reversible and rejects unknown id`() {
        val holder = StudioStateHolder(studio.state.TestRegistry)
        val device = DeviceRegistry.devices.first().id

        holder.toggleFavoriteDevice(device)
        assertEquals(setOf(device), holder.state.favoriteDeviceIds)
        holder.toggleFavoriteDevice(device)
        holder.toggleFavoriteDevice("missing")
        assertTrue(holder.state.favoriteDeviceIds.isEmpty())
    }
}
