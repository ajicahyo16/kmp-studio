package studio.shared.ui.auth

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class RegisterAvatarSeedsTest {
    @Test
    fun rerollReturnsThreeUniqueSeedsAndChangesEachRound() {
        val firstRound = rerolledAvatarSeeds(1)
        val secondRound = rerolledAvatarSeeds(2)

        assertEquals(3, firstRound.size)
        assertEquals(3, firstRound.distinct().size)
        assertEquals(3, secondRound.size)
        assertEquals(3, secondRound.distinct().size)
        assertNotEquals(firstRound, secondRound)
    }
}
