package com.grappim.koillectionmobile.core.storage

import com.grappim.kit.testing.FakeSecretCipher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CrashReportingStorageImplTest {

    private val dataStore = FakePreferencesDataStore()
    private val storage = CrashReportingStorageImpl(dataStore)

    @Test
    fun `crash reporting is off until the user turns it on`() = runTest {
        assertFalse(storage.crashReportingEnabled.first())
    }

    @Test
    fun `the stored choice reads back`() = runTest {
        storage.setCrashReportingEnabled(true)
        assertTrue(storage.crashReportingEnabled.first())

        storage.setCrashReportingEnabled(false)
        assertFalse(storage.crashReportingEnabled.first())
    }

    @Test
    fun `a session end keeps the choice`() = runTest {
        storage.setCrashReportingEnabled(true)

        SessionStorageImpl(dataStore, FakeSecretCipher()).clearSession()

        assertTrue(storage.crashReportingEnabled.first())
    }
}
