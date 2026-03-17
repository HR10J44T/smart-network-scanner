# Smart Network Scanner

```text
   _____                      __     _   __     __                      __
  / ___/____ ___  ____ ______/ /_   / | / /__  / /__      ______  _____/ /__
  \__ \/ __ `__ \/ __ `/ ___/ __/  /  |/ / _ \/ __/ | /| / / __ \/ ___/ //_/
 ___/ / / / / / / /_/ / /  / /_   / /|  /  __/ /_ | |/ |/ / /_/ / /  / ,<
/____/_/ /_/ /_/\__,_/_/   \__/  /_/ |_|\___/\__/ |__/|__/\____/_/  /_/|_|
```

Android Wi‑Fi recon app with a hacker-style UI. It scans the local subnet, lists active hosts, checks a safe default port set, classifies devices, and highlights suspicious devices using heuristic AI-style analysis.

## What it does
- Discovers active devices on the current Wi‑Fi subnet
- Shows IP, MAC if available from ARP, vendor guess, and device type
- Checks a default TCP probe set for open services
- Flags suspicious devices such as unknown IoT/camera-like hosts
- Presents results in a terminal-inspired Jetpack Compose dashboard

## Important limitations
- The app scans the **local subnet only**.
- On modern Android, discovering other devices' MAC addresses is restricted. This project reads the local ARP table when available, so MAC/vendor enrichment can vary by device and Android version.
- This is a **defensive visibility tool**, not an exploitation tool.

## Stack
- Kotlin
- Jetpack Compose
- Coroutines
- MVVM-style architecture

## Project structure
```text
SmartNetworkScanner/
├── app/
│   ├── src/main/java/com/arya/smartnetworkscanner/
│   │   ├── data/
│   │   ├── domain/
│   │   ├── ui/
│   │   ├── util/
│   │   └── viewmodel/
│   └── src/main/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Build in Android Studio
1. Open the folder in Android Studio.
2. Let Gradle sync.
3. Connect an Android device to Wi‑Fi.
4. Run the app.
5. Grant the requested Wi‑Fi permission.

## Release APK
Generate a signed APK from Android Studio:
- **Build > Generate Signed Bundle / APK > APK**

## Suggested next upgrades
- Room-based scan history
- Export to JSON/PDF
- Fingerprinting beyond the default port set
- Better OUI database coverage
- Real-time monitoring with WorkManager

## Safety note
Use only on networks you own or are explicitly authorized to assess.
