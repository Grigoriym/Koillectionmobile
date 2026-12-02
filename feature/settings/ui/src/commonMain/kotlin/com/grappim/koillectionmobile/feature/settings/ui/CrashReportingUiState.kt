package com.grappim.koillectionmobile.feature.settings.ui

/** [isAvailable] is `false` on fdroid, and on gplay built without `-PgplayBuild`: no switch then. */
data class CrashReportingUiState(
    val isAvailable: Boolean = false,
    val isEnabled: Boolean = false,
    val onToggle: (Boolean) -> Unit = {}
)
