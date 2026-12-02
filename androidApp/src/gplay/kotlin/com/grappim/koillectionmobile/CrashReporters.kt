package com.grappim.koillectionmobile

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.grappim.kit.crash.CrashReporter

/**
 * Firebase starts only when the google-services plugin ran (`-PgplayBuild`). A gplay build without
 * it gets the no-op reporter instead of a crash at the first Crashlytics call.
 */
fun Context.createCrashReporter(): CrashReporter =
    if (FirebaseApp.getApps(this).isEmpty()) NoCrashReporter else CrashlyticsReporter(FirebaseCrashlytics.getInstance())

private class CrashlyticsReporter(private val crashlytics: FirebaseCrashlytics) : CrashReporter {
    override val isAvailable: Boolean = true

    override fun setCollectionEnabled(enabled: Boolean) {
        crashlytics.isCrashlyticsCollectionEnabled = enabled
    }

    override fun recordException(throwable: Throwable) {
        crashlytics.recordException(throwable)
    }

    override fun log(message: String) {
        crashlytics.log(message)
    }
}
