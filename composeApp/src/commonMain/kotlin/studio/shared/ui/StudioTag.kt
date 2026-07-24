package studio.shared.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

/**
 * Stable element identifier for AI-driven UI understanding and interaction.
 *
 * Convention: `"screen.element"` (e.g., `"profile.follow"`, `"profile.message"`)
 *
 * Example usage:
 * ```
 * Button(
 *     onClick = { /* ... */ },
 *     modifier = Modifier.studioTag("profile.follow")
 * ) {
 *     Text("Follow")
 * }
 * ```
 *
 * This modifier allows AI agents to:
 * - Identify elements across state changes
 * - Generate interaction commands
 * - Track element hierarchy
 * - Create semantic snapshots
 *
 * Implementation Note: This uses Compose's testTag with a "studio:" prefix
 * to avoid conflicts with actual test tags. The Studio snapshot system
 * recognizes this prefix and extracts it as a studio tag.
 */
fun Modifier.studioTag(id: String): Modifier {
    return this.testTag("studio:$id")
}
