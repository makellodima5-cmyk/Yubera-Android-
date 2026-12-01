package com.yubera.app.core.startup

import com.yubera.app.core.session.SessionStateProvider
import javax.inject.Inject
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Resolves the first app destination from the currently available session state.
 *
 * Authentication-specific behavior belongs in SessionStateProvider, not here.
 * Startup must remain responsive if session restoration is slow or the network is unavailable.
 */
class StartupCoordinator @Inject constructor(
    private val sessionStateProvider: SessionStateProvider
) {
    suspend fun initialize(): StartupDestination =
        withTimeoutOrNull(SESSION_RESTORE_TIMEOUT_MS) {
            if (sessionStateProvider.hasRestorableSession()) {
                StartupDestination.Home
            } else {
                StartupDestination.SignIn
            }
        } ?: StartupDestination.SignIn

    companion object {
        const val SESSION_RESTORE_TIMEOUT_MS = 8_000L
    }
}
