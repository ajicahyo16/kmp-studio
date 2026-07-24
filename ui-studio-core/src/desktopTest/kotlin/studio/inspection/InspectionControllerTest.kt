package studio.inspection

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import studio.semantic.BoundsInfo
import studio.semantic.SnapshotMetadata
import studio.semantic.UIElement
import studio.semantic.UISnapshot

class InspectionControllerTest {
    @Test fun `selects stable tag and invalidates removed selection`() {
        val controller = InspectionController()
        val tagged = UIElement("button", studioTag = "login.submit", role = "Button", bounds = BoundsInfo(0f, 0f, 50f, 50f))
        assertIs<InspectionSelection.Selected>(controller.select("login.submit", snapshot(tagged)))
        assertEquals("login.submit", controller.selected?.studioTag)
        controller.update(snapshot())
        assertEquals(null, controller.selected)
    }

    @Test fun `hit testing prefers smallest visible element`() {
        val controller = InspectionController()
        val outer = UIElement("outer", role = "Container", bounds = BoundsInfo(0f, 0f, 100f, 100f))
        val inner = UIElement("inner", studioTag = "inner", role = "Button", bounds = BoundsInfo(20f, 20f, 40f, 40f))
        val selected = controller.selectAt(30f, 30f, snapshot(outer, inner))
        assertEquals("inner", (selected as InspectionSelection.Selected).element.id)
    }

    @Test fun `reports duplicate tags as ambiguous`() {
        val controller = InspectionController()
        val snapshot = snapshot(
            UIElement("a", studioTag = "duplicate", role = "Button", bounds = BoundsInfo(0f, 0f, 1f, 1f)),
            UIElement("b", studioTag = "duplicate", role = "Button", bounds = BoundsInfo(1f, 1f, 2f, 2f)),
        )
        controller.update(snapshot)
        assertEquals(listOf("duplicate"), controller.duplicateStudioTags)
        assertIs<InspectionSelection.Ambiguous>(controller.select("duplicate", snapshot))
    }

    private fun snapshot(vararg children: UIElement) = UISnapshot(
        1, "screen", "state", "device", "light",
        UIElement("root", role = "Container", bounds = BoundsInfo(0f, 0f, 100f, 100f), children = children.toList()),
        SnapshotMetadata(1, children.size + 1, children.count { it.studioTag != null }, 0),
    )
}
