plugins {
    alias(libs.plugins.koillectionmobile.android.application)
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
}

// Only a gplay build passes `-PgplayBuild`. An fdroid build must not apply these plugins at all:
// they add Firebase resources to every flavor, which F-Droid's scanner and its reproducible-build
// check reject. `plugins {}` cannot read a property, so they are applied here.
if (project.hasProperty("gplayBuild")) {
    apply(plugin = libs.plugins.google.services.get().pluginId)
    apply(plugin = libs.plugins.firebase.crashlytics.get().pluginId)
}

android {
    // AGP puts a "Dependency metadata" block in the APK signing block by default. F-Droid's
    // scanner rejects any extra signing block, so the APKs leave it out. The Play bundle keeps it.
    dependenciesInfo {
        includeInApk = false
    }

    namespace = libs.versions.app.pkg.get()

    defaultConfig {
        applicationId = libs.versions.app.pkg.get()
        testApplicationId = "${libs.versions.app.pkg.get()}.test"

        versionCode = libs.versions.version.code.get().toInt()
        versionName = libs.versions.version.name.get()
    }
}

dependencies {
    implementation(project(":composeApp"))

    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.koin.annotations)

    // `CrashReporter` and the stored consent, read in `KoillectionApp`.
    implementation(libs.grappim.kit.crash)
    implementation(projects.core.storage)

    // `SingletonImageLoader.Factory` in `KoillectionApp`.
    implementation(libs.coil.singleton)

    // `deleteOrphanPhotos` in `MainActivity`.
    implementation(projects.core.photos)

    implementation(libs.androidx.activity.compose)
    implementation(libs.jetbrains.compose.ui.tooling.preview)
    debugImplementation(libs.jetbrains.compose.ui.tooling)

    // Crashlytics ships in the gplay flavor only.
    gplayImplementation(platform(libs.firebase.bom))
    gplayImplementation(libs.firebase.crashlytics)
}
