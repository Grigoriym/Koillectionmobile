package com.grappim.koillectionmobile.feature.settings.ui

import com.grappim.kit.crash.CrashReporter
import com.grappim.kit.testing.MainDispatcherRule
import com.grappim.koillectionmobile.core.storage.CrashReportingStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CrashReportingViewModelTest {

    private val mainDispatcherRule = MainDispatcherRule()
    private val storage = FakeCrashReportingStorage()

    @BeforeTest
    fun setup() {
        mainDispatcherRule.setup()
    }

    @AfterTest
    fun tearDown() {
        mainDispatcherRule.tearDown()
    }

    @Test
    fun `the switch shows only where a reporter is available`() = runTest {
        assertTrue(CrashReportingViewModel(storage, FakeCrashReporter(isAvailable = true)).uiState.value.isAvailable)
        assertFalse(CrashReportingViewModel(storage, FakeCrashReporter(isAvailable = false)).uiState.value.isAvailable)
    }

    @Test
    fun `the switch follows the stored choice`() = runTest {
        val viewModel = CrashReportingViewModel(storage, FakeCrashReporter(isAvailable = true))
        assertFalse(viewModel.uiState.value.isEnabled)

        storage.value.value = true

        assertTrue(viewModel.uiState.value.isEnabled)
    }

    @Test
    fun `a toggle stores the choice`() = runTest {
        val viewModel = CrashReportingViewModel(storage, FakeCrashReporter(isAvailable = true))

        viewModel.uiState.value.onToggle(true)

        assertEquals(listOf(true), storage.writes)
        assertTrue(viewModel.uiState.value.isEnabled)
    }

    private class FakeCrashReportingStorage : CrashReportingStorage {
        val value = MutableStateFlow(false)
        val writes = mutableListOf<Boolean>()
        override val crashReportingEnabled: Flow<Boolean> = value

        override suspend fun setCrashReportingEnabled(enabled: Boolean) {
            writes += enabled
            value.value = enabled
        }
    }

    private class FakeCrashReporter(override val isAvailable: Boolean) : CrashReporter {
        override fun setCollectionEnabled(enabled: Boolean) = Unit

        override fun recordException(throwable: Throwable) = Unit

        override fun log(message: String) = Unit
    }
}
