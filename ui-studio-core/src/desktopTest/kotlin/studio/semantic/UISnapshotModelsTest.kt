package studio.semantic

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json

/**
 * Test for semantic snapshot models and JSON serialization.
 */
class UISnapshotModelsTest {

    @Test
    fun `test BoundsInfo creation`() {
        val bounds = BoundsInfo(
            left = 10f,
            top = 20f,
            right = 100f,
            bottom = 80f
        )
        
        assertEquals(90f, bounds.width)
        assertEquals(60f, bounds.height)
    }

    @Test
    fun `test UIElement creation with studioTag`() {
        val element = UIElement(
            id = "button_0_0_profile.submit",
            studioTag = "profile.submit",
            role = "Button",
            label = "Submit",
            bounds = BoundsInfo(0f, 0f, 100f, 50f),
            isEnabled = true,
            isClickable = true,
            isFocusable = true,
            textContent = "Submit",
            children = emptyList()
        )
        
        assertEquals("profile.submit", element.studioTag)
        assertEquals("Button", element.role)
        assertTrue(element.isClickable)
    }

    @Test
    fun `test UISnapshot JSON serialization`() {
        val rootElement = UIElement(
            id = "container_0_0",
            role = "Container",
            label = null,
            bounds = BoundsInfo(0f, 0f, 360f, 800f),
            children = listOf(
                UIElement(
                    id = "button_1_0_profile.follow",
                    studioTag = "profile.follow",
                    role = "Button",
                    label = "Follow",
                    bounds = BoundsInfo(10f, 10f, 110f, 60f),
                    isClickable = true,
                    textContent = "Follow",
                    children = emptyList()
                )
            )
        )
        
        val snapshot = UISnapshot(
            timestamp = 1234567890L,
            screenId = "profile-example",
            stateId = "default",
            deviceId = "pixel_5",
            theme = "light",
            root = rootElement,
            metadata = SnapshotMetadata(
                captureTimeMs = 50L,
                totalElements = 2,
                taggedElements = 1,
                interactiveElements = 1,
                accessibilityIssues = 0
            )
        )
        
        // Serialize to JSON
        val json = snapshot.toJson()
        
        // Verify JSON contains expected fields (JSON format uses spaces around colons)
        assertTrue(json.contains("\"screenId\""))
        assertTrue(json.contains("\"profile-example\""))
        assertTrue(json.contains("\"studioTag\""))
        assertTrue(json.contains("\"profile.follow\""))
        assertTrue(json.contains("\"role\""))
        assertTrue(json.contains("\"Button\""))
        assertTrue(json.contains("\"totalElements\""))
        assertTrue(json.contains("\"taggedElements\""))
        
        // Deserialize back
        val deserialized = UISnapshot.fromJson(json)
        
        assertEquals(snapshot.screenId, deserialized.screenId)
        assertEquals(snapshot.stateId, deserialized.stateId)
        assertEquals(snapshot.deviceId, deserialized.deviceId)
        assertEquals(snapshot.metadata.totalElements, deserialized.metadata.totalElements)
        assertEquals(snapshot.root.children.size, deserialized.root.children.size)
        assertEquals("profile.follow", deserialized.root.children[0].studioTag)
    }

    @Test
    fun `test metadata fields are optional and round trip`() {
        val snapshot = UISnapshot(
            timestamp = 1,
            screenId = "screen",
            stateId = "state",
            deviceId = "device",
            theme = "light",
            root = UIElement(
                id = "element",
                role = "Text",
                bounds = BoundsInfo(0f, 0f, 10f, 10f),
                layout = ElementLayoutInfo(clipped = true),
                style = ElementStyleInfo(foregroundArgb = 0xFFFFFFFF, backgroundArgb = 0xFF000000),
                source = SourceLocation("Example.kt", 12, "Example"),
            ),
            metadata = SnapshotMetadata(1, 1, 0, 0),
        )
        val restored = UISnapshot.fromJson(snapshot.toJson())
        assertTrue(restored.root.layout!!.clipped == true)
        assertEquals("Example.kt", restored.root.source!!.file)
        assertEquals(0xFF000000L, restored.root.style!!.backgroundArgb)
    }

    @Test
    fun `test UISnapshot with nested elements`() {
        val deeplyNested = UIElement(
            id = "text_3_0",
            role = "Text",
            label = "Hello World",
            bounds = BoundsInfo(0f, 0f, 100f, 20f),
            textContent = "Hello World",
            children = emptyList()
        )
        
        val button = UIElement(
            id = "button_2_0_profile.submit",
            studioTag = "profile.submit",
            role = "Button",
            label = "Submit",
            bounds = BoundsInfo(0f, 0f, 100f, 50f),
            isClickable = true,
            children = listOf(deeplyNested)
        )
        
        val column = UIElement(
            id = "column_1_0",
            role = "Container",
            label = null,
            bounds = BoundsInfo(0f, 0f, 360f, 600f),
            children = listOf(button)
        )
        
        val root = UIElement(
            id = "container_0_0",
            role = "Container",
            label = null,
            bounds = BoundsInfo(0f, 0f, 360f, 800f),
            children = listOf(column)
        )
        
        val snapshot = UISnapshot(
            timestamp = System.currentTimeMillis(),
            screenId = "test-screen",
            stateId = "test-state",
            deviceId = "test-device",
            theme = "dark",
            root = root,
            metadata = SnapshotMetadata(
                captureTimeMs = 10L,
                totalElements = 4,
                taggedElements = 1,
                interactiveElements = 1
            )
        )
        
        val json = snapshot.toJson()
        val deserialized = UISnapshot.fromJson(json)
        
        // Verify deep nesting is preserved
        assertEquals(1, deserialized.root.children.size)
        assertEquals(1, deserialized.root.children[0].children.size)
        assertEquals(1, deserialized.root.children[0].children[0].children.size)
        assertEquals("Hello World", deserialized.root.children[0].children[0].children[0].textContent)
    }

    @Test
    fun `test SnapshotMetadata tracks statistics`() {
        val metadata = SnapshotMetadata(
            captureTimeMs = 100L,
            totalElements = 50,
            taggedElements = 15,
            interactiveElements = 10,
            accessibilityIssues = 3
        )
        
        assertTrue(metadata.captureTimeMs > 0)
        assertEquals(50, metadata.totalElements)
        assertEquals(15, metadata.taggedElements)
        assertEquals(10, metadata.interactiveElements)
        assertEquals(3, metadata.accessibilityIssues)
    }

    @Test
    fun `test UIElement with properties map`() {
        val element = UIElement(
            id = "text_0_0",
            role = "Text",
            label = "Heading",
            bounds = BoundsInfo(0f, 0f, 200f, 30f),
            properties = mapOf(
                "isHeading" to "true",
                "stateDescription" to "expanded"
            ),
            children = emptyList()
        )
        
        assertEquals("true", element.properties["isHeading"])
        assertEquals("expanded", element.properties["stateDescription"])
    }
}
