# Privacy Policy for KoillectionMobile (Google Play version)

**Last updated:** December 2, 2026

## Introduction

KoillectionMobile is an unofficial Android client for
[Koillection](https://github.com/benjaminjonard/koillection), a self-hosted collection manager. It
is not affiliated with the Koillection project. This policy covers the Google Play version of the app. The
F-Droid version, which has no crash reporting, is covered by a [separate policy](PRIVACY_POLICY.md).

## Data collection

**We collect no data by default.** The app has no analytics, no ads and no tracking.

The app can send crash reports through Firebase Crashlytics, but only after you turn on "Crash
reporting" in Settings. It is off until you do. See [Crash reports](#crash-reports).

## What the app sends, and where

The app connects only to the Koillection server whose address you enter at login. It sends your
username and password there to log in. It then reads and changes your collections on that server.
Whoever runs that server decides how it handles your data. If the server is not yours, read its
operator's privacy practices.

If you enter custom HTTP headers in Settings (for example for a reverse proxy), the app sends them
only to that same server.

The app also lets you use a plain `http://` server address and shows a warning when you do. Over
`http://`, your password and session token travel unencrypted. Use `https://` when your server
supports it.

## Crash reports

If you turn on "Crash reporting" in Settings, the app uses
[Firebase Crashlytics](https://firebase.google.com/products/crashlytics) (Google) to send a report
when it crashes. A report holds the crash's stack trace and device facts: model, Android version,
app version, free memory and disk space, and a random installation ID. The app adds no username,
password or collection content to it. An error message in the stack trace can name your server's
address. Google processes it under the
[Firebase privacy terms](https://firebase.google.com/support/privacy).

Turn the switch off at any time; the app then sends no more reports.

## What the app stores on your device

- The server address and your username.
- Your password and session token, encrypted with a key in the Android Keystore. The app keeps the
  password to log in again by itself when the session token expires.
- Your custom headers, also encrypted.
- Your crash-reporting choice. Log out keeps it.
- Images it has loaded from your server (a cache), and photos you took or picked for an item that
  you have not saved yet.

Log out deletes the username, password, session token and image cache. Uninstalling the app, or
"Clear data" in Android's settings for the app, deletes everything.

## Permissions

- **Internet** and **network state**: to reach your server, and to show cached images when you
  are offline.
- **Local network** (Android 17 and later): to reach a server on your home network. The app asks
  for it only when your server address is a local one.
- **Camera**: the app does not ask for this permission. "Take photo" opens your phone's own camera
  app.

## Backup

Android's automatic backup may copy app data to your Google account. The encrypted password,
token and headers cannot be decrypted on another device, so after a restore you log in again.
The server address and username are in the backup as plain text.

## Children

The app does not knowingly collect any information from children. Crash reports, if you turn
them on, hold no personal content.

## Changes to this policy

We may update this policy. Changes appear in this file in the app's repository and in the store
listings.

## Open source

KoillectionMobile is open source. You can read the code at
https://github.com/Grigoriym/Koillectionmobile to check these statements.

## Contact

Open an issue at https://github.com/Grigoriym/Koillectionmobile, or write to
grappimapps@gmail.com.
