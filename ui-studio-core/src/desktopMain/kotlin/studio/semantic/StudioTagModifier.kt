package studio.semantic

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.unit.Constraints

/**
 * Stable element identifier for AI-driven UI understanding and interaction.
 *
 * Convention: `"screen.element"` (e.g., `"login.email"`, `"login.submit"`)
 *
 * Example usage:
 * ```
 * Button(
 *     onClick = { /* ... */ },
 *     modifier = Modifier.studioTag("login.submit")
 * ) {
 *     Text("Sign In")
 * }
 * ```
 *
 * This modifier allows AI agents to:
 * - Identify elements across state changes
 * - Generate interaction commands
 * - Track element hierarchy
 * - Create semantic snapshots
 */
fun Modifier.studioTag(id: String): Modifier {
    return this.then(StudioTagModifier(id))
}

/**
 * Internal modifier implementation that stores the studio tag ID.
 */
private data class StudioTagModifier(
    val id: String
) : LayoutModifier {
    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.place(0, 0)
        }
    }

    override fun toString(): String = "StudioTagModifier(id=$id)"
}

/**
 * Extension to extract studio tag from a modifier chain.
 */
fun Modifier.getStudioTag(): String? {
    return foldIn<String?>(null) { acc, element ->
        if (element is StudioTagModifier) element.id else acc
    }
}
