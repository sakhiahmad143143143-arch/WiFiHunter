# WiFi Hunter

WiFi Hunter is a lightweight Android app for scanning nearby Wi-Fi networks and
reviewing their basic security configuration.

## Features

- Scan nearby Wi-Fi networks.
- Show SSID, signal strength, encryption type, frequency, and channel.
- Open a detail screen for each network.
- Highlight common configuration weaknesses such as open networks, WEP, TKIP,
  enabled WPS, default-looking SSIDs, and weak signals.
- Save a plain-text security report to the device Downloads folder.
- Simple settings screen for scan and report preferences.

The app uses only standard Android Wi-Fi APIs and does not require root access.
It does not extract passwords or perform attacks against networks.

## Build

Requirements:

- JDK 17 or newer
- Android SDK with API 35
- Gradle

Build the debug APK:

```sh
gradle :app:assembleDebug
```

The APK is created at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Permissions

WiFi Hunter requests location permission because Android requires it for Wi-Fi
scan results. It also requests Wi-Fi state permissions for scanning.

## Notes

Generated reports are saved under:

```text
Download/WiFiHunterReports
```
