# QuickCall

QuickCall puts a small call widget on your Android lock screen so you can reach your most important contacts without unlocking the phone first. You save up to three contacts, lock your screen, and the widget is right there waiting. I thought about making this app after seeing my grandfather struggle with his phone; now, if he needs help, he can get it really quickly.

## What it does

When the screen locks, a floating card appears at the bottom with one button per contact. Tapping a button places the call immediately. There is a close button if you want to dismiss the card without calling anyone, and it disappears on its own once you unlock the phone.

The settings screen is where you manage your contacts. You can type a name and number by hand or pull them directly from your address book. Once you hit Save & Activate, the widget goes live. The interface is available in English and Italian and you can switch between them with the flag button at the top of the screen.

## Building and installing

This is a standard Android Gradle project targeting API 34, with a minimum of API 26 (Android 8.0). Open it in Android Studio and run it from there, or build and install from the command line with a connected device:

    ./gradlew installDebug

To build a release APK without installing:

    ./gradlew assembleRelease

The output lands in `app/build/outputs/apk/`.

## Permissions

The app requests a few permissions and each one has a specific reason.

`CALL_PHONE` is needed to place calls directly. Without it the app falls back to opening the dialer instead, which requires one more tap.

`READ_CONTACTS` is only used to let you import a contact from your address book when setting up the widget. Nothing is read in the background.

`SYSTEM_ALERT_WINDOW` (draw over other apps) is what makes the lock screen widget possible. Android requires this permission for any overlay that appears on top of the lock screen.

`POST_NOTIFICATIONS` is required on Android 13 and above to show the persistent notification that keeps the background service alive.

`FOREGROUND_SERVICE` covers the background service that listens for screen-off events and launches the widget when the screen locks.

## How it works

A foreground service registers a broadcast receiver for `ACTION_SCREEN_OFF`. When the screen turns off and the device is locked, the service starts `LockScreenActivity`, which draws the floating call card using the Android View system. The contacts are stored locally with DataStore and never leave the device.

The settings screen is built with Jetpack Compose and Material3. The lock screen overlay is intentionally plain View-based code because it needs precise control over window gravity and transparency that Compose does not expose cleanly at that layer.

## Tech stack

Kotlin, Jetpack Compose, Material3, DataStore Preferences, kotlinx.serialization.
