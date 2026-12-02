package com.grappim.koillectionmobile

import com.grappim.kit.crash.CrashReporter

/** fdroid, and gplay built without `-PgplayBuild`: Settings shows no switch. */
object NoCrashReporter : CrashReporter {
    override val isAvailable: Boolean = false

    override fun setCollectionEnabled(enabled: Boolean) = Unit

    override fun recordException(throwable: Throwable) = Unit

    override fun log(message: String) = Unit
}
