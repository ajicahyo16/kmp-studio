package studio.shared.domain.identity

import studio.shared.domain.model.AvatarSpec
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class InMemoryIdentityRepositoryTest {
    @Test
    fun spinCanOnlyBeClaimedOnce() = runSuspend {
        val repository = InMemoryIdentityRepository()
        repository.createProfile(
            userId = "user-1",
            anonId = "anon-1",
            username = "wanderer",
            avatarSpec = AvatarSpec()
        )

        val first = repository.claimNewUserSpin("user-1")
        val second = repository.claimNewUserSpin("user-1")

        assertTrue(first.spinClaimed)
        assertEquals(first.lastSpinReward, second.lastSpinReward)
        assertEquals(first.user.coins, second.user.coins)
    }

    @Test
    fun logoutRemovesRestorableSession() = runSuspend {
        val repository = InMemoryIdentityRepository()
        repository.createProfile(
            userId = "user-1",
            anonId = "anon-1",
            username = "wanderer",
            avatarSpec = AvatarSpec()
        )

        repository.revokeSessions("user-1")

        assertNull(repository.getCurrentUser("user-1"))
        assertIs<IdentityRestoreResult.NoSession>(repository.restoreSession())
    }

    @Test
    fun activeProfileCanBeRestoredAfterRestart() = runSuspend {
        val repository = InMemoryIdentityRepository()
        val created = repository.createProfile(
            userId = "user-1",
            anonId = "anon-1",
            username = "wanderer",
            avatarSpec = AvatarSpec()
        )

        val restored = assertIs<IdentityRestoreResult.Active>(
            repository.restoreSession()
        )

        assertEquals(created, restored.session)
    }
}

private fun runSuspend(block: suspend () -> Unit) {
    var outcome: Result<Unit>? = null
    block.startCoroutine(object : Continuation<Unit> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(result: Result<Unit>) {
            outcome = result
        }
    })
    checkNotNull(outcome).getOrThrow()
}
