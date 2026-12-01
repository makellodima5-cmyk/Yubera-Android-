package com.yubera.app.core.startup

import com.yubera.app.core.session.SessionStateProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class StartupCoordinatorTest {

    @Test
    fun initializeRoutesToHomeWhenSessionCanBeRestored() = runTest {
        val sessionProvider = FakeSessionStateProvider(hasSession = true)
        val coordinator = StartupCoordinator(sessionProvider)

        val destination = coordinator.initialize()

        assertEquals(StartupDestination.Home, destination)
        assertEquals(1, sessionProvider.readCount)
    }

    @Test
    fun initializeRoutesToSignInWhenNoSessionCanBeRestored() = runTest {
        val sessionProvider = FakeSessionStateProvider(hasSession = false)
        val coordinator = StartupCoordinator(sessionProvider)

        val destination = coordinator.initialize()

        assertEquals(StartupDestination.SignIn, destination)
        assertEquals(1, sessionProvider.readCount)
    }

    @Test
    fun initializeFallsBackToSignInWhenSessionRestoreTimesOut() = runTest {\n        val sessionProvider = SlowSessionStateProvider()\n        val coordinator = StartupCoordinator(sessionProvider)\n\n        val destination = coordinator.initialize()\n\n        assertEquals(StartupDestination.SignIn, destination)\n    }\n\n    private class SlowSessionStateProvider : SessionStateProvider {\n        override suspend fun hasRestorableSession(): Boolean {\n            delay(StartupCoordinator.SESSION_RESTORE_TIMEOUT_MS + 1_000L)\n            return true\n        }\n    }\n\n    private class FakeSessionStateProvider(
        private val hasSession: Boolean
    ) : SessionStateProvider {
        var readCount: Int = 0
            private set

        override suspend fun hasRestorableSession(): Boolean {
            readCount += 1
            return hasSession
        }
    }
}
