# InDEX Apps

Lightweight Android store client (`com.indexapps.client`) built for Android 2.3+ (`minSdkVersion 9`, `targetSdkVersion 19`) using the native FDFE Protobuf protocol (Vending 3.4.7).

## Features

- Native FDFE client (`/toc`, `browse?`, `list?`, `details?`, `search?`, `delivery?`, `rev`, `flagContent`) without Google Play Services dependencies.
- Configurable FDFE server URL, device profile / User-Agent, and optional account authentication.
- Theme presets: Original Dark / Light, Holo Dark / Light, and Classic Dark / Light.
- Adaptive layout for screens from `240x320` (`ldpi`) up to `1080p` and tablets, including a two-pane master-detail view in landscape / tablet mode.
- Background APK downloading with Wi-Fi-only option, local APK cache, and installed-app update tracking.

## Project Structure

- `client/` — Android application source (`src/`), resources (`res/`), assets (`assets/`), and `AndroidManifest.xml`.
- `assets/` — Project source icons and banner graphics.
- `build.ps1` — PowerShell build script using `aapt`, `javac`, `dx`, `zipalign`, and `apksigner`.

## Building

Requirements:
- Java JDK (targeting Java 7 bytecode)
- Android SDK (`platforms/android-19` and `build-tools/28.0.3`, configured in `build.ps1`)
- A signing keystore at `debug.keystore` in the repository root (or update the path in `build.ps1`)

Build the APK:

```powershell
powershell -ExecutionPolicy Bypass -File .\build.ps1
```

Build, install, and launch on a connected device via `adb`:

```powershell
powershell -ExecutionPolicy Bypass -File .\build.ps1 -Install -Run
```

The output APK is written to `client/build/InDEX-Apps-26.0.0.apk`.
