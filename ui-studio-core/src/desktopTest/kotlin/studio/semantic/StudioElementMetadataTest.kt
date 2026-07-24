package studio.semantic

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class StudioElementMetadataTest {
    @AfterTest fun clear() = StudioElementMetadataRegistry.clear()

    @Test fun `stores only explicit metadata`() {
        StudioElementMetadataRegistry.register(StudioElementMetadata("login.submit", source = SourceLocation("Login.kt", 10)))
        assertEquals("Login.kt", StudioElementMetadataRegistry.find("login.submit")?.source?.file)
        assertEquals(null, StudioElementMetadataRegistry.find("unknown"))
    }

    @Test fun `rejects blank tags`() {
        assertFailsWith<IllegalArgumentException> { StudioElementMetadataRegistry.register(StudioElementMetadata("")) }
    }

    @Test fun `reference counting removes metadata only after final owner`() {
        val value = StudioElementMetadata("login.submit", source = SourceLocation("Login.kt", 10))
        StudioElementMetadataRegistry.register(value)
        StudioElementMetadataRegistry.register(value)
        StudioElementMetadataRegistry.unregister(value)
        assertEquals(value, StudioElementMetadataRegistry.find(value.tag))
        StudioElementMetadataRegistry.unregister(value)
        assertEquals(null, StudioElementMetadataRegistry.find(value.tag))
    }
}
