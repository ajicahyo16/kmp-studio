package studio.state


import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import studio.devices.DeviceRegistry

class MultiDeviceStateTest {
    @Test
    fun `multi device mode can be toggled`() {
        val holder = StudioStateHolder(studio.state.TestRegistry)

        holder.setMultiDeviceMode(true)

        assertTrue(holder.state.multiDeviceMode)
    }

    @Test
    fun `selected device collection cannot become empty`() {
        val holder = StudioStateHolder(studio.state.TestRegistry)
        val onlyDevice = holder.state.selectedDeviceIds.single()

        holder.toggleDevice(onlyDevice)

        assertEquals(setOf(onlyDevice), holder.state.selectedDeviceIds)
    }

    @Test
    fun `selecting a primary device also includes it in gallery`() {
        val holder = StudioStateHolder(studio.state.TestRegistry)
        val second = DeviceRegistry.devices[1].id

        holder.selectDevice(second)

        assertEquals(second, holder.state.selectedDeviceId)
        assertTrue(second in holder.state.selectedDeviceIds)
    }

    @Test
    fun `removing primary promotes another selected device`() {
        val holder = StudioStateHolder(studio.state.TestRegistry)
        val first = holder.state.selectedDeviceId
        val second = DeviceRegistry.devices[1].id
        holder.toggleDevice(second)

        holder.toggleDevice(first)

        assertFalse(first in holder.state.selectedDeviceIds)
        assertEquals(second, holder.state.selectedDeviceId)
    }

    @Test
    fun `invalid device does not mutate selection`() {
        val holder = StudioStateHolder(studio.state.TestRegistry)
        val initial = holder.state

        holder.toggleDevice("missing")

        assertEquals(initial, holder.state)
    }
}
