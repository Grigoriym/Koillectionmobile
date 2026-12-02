package com.grappim.koillectionmobile

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import com.grappim.kit.crash.CrashReporter
import com.grappim.koillectionmobile.composeapp.di.KoinApp
import com.grappim.koillectionmobile.core.storage.CrashReportingStorage
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import org.koin.plugin.module.dsl.startKoin

class KoillectionApp :
    Application(),
    SingletonImageLoader.Factory {

    private val imageLoader: ImageLoader by inject()

    private val crashReporter: CrashReporter by inject()

    private val crashReportingStorage: CrashReportingStorage by inject()

    override fun onCreate() {
        super.onCreate()

        startKoin<KoinApp> {
            androidContext(this@KoillectionApp)
            // The reporter is flavor code, so it comes from here, not from `AppModule`.
            modules(module { single<CrashReporter> { createCrashReporter() } })
        }

        // The user's choice in Settings; until they turn it on, the manifest keeps it off.
        crashReportingStorage.crashReportingEnabled
            .onEach { enabled -> crashReporter.setCollectionEnabled(enabled) }
            .launchIn(MainScope())
    }

    /**
     * Coil asks for its singleton on the first `AsyncImage`, after `onCreate` has started Koin.
     * The loader from `AppModule` sends the user's custom headers with each image request.
     */
    override fun newImageLoader(context: PlatformContext): ImageLoader = imageLoader
}
