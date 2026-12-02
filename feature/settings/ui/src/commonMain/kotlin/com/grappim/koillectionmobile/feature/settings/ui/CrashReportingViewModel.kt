package com.grappim.koillectionmobile.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grappim.kit.crash.CrashReporter
import com.grappim.kit.domain.resultOf
import com.grappim.kit.logger.LogPriority
import com.grappim.kit.logger.logcat
import com.grappim.koillectionmobile.core.storage.CrashReportingStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/**
 * The crash-reporting switch. It only stores the choice: `KoillectionApp` passes each stored value
 * to [CrashReporter.setCollectionEnabled]. Ported from wallosmobile's `InterfaceViewModel`.
 */
@KoinViewModel
class CrashReportingViewModel(private val crashReportingStorage: CrashReportingStorage, crashReporter: CrashReporter) :
    ViewModel() {

    private val _uiState = MutableStateFlow(
        CrashReportingUiState(isAvailable = crashReporter.isAvailable, onToggle = ::onToggle)
    )
    val uiState: StateFlow<CrashReportingUiState> = _uiState.asStateFlow()

    init {
        crashReportingStorage.crashReportingEnabled
            .onEach { enabled -> _uiState.update { it.copy(isEnabled = enabled) } }
            .launchIn(viewModelScope)
    }

    private fun onToggle(enabled: Boolean) {
        viewModelScope.launch {
            resultOf { crashReportingStorage.setCrashReportingEnabled(enabled) }
                .onFailure {
                    logcat(priority = LogPriority.WARN, throwable = it) { "Storing crash-reporting consent failed" }
                }
        }
    }
}
