package com.grappim.koillectionmobile.composeapp

import coil3.ImageLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.withContext

/**
 * Empties the image loader's memory and disk caches each time [isLoggedIn] is `false`
 * (MASVS-PRIVACY-4), so the server's images do not stay on the device for the next login.
 *
 * The drawer's Log out and a silent re-login that the server rejects both end the session the same
 * way: `SessionStorage.isLoggedIn` turns `false` (M14.28). A start while logged out clears too,
 * which removes images that a killed process left behind. It never returns; cancel it.
 */
suspend fun clearImageCachesWhenLoggedOut(isLoggedIn: Flow<Boolean>, imageLoader: ImageLoader) {
    isLoggedIn
        .distinctUntilChanged()
        .filter { loggedIn -> !loggedIn }
        .collect {
            imageLoader.memoryCache?.clear()
            withContext(Dispatchers.IO) { imageLoader.diskCache?.clear() }
        }
}
