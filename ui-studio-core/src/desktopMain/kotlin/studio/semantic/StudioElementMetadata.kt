package studio.semantic

import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.runtime.DisposableEffect

/**
 * Optional facts unavailable from standard Compose semantics.
 * Screen authors may register these after applying `studioTag`; absent facts stay unavailable.
 */
data class StudioElementMetadata(
    val tag: String,
    val layout: ElementLayoutInfo? = null,
    val style: ElementStyleInfo? = null,
    val source: SourceLocation? = null,
)

fun Modifier.studioElementMetadata(
    tag: String,
    layout: ElementLayoutInfo? = null,
    style: ElementStyleInfo? = null,
    source: SourceLocation? = null,
): Modifier = composed {
    val value = StudioElementMetadata(tag, layout, style, source)
    DisposableEffect(value) {
        StudioElementMetadataRegistry.register(value)
        onDispose { StudioElementMetadataRegistry.unregister(value) }
    }
    this
}

object StudioElementMetadataRegistry {
    private data class Entry(val value: StudioElementMetadata, var references: Int)
    private val metadata = linkedMapOf<String, Entry>()

    @Synchronized
    fun register(value: StudioElementMetadata) {
        require(value.tag.isNotBlank()) { "Studio metadata tag cannot be blank" }
        val existing = metadata[value.tag]
        if (existing?.value == value) existing.references++ else metadata[value.tag] = Entry(value, 1)
    }

    @Synchronized
    fun unregister(value: StudioElementMetadata) {
        val existing = metadata[value.tag] ?: return
        if (existing.value != value) return
        if (--existing.references <= 0) metadata.remove(value.tag)
    }

    @Synchronized
    fun find(tag: String?): StudioElementMetadata? = tag?.let { metadata[it]?.value }

    @Synchronized
    fun clear() = metadata.clear()
}
