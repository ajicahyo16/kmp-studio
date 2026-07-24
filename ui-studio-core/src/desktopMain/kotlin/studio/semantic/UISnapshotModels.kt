package studio.semantic

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Represents a complete snapshot of the UI structure at a moment in time.
 * This is the root data structure exported to AI agents.
 */
@Serializable
data class UISnapshot(
    val timestamp: Long = System.currentTimeMillis(),
    val screenId: String,
    val stateId: String,
    val deviceId: String,
    val theme: String,
    val root: UIElement,
    val metadata: SnapshotMetadata
) {
    fun toJson(): String = json.encodeToString(this)

    companion object {
        private val json = Json {
            prettyPrint = true
            encodeDefaults = true
        }

        fun fromJson(jsonString: String): UISnapshot = json.decodeFromString(jsonString)
    }
}

/**
 * Metadata about the snapshot capture process.
 */
@Serializable
data class SnapshotMetadata(
    val captureTimeMs: Long,
    val totalElements: Int,
    val taggedElements: Int,
    val interactiveElements: Int,
    val accessibilityIssues: Int = 0,
    val duplicateStudioTags: List<String> = emptyList(),
)

/**
 * Represents a single UI element with semantic information.
 */
@Serializable
data class UIElement(
    val id: String, // Generated ID
    val studioTag: String? = null, // Optional stable tag from studioTag()
    val role: String, // Button, TextField, Text, Image, Container, etc.
    val label: String? = null, // Content description or text content
    val bounds: BoundsInfo,
    val isEnabled: Boolean = true,
    val isClickable: Boolean = false,
    val isFocusable: Boolean = false,
    val isVisible: Boolean = true,
    val textContent: String? = null,
    val contentDescription: String? = null,
    val testTag: String? = null, // Compose testTag if present
    val children: List<UIElement> = emptyList(),
    val properties: Map<String, String> = emptyMap(), // Additional properties
    val layout: ElementLayoutInfo? = null,
    val style: ElementStyleInfo? = null,
    val source: SourceLocation? = null,
)

@Serializable
data class ElementStyleInfo(
    val foregroundArgb: Long? = null,
    val backgroundArgb: Long? = null,
    val fontFamily: String? = null,
    val fontSizeSp: Float? = null,
    val fontWeight: Int? = null,
    val lineHeightSp: Float? = null,
)

@Serializable
data class ElementLayoutInfo(
    val paddingStartDp: Float? = null,
    val paddingTopDp: Float? = null,
    val paddingEndDp: Float? = null,
    val paddingBottomDp: Float? = null,
    val clipped: Boolean? = null,
)

@Serializable
data class SourceLocation(
    val file: String,
    val line: Int? = null,
    val symbol: String? = null,
)

/**
 * Position and size information for an element.
 */
@Serializable
data class BoundsInfo(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val width: Float = right - left,
    val height: Float = bottom - top
) {
    companion object {
        fun from(rect: Rect) = BoundsInfo(
            left = rect.left,
            top = rect.top,
            right = rect.right,
            bottom = rect.bottom
        )
    }
}

/**
 * Extract role name from SemanticsNode.
 */
internal fun SemanticsNode.extractRole(): String {
    val config = this.config
    return when {
        config.contains(androidx.compose.ui.semantics.SemanticsProperties.Role) -> {
            val role = config[androidx.compose.ui.semantics.SemanticsProperties.Role]
            role.toString()
        }
        config.contains(androidx.compose.ui.semantics.SemanticsActions.OnClick) -> "Button"
        config.contains(androidx.compose.ui.semantics.SemanticsProperties.EditableText) -> "TextField"
        config.contains(androidx.compose.ui.semantics.SemanticsProperties.Text) -> "Text"
        else -> "Container"
    }
}

/**
 * Extract text content from SemanticsNode.
 */
internal fun SemanticsNode.extractText(): String? {
    val config = this.config
    return when {
        config.contains(androidx.compose.ui.semantics.SemanticsProperties.Text) -> {
            val texts = config[androidx.compose.ui.semantics.SemanticsProperties.Text]
            texts.joinToString(" ") { it.text }
        }
        config.contains(androidx.compose.ui.semantics.SemanticsProperties.EditableText) -> {
            val text = config[androidx.compose.ui.semantics.SemanticsProperties.EditableText]
            text.text
        }
        else -> null
    }
}

/**
 * Extract content description from SemanticsNode.
 */
internal fun SemanticsNode.extractContentDescription(): String? {
    val config = this.config
    return if (config.contains(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription)) {
        val descriptions = config[androidx.compose.ui.semantics.SemanticsProperties.ContentDescription]
        descriptions.joinToString(" ")
    } else {
        null
    }
}

/**
 * Check if element is clickable.
 */
internal fun SemanticsNode.isClickable(): Boolean {
    return config.contains(androidx.compose.ui.semantics.SemanticsActions.OnClick)
}

/**
 * Check if element is focusable.
 */
internal fun SemanticsNode.isFocusable(): Boolean {
    return config.contains(androidx.compose.ui.semantics.SemanticsProperties.Focused)
}
