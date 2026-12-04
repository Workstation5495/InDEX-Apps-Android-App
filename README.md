# InDEX Apps

Lightweight Android app store client (`com.indexapps.client`) for Android 2.3+ (`minSdkVersion 9`, `targetSdkVersion 19`), built around the FDFE Protobuf protocol (`Vending 3.4.7`) without Google Play Services dependencies.

## Features

- **Store Catalog**: Browse `All`, `Apps`, and `Games` tabs, switch categories and filter `All Apps` / `My Apps` (installed) in the Sort & Categories view, search, and handle `market://details` and `play.google.com/store/apps/details` deep links.
- **Top Action Bar Everywhere**: Consistent top action bar (`Search`, `Sort`, `Account`, `InDEX Dev`, `Settings`) on both Android 4.x (`HoloBar`) and Android 2.3 (`LegacyBar`), with no 3-dot overflow or legacy hardware menu popups.
- **App Pages**: View descriptions, screenshots, permissions, version history, user reviews and star ratings, submit reviews, flag content, and track updates for installed packages.
- **Downloads**: Background APK download service with notification progress, Wi-Fi-only option, SHA-256 integrity verification, local APK cache management, and automatic installer launch.
- **Accounts & InDEX Dev**: Sign in or register (with captcha support), view your account profile and open the OldMarket web console (`http://oldmarket.xyz`), and view your developer apps in **InDEX Dev** (read-only).
- **Appearance & Customization**: Muted **InDEX Dark** and **InDEX Light** themes, adaptive layouts from `240x320` (`ldpi`) to `1080p` and two-pane tablet/landscape mode, Russian and English localization, customizable store title and banner, and a toggleable New Year launcher/header/notification icon.
- **Network & Sync**: Configurable FDFE server URL (defaults to `http://api.oldmarket.xyz/fdfe`), request timeout, auto-retry count (`1`–`5`), client User-Agent preset, and periodic background check-in notifications.

## Project Structure

- `client/` — Android application source (`src/`), resources (`res/`), assets (`assets/`), and `AndroidManifest.xml`.
- `server/` — Standalone Python FDFE + JSON server (`server.py`, `catalog.json`, `apks/`, `icons/`).
- `assets/` — Source icon and banner graphics (`icon.png`, `icon_newyear.png`, `baner.png`).
- `build.ps1` — PowerShell build script using `aapt`, `javac` (Java 7), `dx`, `zipalign`, and `apksigner`.

## Building the Android Client

### Requirements

- Java JDK (targeting Java 7 bytecode)
- Android SDK (`platforms/android-19` and `build-tools/28.0.3`, configured in `build.ps1`)
- A signing keystore at `debug.keystore` in the repository root (or an updated keystore path in `build.ps1`)

### Build APK

```powershell
powershell -ExecutionPolicy Bypass -File .\build.ps1
```

The signed APK is written to `client/build/InDEX-Apps-26.0.1.apk`.

### Build, Install, and Launch

```powershell
powershell -ExecutionPolicy Bypass -File .\build.ps1 -Install -Run
```

## Self-Hosting the Server (Mini-Guide)

You can run the included Python FDFE/JSON server (`server/server.py`) on a local network or VPS using Python 3 standard library modules (no extra `pip` packages required).

### 1. Prepare Catalog & Files

- Place your `.apk` files in `server/apks/` and app icons in `server/icons/`.
- Optional banner images can be placed in `server/banners/` or as `server/baner.png`.
- Edit `server/catalog.json` to list your apps (`packageName`, `name`, `developer`, `versionName`, `versionCode`, `category`, `iconUrl`, `apkUrl`, `minSdk`, etc.).

### 2. Start the Server

```bash
python server/server.py
```

On startup, the server binds to `0.0.0.0:8000` and prints the FDFE endpoint URL(s), for example:

```text
=== InDEX Apps FDFE Test Server ===
  -> http://192.168.1.10:8000/fdfe
```

Make sure TCP port `8000` is allowed through your firewall if connecting from another device on the same network.

### 3. Connect the Android App

1. Open **Settings → Server & Connection → Catalog Server** in the app (or enter the URL during the initial setup wizard).
2. Set the URL to `http://<SERVER_IP>:8000/fdfe`.
3. Tap **Test Connection** to verify `/fdfe/toc` responds, then return to the catalog.

User accounts (`accounts.json`), reviews (`reviews.json`), and content flags (`flags.json`) are stored automatically inside `server/`.
