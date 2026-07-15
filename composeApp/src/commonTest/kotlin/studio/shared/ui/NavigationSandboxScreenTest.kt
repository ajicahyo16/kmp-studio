package studio.shared.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NavigationSandboxScreenTest {
    @Test
    fun testNavigationStackLogic() {
        var stack = listOf("Home")
        
        // Push Details
        stack = stack + "Details"
        assertEquals(2, stack.size)
        assertEquals("Details", stack.last())
        
        // Push Settings
        stack = stack + "Settings"
        assertEquals(3, stack.size)
        assertEquals("Settings", stack.last())
        
        // Pop Settings
        stack = stack.dropLast(1)
        assertEquals(2, stack.size)
        assertEquals("Details", stack.last())
        
        // Pop Details
        stack = stack.dropLast(1)
        assertEquals(1, stack.size)
        assertEquals("Home", stack.last())
    }
}
