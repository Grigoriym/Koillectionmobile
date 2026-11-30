package com.grappim.koillectionmobile.core.ui

import androidx.compose.runtime.compositionLocalOf

/**
 * How many times in this run the app got local network access (Android 17). The logged-in shell
 * provides it and counts up after each grant. [EmptyOrError] presses its retry button once when the
 * count goes up, so a load that failed while access was off runs again.
 */
val LocalNetworkGrants = compositionLocalOf { 0 }
