package studio.inspection

import kotlinx.serialization.Serializable
import studio.semantic.BoundsInfo
import studio.semantic.ElementLayoutInfo
import studio.semantic.ElementStyleInfo
import studio.semantic.SourceLocation
import studio.semantic.UIElement
import studio.semantic.UISnapshot

@Serializable
data class InspectionSnapshot(
    val screenId: String,
    val stateId: String,
    val deviceId: String,
    val theme: String,
    val selected: InspectedElement? = null,
    val duplicateStudioTags: List<String> = emptyList(),
)

@Serializable
data class InspectedElement(
    val id: String,
    val studioTag: String? = null,
    val testTag: String? = null,
    val role: String,
    val label: String? = null,
    val bounds: BoundsInfo,
    val isEnabled: Boolean,
    val isClickable: Boolean,
    val isVisible: Boolean,
    val properties: Map<String, String> = emptyMap(),
    val semanticPath: List<String> = emptyList(),
    val layout: ElementLayoutInfo? = null,
    val style: ElementStyleInfo? = null,
    val source: SourceLocation? = null,
)

sealed interface InspectionSelection {
    data class Selected(val element: InspectedElement) : InspectionSelection
    data class Missing(val identity: String) : InspectionSelection
    data class Ambiguous(val identity: String, val matches: List<String>) : InspectionSelection
}

fun UISnapshot.allElements(): List<Pair<UIElement, List<String>>> {
    fun visit(element: UIElement, path: List<String>): List<Pair<UIElement, List<String>>> =
        listOf(element to path) + element.children.flatMap { visit(it, path + it.id) }
    return visit(root, listOf(root.id))
}
