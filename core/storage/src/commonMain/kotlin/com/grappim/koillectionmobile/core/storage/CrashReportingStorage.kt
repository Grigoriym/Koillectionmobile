package com.grappim.koillectionmobile.core.storage

import kotlinx.coroutines.flow.Flow

/**
 * The user's crash-reporting consent (gplay only). It belongs to the install, not the account:
 * [SessionStorage.clearSession] leaves it alone.
 */
interface CrashReportingStorage {

    /** `false` (opt-in) until the user turns it on. */
    val crashReportingEnabled: Flow<Boolean>

    suspend fun setCrashReportingEnabled(enabled: Boolean)
}
