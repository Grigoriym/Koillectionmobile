package com.grappim.koillectionmobile

import android.content.Context
import com.grappim.kit.crash.CrashReporter

/** The fdroid flavor has no crash reporting. */
@Suppress("UnusedReceiverParameter")
fun Context.createCrashReporter(): CrashReporter = NoCrashReporter
