package com.grappim.koillectionmobile.core.storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Shares the session's DataStore file: every write there re-emits, hence `distinctUntilChanged`. */
internal class CrashReportingStorageImpl(private val dataStore: DataStore<Preferences>) : CrashReportingStorage {

    override val crashReportingEnabled: Flow<Boolean> = dataStore.data
        .map { it[KEY_CRASH_REPORTING_ENABLED] ?: false }
        .distinctUntilChanged()

    override suspend fun setCrashReportingEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_CRASH_REPORTING_ENABLED] = enabled }
    }

    private companion object {
        val KEY_CRASH_REPORTING_ENABLED = booleanPreferencesKey("crash_reporting_enabled")
    }
}
