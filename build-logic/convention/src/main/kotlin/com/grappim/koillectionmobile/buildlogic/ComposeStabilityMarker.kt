package com.grappim.koillectionmobile.buildlogic

import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

// Lets the Compose Compiler embed a stability marker on this module's classes, without pulling in
// any Compose UI toolkit (Foundation/Material3/Navigation/...). For `*/domain` modules whose types
// are consumed as Composable parameters elsewhere: without this, the Compose compiler in a
// downstream UI module has no marker to trust and defaults every such class to Unstable, even a
// fully `val`, ImmutableList-using data class — see wallosmobile's docs/compose/stability-reports.md.
//
// compose-runtime is `implementation`, not `compileOnly`: Kotlin/Native does not support a
// `compileOnly` dependency and warns on every iOS target (M14.24). The consuming UI modules carry
// compose-runtime anyway, so the app gains no new dependency. A native test compilation
// (`compileTestKotlinIosArm64`) needs it too, and gets it from `commonMain` now (M3.3).
fun Project.configureComposeStabilityMarker() {
    pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

    extensions.configure<KotlinMultiplatformExtension> {
        sourceSets.apply {
            commonMain.dependencies {
                implementation(libs.findLibrary("jetbrains.compose.runtime").get())
            }
        }
    }
}
