package studio.semantic

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsOwner

/**
 * Captures semantic UI structure from Compose semantics tree.
 * This service traverses the current composition and extracts
 * structural information that AI agents can understand.
 */
class UISnapshotCapture {

    /**
     * Capture a snapshot from the current semantics tree.
     *
     * @param owner SemanticsOwner from the current composition
     * @param screenId Current screen identifier
     * @param stateId Current state identifier
     * @param deviceId Current device identifier
     * @param theme Current theme (light/dark)
     * @return Complete UI snapshot
     */
    fun capture(
        owner: SemanticsOwner,
        screenId: String,
        stateId: String,
        deviceId: String,
        theme: String
    ): UISnapshot {
        val startTime = System.currentTimeMillis()
        val rootNode = owner.rootSemanticsNode
        
        val rootElement = traverseNode(rootNode)
        val stats = collectStats(rootElement)
        val captureTime = System.currentTimeMillis() - startTime

        val duplicateTags = collectStudioTags(rootElement)
            .groupingBy { it }
            .eachCount()
            .filterValues { it > 1 }
            .keys
            .sorted()
        return UISnapshot(
            timestamp = System.currentTimeMillis(),
            screenId = screenId,
            stateId = stateId,
            deviceId = deviceId,
            theme = theme,
            root = rootElement,
            metadata = SnapshotMetadata(
                captureTimeMs = captureTime,
                totalElements = stats.total,
                taggedElements = stats.tagged,
                interactiveElements = stats.interactive,
                accessibilityIssues = stats.a11yIssues,
                duplicateStudioTags = duplicateTags,
            )
        )
    }

    /**
     * Recursively traverse a semantics node and convert to UIElement.
     */
    private fun traverseNode(
        node: SemanticsNode,
        depth: Int = 0,
        index: Int = 0
    ): UIElement {
        val config = node.config
        val studioTag = extractStudioTag(node)
        val role = node.extractRole()
        val label = node.extractContentDescription() ?: node.extractText()
        val bounds = BoundsInfo.from(node.boundsInWindow)
        val isEnabled = !config.contains(androidx.compose.ui.semantics.SemanticsProperties.Disabled)
        val isClickable = node.isClickable()
        val isFocusable = node.isFocusable()
        val textContent = node.extractText()
        val contentDescription = node.extractContentDescription()
        val testTag = extractTestTag(node)
        val metadata = StudioElementMetadataRegistry.find(studioTag)

        // Generate stable ID based on hierarchy
        val id = buildString {
            append(role.lowercase())
            append("_")
            append(depth)
            append("_")
            append(index)
            if (studioTag != null) {
                append("_")
                append(studioTag)
            }
        }

        // Recursively process children
        val children = node.children.mapIndexed { idx, child ->
            traverseNode(child, depth + 1, idx)
        }

        // Additional properties
        val properties = mutableMapOf<String, String>()
        if (config.contains(androidx.compose.ui.semantics.SemanticsProperties.StateDescription)) {
            properties["stateDescription"] = config[androidx.compose.ui.semantics.SemanticsProperties.StateDescription]
        }
        if (config.contains(androidx.compose.ui.semantics.SemanticsProperties.Heading)) {
            properties["isHeading"] = "true"
        }

        return UIElement(
            id = id,
            studioTag = studioTag,
            role = role,
            label = label,
            bounds = bounds,
            isEnabled = isEnabled,
            isClickable = isClickable,
            isFocusable = isFocusable,
            isVisible = bounds.width > 0 && bounds.height > 0,
            textContent = textContent,
            contentDescription = contentDescription,
            testTag = testTag,
            children = children,
            properties = properties,
            layout = metadata?.layout,
            style = metadata?.style,
            source = metadata?.source,
        )
    }

    /**
     * Extract studio tag from node if present.
     * This requires looking at the underlying Compose modifiers.
     * For now, we'll use test tag as fallback until we can properly
     * introspect the modifier chain.
     */
    private fun extractStudioTag(node: SemanticsNode): String? {
        // TODO: Implement proper modifier chain introspection
        // For now, we'll use a convention where test tags starting with
        // "studio:" are treated as studio tags
        val testTag = extractTestTag(node)
        return if (testTag?.startsWith("studio:") == true) {
            testTag.removePrefix("studio:")
        } else {
            null
        }
    }

    /**
     * Extract test tag from semantics node.
     */
    private fun extractTestTag(node: SemanticsNode): String? {
        val config = node.config
        return if (config.contains(androidx.compose.ui.semantics.SemanticsProperties.TestTag)) {
            config[androidx.compose.ui.semantics.SemanticsProperties.TestTag]
        } else {
            null
        }
    }

    /**
     * Collect statistics about the UI tree.
     */
    private fun collectStudioTags(element: UIElement): List<String> =
        listOfNotNull(element.studioTag) + element.children.flatMap(::collectStudioTags)

    private fun collectStats(element: UIElement): UIStats {
        var total = 1
        var tagged = if (element.studioTag != null) 1 else 0
        var interactive = if (element.isClickable || element.isFocusable) 1 else 0
        var a11yIssues = 0

        // Check for accessibility issues
        if (element.isClickable && element.label == null) {
            a11yIssues++ // Clickable without label
        }
        if (element.bounds.width < 48 && element.bounds.height < 48 && element.isClickable) {
            a11yIssues++ // Touch target too small
        }

        // Recurse through children
        for (child in element.children) {
            val childStats = collectStats(child)
            total += childStats.total
            tagged += childStats.tagged
            interactive += childStats.interactive
            a11yIssues += childStats.a11yIssues
        }

        return UIStats(total, tagged, interactive, a11yIssues)
    }

    private data class UIStats(
        val total: Int,
        val tagged: Int,
        val interactive: Int,
        val a11yIssues: Int
    )
}
