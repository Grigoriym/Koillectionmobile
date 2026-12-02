# Privacy Policy for KoillectionMobile (F-Droid version)

**Last updated:** December 2, 2026

## Introduction

KoillectionMobile is an unofficial Android client for
[Koillection](https://github.com/benjaminjonard/koillection), a self-hosted collection manager. It
is not affiliated with the Koillection project. This policy covers the F-Droid (IzzyOnDroid) version of the app. The
Google Play version is covered by a [separate policy](PRIVACY_POLICY_GPLAY.md).

## Data collection

**We collect no data.** This version has no analytics, no crash reporting, no ads and no
tracking. It sends nothing to us or to any third party.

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

## What the app stores on your device

- The server address and your username.
- Your password and session token, encrypted with a key in the Android Keystore. The app keeps the
  password to log in again by itself when the session token expires.
- Your custom headers, also encrypted.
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

The app does not knowingly collect any information from children. It collects no data at all.

## Changes to this policy

We may update this policy. Changes appear in this file in the app's repository and in the store
listings.

## Open source

KoillectionMobile is open source. You can read the code at
https://github.com/Grigoriym/Koillectionmobile to check these statements.

## Contact

Open an issue at https://github.com/Grigoriym/Koillectionmobile, or write to
grappimapps@gmail.com.
