package studio.accessibility


import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AccessibilityAuditorTest {
    @Test
    fun `large text and narrow viewport produce component diagnostics`() {
        val issues = AccessibilityAuditor.audit(
            AccessibilityAuditInput(
                screenName = "Checkout",
                viewportWidthDp = 320,
                viewportHeightDp = 568,
                fontScale = 2f,
                touchTargetsVisible = true,
                textDiagnosticsVisible = true,
                reduceMotion = false,
                filter = AccessibilityFilter.None,
            ),
        )

        assertTrue(issues.any { it.component == "Checkout" && "clip" in it.problem })
        assertTrue(issues.any { it.component == "Checkout viewport" })
        assertTrue(issues.all { it.recommendation.isNotBlank() })
    }

    @Test
    fun `fully enabled review configuration has no passive reminders`() {
        val issues = AccessibilityAuditor.audit(
            AccessibilityAuditInput(
                screenName = "Timeline",
                viewportWidthDp = 390,
                viewportHeightDp = 844,
                fontScale = 1f,
                touchTargetsVisible = false,
                textDiagnosticsVisible = false,
                reduceMotion = true,
                filter = AccessibilityFilter.Deuteranopia,
            ),
        )

        assertEquals(emptyList(), issues)
    }
}
