package studio.diagnostics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import studio.semantic.BoundsInfo
import studio.semantic.ElementStyleInfo
import studio.semantic.SnapshotMetadata
import studio.semantic.UIElement
import studio.semantic.UISnapshot

class DesignRuleEngineTest {
    @Test fun `flags undersized unlabeled target`() {
        val checks = DesignRuleEngine.evaluate(DesignCheckInput(snapshot(button = UIElement(
            id = "save", role = "Button", bounds = BoundsInfo(0f, 0f, 47f, 48f), isClickable = true,
        ))))
        assertEquals(setOf("touch-target", "semantic-label"), checks.violations.map { it.ruleId }.toSet())
    }

    @Test fun `reports unavailable metadata without passing rule`() {
        val checks = DesignRuleEngine.evaluate(DesignCheckInput(snapshot()))
        assertFalse(checks.rules.single { it.ruleId == "contrast" }.evaluated)
        assertFalse(checks.rules.single { it.ruleId == "large-font" }.evaluated)
    }

    @Test fun `uses wcag contrast ratio`() {
        assertEquals(21f, DesignRuleEngine.contrastRatio(0xFFFFFFFFL, 0xFF000000L), 0.001f)
        val checks = DesignRuleEngine.evaluate(DesignCheckInput(snapshot(button = UIElement(
            id = "text", role = "Text", bounds = BoundsInfo(0f, 0f, 100f, 30f),
            style = ElementStyleInfo(foregroundArgb = 0xFF777777, backgroundArgb = 0xFFFFFFFF),
        ))))
        assertTrue(checks.violations.any { it.ruleId == "contrast" })
    }

    @Test fun `large font rule evaluates instrumented clipping`() {
        val checks = DesignRuleEngine.evaluate(DesignCheckInput(
            snapshot(button = UIElement(
                id = "title", role = "Text", bounds = BoundsInfo(0f, 0f, 100f, 30f),
                layout = studio.semantic.ElementLayoutInfo(clipped = true),
            )),
            fontScale = 1.5f,
        ))
        assertTrue(checks.rules.single { it.ruleId == "large-font" }.evaluated)
        assertTrue(checks.violations.any { it.ruleId == "large-font" })
    }

    private fun snapshot(button: UIElement? = null): UISnapshot = UISnapshot(
        timestamp = 1, screenId = "test", stateId = "default", deviceId = "test", theme = "light",
        root = UIElement("root", role = "Container", bounds = BoundsInfo(0f, 0f, 100f, 100f), children = listOfNotNull(button)),
        metadata = SnapshotMetadata(1, if (button == null) 1 else 2, 0, if (button?.isClickable == true) 1 else 0),
    )
}
