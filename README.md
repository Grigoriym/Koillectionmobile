# KoillectionMobile

An **unofficial** Android client for [Koillection](https://github.com/benjaminjonard/koillection),
the self-hosted collection manager. Not affiliated with the Koillection project.

You need your own Koillection server. Catalogue a book from your phone: take a photo, fill in the
fields, save. No computer in between.

Tested against Koillection 1.8.4 and 1.8.5.

## Install

The first release is not out yet. It will be on GitHub Releases, then on
[IzzyOnDroid](https://apt.izzysoft.de/fdroid/) (`fdroid` flavor) and Google Play (`gplay` flavor).

## Features

- Collections: browse, create, edit, delete; child collections and images.
- Items: add, edit, delete; main image, fields, image fields, tags. Photos from the camera or the
  gallery.
- Templates, search, tags, wishlists, loans, albums, inventories and the activity log.
- Login with your Koillection username and password. Custom HTTP headers for a reverse proxy.

## Privacy

The app talks only to your own server and collects no data. The Google Play version can send
crash reports (Firebase Crashlytics), only after you turn them on in Settings. See the privacy
policies: [F-Droid version](PRIVACY_POLICY.md), [Google Play version](PRIVACY_POLICY_GPLAY.md).

## Build

Requires JDK 21 and the Android SDK.

```bash
./gradlew :androidApp:assembleGplayDebug   # day-to-day debug build
./gradlew allTests                         # all module tests
./gradlew detekt ktlintCheck               # lint
```

A gplay build with Crashlytics needs `-PgplayBuild` and `androidApp/src/gplay/google-services.json`
(gitignored). Without them it builds and runs with no crash reporting. Never pass `-PgplayBuild` to
an fdroid build.

`fdroidDebug` and the release builds are signed with the project's own keys. They need the
keystore files at the repo root and the `KOILLECTION_*` environment variables
(`build-logic/convention/src/main/kotlin/AndroidApplicationConventionPlugin.kt`).

Kotlin Multiplatform · Compose Multiplatform · Koin · Ktor · kotlinx.serialization · DataStore ·
Coil.

## License

[Apache License 2.0](LICENSE).
