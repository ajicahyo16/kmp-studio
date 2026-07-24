package studio.inspection

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import studio.semantic.UIElement
import studio.semantic.UISnapshot
import studio.semantic.BoundsInfo

class InspectionController {
    var inspectionEnabled by mutableStateOf(false)
        private set
    var selected by mutableStateOf<InspectedElement?>(null)
        private set
    var hovered by mutableStateOf<InspectedElement?>(null)
        private set
    var duplicateStudioTags by mutableStateOf<List<String>>(emptyList())
        private set
    private var viewport: BoundsInfo? = null

    fun setViewport(bounds: BoundsInfo) {
        viewport = bounds
    }

    private fun scopedEntries(snapshot: UISnapshot?) = snapshot?.allElements().orEmpty().filter { (element, _) ->
        viewport?.let { bounds ->
            element.bounds.left >= bounds.left && element.bounds.top >= bounds.top &&
                element.bounds.right <= bounds.right && element.bounds.bottom <= bounds.bottom
        } ?: true
    }.distinctBy { (element, _) ->
        "${element.id}:${element.bounds.left}:${element.bounds.top}:${element.bounds.right}:${element.bounds.bottom}"
    }

    fun setEnabled(enabled: Boolean) {
        inspectionEnabled = enabled
    }

    fun clear() {
        selected = null
        hovered = null
    }

    fun update(snapshot: UISnapshot?) {
        val entries = scopedEntries(snapshot)
        duplicateStudioTags = entries.mapNotNull { it.first.studioTag }
            .groupingBy { it }
            .eachCount()
            .filterValues { it > 1 }
            .keys
            .sorted()
        val current = selected ?: return
        selected = entries.firstOrNull { it.first.id == current.id }?.let(::inspect)
    }

    fun select(identity: String, snapshot: UISnapshot?): InspectionSelection {
        val entries = scopedEntries(snapshot)
        val matches = entries.filter { (element, _) ->
            element.id == identity || element.studioTag == identity || element.testTag == identity
        }
        return when (matches.size) {
            0 -> InspectionSelection.Missing(identity)
            1 -> inspect(matches.single()).also { selected = it }.let(InspectionSelection::Selected)
            else -> InspectionSelection.Ambiguous(identity, matches.map { it.first.id })
        }
    }

    fun selectAt(x: Float, y: Float, snapshot: UISnapshot?): InspectionSelection {
        val matches = scopedEntries(snapshot)
            .filter { (element, _) -> element.isVisible && x in element.bounds.left..element.bounds.right && y in element.bounds.top..element.bounds.bottom }
            .sortedBy { (element, _) -> element.bounds.width * element.bounds.height }
        return when (matches.size) {
            0 -> InspectionSelection.Missing("$x,$y")
            else -> inspect(matches.first()).also { selected = it }.let(InspectionSelection::Selected)
        }
    }

    fun hoverAt(x: Float, y: Float, snapshot: UISnapshot?) {
        hovered = scopedEntries(snapshot)
            .filter { (element, _) -> element.isVisible && x in element.bounds.left..element.bounds.right && y in element.bounds.top..element.bounds.bottom }
            .minByOrNull { (element, _) -> element.bounds.width * element.bounds.height }
            ?.let(::inspect)
    }

    fun clearHover() { hovered = null }

    fun snapshot(snapshot: UISnapshot?): InspectionSnapshot? = snapshot?.let {
        InspectionSnapshot(
            screenId = it.screenId,
            stateId = it.stateId,
            deviceId = it.deviceId,
            theme = it.theme,
            selected = selected,
            duplicateStudioTags = duplicateStudioTags,
        )
    }

    private fun inspect(entry: Pair<UIElement, List<String>>): InspectedElement {
        val (element, path) = entry
        return InspectedElement(
            id = element.id,
            studioTag = element.studioTag,
            testTag = element.testTag,
            role = element.role,
            label = element.label,
            bounds = element.bounds,
            isEnabled = element.isEnabled,
            isClickable = element.isClickable,
            isVisible = element.isVisible,
            properties = element.properties,
            semanticPath = path,
            layout = element.layout,
            style = element.style,
            source = element.source,
        )
    }
}
