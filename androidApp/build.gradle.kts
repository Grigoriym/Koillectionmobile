plugins {
    alias(libs.plugins.koillectionmobile.android.application)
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

    // `SingletonImageLoader.Factory` in `KoillectionApp`.
    implementation(libs.coil.singleton)

    // `deleteOrphanPhotos` in `MainActivity`.
    implementation(projects.core.photos)

    implementation(libs.androidx.activity.compose)
    implementation(libs.jetbrains.compose.ui.tooling.preview)
    debugImplementation(libs.jetbrains.compose.ui.tooling)
}
