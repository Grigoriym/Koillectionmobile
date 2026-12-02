import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.ApplicationProductFlavor
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import com.grappim.koillectionmobile.buildlogic.AppBuildTypes
import com.grappim.koillectionmobile.buildlogic.AppFlavors
import com.grappim.koillectionmobile.buildlogic.FlavorDimensions
import com.grappim.koillectionmobile.buildlogic.configureComposeStabilityConfig
import com.grappim.koillectionmobile.buildlogic.configureComposeStabilityReports
import com.grappim.koillectionmobile.buildlogic.configureFlavors
import com.grappim.koillectionmobile.buildlogic.configureKotlinAndroid
import com.grappim.koillectionmobile.buildlogic.configureLinting
import com.grappim.koillectionmobile.buildlogic.configureTests
import com.grappim.koillectionmobile.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import java.io.File

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "com.android.application")
            apply(plugin = "org.jetbrains.kotlin.plugin.compose")
            apply(plugin = "io.insert-koin.compiler.plugin")

            configureComposeStabilityReports()
            configureComposeStabilityConfig()

            extensions.configure<ApplicationExtension> {
                defaultConfig.apply {
                    targetSdk = libs.findVersion("targetSdk").get().toString().toInt()
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }

                configureAppSigningConfigs(rootDir)
                configureAppBuildTypes()

                bundle {
                    language {
                        enableSplit = false
                    }
                }

                packaging.resources.excludes.apply {
                    add("META-INF/ASL2.0")
                    add("META-INF/notice.txt")
                    add("META-INF/NOTICE.txt")
                    add("META-INF/NOTICE")
                    add("META-INF/license.txt")
                    add("DEPENDENCIES")
                }

                buildFeatures.apply {
                    compose = true
                }

                configureFlavors(this) { flavor ->
                    if (this is ApplicationProductFlavor) {
                        signingConfig = signingConfigs.getByName("${flavor.title}Release")
                    }
                }
                configureKotlinAndroid(this)
            }

            // The Variant API, not the DSL: a flavor-level signingConfig applies to every build
            // type of that flavor, so only this way reaches the one (fdroid, debug) variant.
            extensions.configure<ApplicationAndroidComponentsExtension> {
                onVariants(
                    selector().withBuildType("debug").withFlavor(FlavorDimensions.STORE.name to AppFlavors.FDROID.title)
                ) { variant ->
                    variant.signingConfig.setConfig(
                        extensions.getByType(ApplicationExtension::class.java).signingConfigs.getByName("fdroidDebug")
                    )
                }
            }

            // `:androidApp` holds MainActivity and the Koin startup glue — real Kotlin that
            // the gates have to cover, even though it is not a KMP module.
            configureTests()
            configureLinting()
        }
    }
}

// One release key per store flavor, set on the flavor, so `gplayDebug` keeps AGP's own debug key.
// The keystores sit at the repo root (gitignored); the passwords come from env vars.
private fun ApplicationExtension.configureAppSigningConfigs(rootDir: File) {
    signingConfigs {
        AppFlavors.entries.forEach { flavor ->
            create("${flavor.title}Release") {
                val envSuffix = flavor.title.uppercase()
                storeFile = File(rootDir, "koillection_mobile_${flavor.title}.jks")
                storePassword = System.getenv("KOILLECTION_STORE_PASS_$envSuffix")
                keyAlias = System.getenv("KOILLECTION_ALIAS_$envSuffix")
                keyPassword = System.getenv("KOILLECTION_KEY_PASS_$envSuffix")
                enableV2Signing = true
                enableV3Signing = true
            }
        }

        // The F-Droid debug channel needs a key that is the same on every machine and CI run
        // (AGP's debug key is per machine), so a device can update in place between builds.
        create("fdroidDebug") {
            storeFile = File(rootDir, "koillection_mobile_fdroid_debug.jks")
            storePassword = System.getenv("KOILLECTION_STORE_PASS_FDROID_DEBUG")
            keyAlias = System.getenv("KOILLECTION_ALIAS_FDROID_DEBUG")
            keyPassword = System.getenv("KOILLECTION_KEY_PASS_FDROID_DEBUG")
            enableV2Signing = true
            enableV3Signing = true
        }
    }
}

private fun ApplicationExtension.configureAppBuildTypes() {
    buildTypes {
        debug {
            applicationIdSuffix = AppBuildTypes.DEBUG.applicationIdSuffix

            isDebuggable = true
            isMinifyEnabled = false
            isShrinkResources = false
        }
        release {
            applicationIdSuffix = AppBuildTypes.RELEASE.applicationIdSuffix

            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
