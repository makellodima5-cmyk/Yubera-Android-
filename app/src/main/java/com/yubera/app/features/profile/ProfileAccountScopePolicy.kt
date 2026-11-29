package com.yubera.app.features.profile

/** Detects when account-scoped profile cache state must not be reused. */
internal fun profileCacheAccountChanged(previousAccountId: String?, currentAccountId: String?): Boolean =
    previousAccountId != currentAccountId
