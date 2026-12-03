# TPMS Monitor

**English** | [Українська](README.uk.md)

<p align="left">
  <a href="https://github.com/gresuk/tpms/actions/workflows/ci.yml"><img src="https://github.com/gresuk/tpms/actions/workflows/ci.yml/badge.svg?branch=main" alt="CI"></a>
  <a href="https://github.com/gresuk/tpms/releases"><img src="https://img.shields.io/github/v/release/gresuk/tpms?include_prereleases&label=latest%20release" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue.svg" alt="MIT License"></a>
  <img src="https://img.shields.io/badge/status-beta-orange" alt="Beta status">
</p>

**TPMS Monitor** is an Android application for continuous tyre-pressure and temperature monitoring using compatible USB TPMS receivers. It runs a foreground monitoring service, provides home-screen widgets, records sensor history, and supports selected car-head-unit integrations.

> **This repository is a fork.** It is based on [drrhaos/tpms](https://github.com/drrhaos/tpms) and is maintained independently at [gresuk/tpms](https://github.com/gresuk/tpms). This fork retains the upstream project's core functionality and adds DUDU Launcher integration, Ukrainian localization, and fork-specific improvements. It is not an official DUDU or head-unit manufacturer product.

![TPMS Monitor dashboard](screenshot/Screenshot_1.png)

> **Beta software:** builds and automated tests do not guarantee compatibility with every receiver, sensor, Android device, or car head unit. Please report reproducible issues with device details and diagnostic logs. Always verify tyre pressure with a proper gauge and follow the vehicle manufacturer's recommendations.

## Contents

- [Download](#download)
- [Choose the right APK](#choose-the-right-apk)
- [Installation](#installation)
- [Features](#features)
- [Fork-specific changes](#fork-specific-changes)
- [Compatibility](#compatibility)
- [Teyes and DUDU head units](#teyes-and-dudu-head-units)
- [Default settings and languages](#default-settings-and-languages)
- [Build from source](#build-from-source)
- [Signing release builds](#signing-release-builds)
- [Development and diagnostics](#development-and-diagnostics)
- [Credits and license](#credits-and-license)

## Download

Get the latest APKs from **[GitHub Releases](https://github.com/gresuk/tpms/releases)**. Each release may provide two distribution variants:

| APK | Intended use | Android application ID |
|---|---|---|
| **Standard** | Regular Android app for phones, tablets, and head units. Includes the app interface, settings, and widgets. | \`com.tpms.app\` |
| **DUDU Extension** | Replacement extension for DUDU Launcher. Exposes TPMS data through the launcher's integration interface. | \`com.wow.carlauncher.widget\` |

### Which APK should I install?

- Choose **Standard** for a phone, tablet, or Android head unit where you want to open TPMS Monitor as a regular app.
- Choose **DUDU Extension** only if your head unit uses **DUDU Launcher** and you want to use its built-in TPMS integration/widget.

### Important: DUDU Extension replaces the stock extension

The DUDU build uses the same application ID as the stock DUDU widget package, \`com.wow.carlauncher.widget\`. It is intended to **replace** that package, not to be installed alongside it.

If Android reports a signature conflict, uninstall the existing stock DUDU Extension first, then install the fork's DUDU APK. After installation, select the DUDU Extension as the TPMS data source in DUDU Launcher, if that option is available.

## Installation

1. Open [GitHub Releases](https://github.com/gresuk/tpms/releases).
2. Download the APK matching your use case: Standard or DUDU Extension.
3. Allow installation from the browser or file manager when Android asks.
4. Install and open the app (for Standard), or configure the DUDU integration (for DUDU Extension).
5. Connect a compatible USB TPMS receiver using USB Host/OTG and grant the requested USB permission.
6. Complete the in-app setup and check that all expected wheel sensors are detected.

For DUDU Extension, follow the replacement instructions above. Do not install it as an additional app next to the stock extension.

## Features

The fork preserves the main capabilities of the upstream TPMS Monitor project:

- **Live vehicle dashboard** — vehicle visualization with per-wheel pressure, temperature, and status indicators; alert banner with actionable advice; dark, light, and automatic appearance.
- **USB receiver support** — automatic detection of supported USB receivers and protocols.
- **Background monitoring** — foreground service, USB detach/reattach recovery, boot auto-start, and service liveness checks.
- **Pressure targets and limits** — set one recommended pressure or accept current readings as the baseline; the default low- and high-pressure limits follow that target at 80% and 135%, respectively.
- **Alerts** — low/high pressure, high temperature, low sensor battery, lost sensor signal, and monitoring interruptions.
- **Sensor management** — assign sensors to wheels, swap wheel positions after tyre rotation, and calibrate individual sensors against a reference gauge.
- **Home-screen widgets** — full vehicle widget and compact widget, depending on launcher support.
- **History** — local storage of sensor readings.
- **Diagnostics** — export logs and settings to help investigate issues.
- **Teyes support** — additional setup guidance, FrontApp widget integration, wake handling, and USB recovery for supported Teyes/FYT-based head units.
- **Multiple languages** — English, Ukrainian, and Russian.

## Fork-specific changes

This fork is developed independently from upstream. The goal is to retain the original TPMS Monitor functionality while maintaining additional compatibility and localization work.

### DUDU Launcher integration

- Separate **DUDU** build flavor with application ID \`com.wow.carlauncher.widget\`.
- Binder/AIDL-compatible service for the DUDU Launcher extension interface.
- Publishes wheel pressure and tyre status through DUDU data messages **202** and **203**.
- Handles the DUDU reconnect command **103**.
- Converts internal pressure values to bar for the DUDU interface.
- Shares the core USB receiver, protocol decoding, and sensor logic with the Standard build.

### Ukrainian localization

- Ukrainian translations for the application interface, settings, notifications, and user-facing messages.
- Ukrainian is available as an application language alongside English and Russian.
- On a fresh installation, the app follows the Android system language when it is Ukrainian, English, or Russian. If the system language is not supported, English is selected.
- A language choice already saved by the user is preserved during updates.

### Reliability and user experience

- Improvements to background-service checks and recovery from USB receiver interruptions.
- More explicit handling of temporary monitoring loss and recovery.
- Additional DUDU integration and head-unit compatibility work.
- Separate Standard and DUDU build variants with automated build and test checks.

See [CHANGELOG.md](CHANGELOG.md) and the [GitHub Releases](https://github.com/gresuk/tpms/releases) page for version-specific changes.

## Compatibility

| Requirement | Details |
|---|---|
| Android | Android 9 or later (API 28+) |
| USB | USB Host support; USB OTG where applicable |
| Receiver | Compatible USB TPMS receiver |
| Sensors | Compatible TPMS sensors paired with the receiver |
| Permissions | USB access, notifications, foreground service; overlay permission is optional for floating alert windows |
| DUDU build | A head unit running DUDU Launcher with its supported Binder integration interface |

### Supported receiver types and protocols

The application supports the following receiver classes and protocol families:

- USB HID devices.
- Serial adapters based on CH340, CP2102, and CH9102 (CDC or vendor-specific USB interfaces).
- Serial **0x55AA** protocol.
- **Deelife / MU7J** protocol family.

If multiple USB devices are connected, you can set the preferred receiver VID:PID in the application settings.

Receiver compatibility can vary by hardware revision and firmware. If your receiver is not detected, include its USB VID:PID and diagnostic logs when reporting the issue.

## Teyes and DUDU head units

### Teyes / FYT-based devices

On supported Teyes CC3 and similar FYT-based head units, the following system settings may improve reliability:

1. Enable application auto-start in the head unit's system settings.
2. Exclude TPMS Monitor from battery optimization, if the firmware provides that option.
3. Keep the app locked in recent apps if the firmware uses aggressive process management.
4. For launcher widgets, install and configure [FrontApp for Teyes](https://play.google.com/store/apps/details?id=ru.fytmods.frontapp), where supported by the launcher.

The application detects supported Teyes hardware and can show additional setup guidance. Exact menu names and behavior depend on the head-unit firmware.

### DUDU Launcher

Use the **DUDU Extension** APK, not Standard, when you need the DUDU Launcher integration described above. The extension replaces the stock package with the same application ID. Availability of the TPMS tile/widget and its settings depends on the installed DUDU Launcher version.

## Default settings and languages

On a **fresh installation**:

- Alert sounds are **disabled by default**. Visual alert banners and windows remain enabled.
- The app follows the Android system language if it is Ukrainian, English, or Russian. For any other system language, English is selected.
- Existing user choices for language and alert audio route are preserved when updating the app.

These defaults do not mean that alerts are disabled: only their sound is muted by default on a fresh installation. Configure alert behavior in the app's settings.

## Build from source

### Requirements

- JDK 17.
- Android SDK with Android 35 platform and Build Tools 34.0.0.
- Android Gradle Plugin dependencies resolved by Gradle.

Clone this fork:

~~~bash
git clone https://github.com/gresuk/tpms.git
cd tpms
~~~

Build the Standard variant:

~~~bash
./gradlew :app:assembleStandardDebug
~~~

Build the DUDU Extension variant:

~~~bash
./gradlew :app:assembleDuduDebug
~~~

Run unit tests for both variants:

~~~bash
./gradlew :app:testStandardDebugUnitTest :app:testDuduDebugUnitTest
~~~

Build optimized release APKs:

~~~bash
./gradlew :app:assembleStandardRelease :app:assembleDuduRelease
~~~

Release builds enable code shrinking and resource shrinking. APK signing is configured separately; see [Signing release builds](#signing-release-builds).

## Signing release builds

For local signing, create \`keystore.properties\` using [keystore.properties.example](keystore.properties.example) as a template. Do not commit your keystore or passwords.

The GitHub Actions release workflow can use these repository secrets:

| Secret | Description |
|---|---|
| \`KEYSTORE_BASE64\` | Base64-encoded keystore file |
| \`KEYSTORE_PASSWORD\` | Keystore password |
| \`KEY_ALIAS\` | Key alias |
| \`KEY_PASSWORD\` | Key password |

If signing secrets are not configured, the current workflow uses the CI runner's debug signing key for the release APKs. Such builds are suitable for testing, but the signing key may not be stable between workflow runs. Android may therefore require uninstalling a previous test build before installing a new one. For consistent in-place updates, configure a persistent release keystore.

## Development and diagnostics

### Useful source locations

- \`service/TpmsMonitorService.kt\` — foreground monitoring service.
- \`data/usb/DongleSession.kt\` and \`data/usb/FrameDecoder.kt\` — USB receiver session and frame decoding.
- \`data/repository/TpmsRepository.kt\` — sensor data repository.
- \`ui/main/CarTopDown.kt\` and \`ui/main/CarStage.kt\` — main dashboard visualization.
- \`ui/widget/WidgetCarRenderer.kt\` — vehicle widget renderer.
- \`ui/onboarding/OnboardingScreen.kt\` — onboarding flow.

### USB diagnostics

~~~bash
adb shell dumpsys usb
adb logcat -s TPMS_HID TPMS_RAW TPMS_WIDGET BootReceiver
~~~

When reporting a problem, include the app version, Android/head-unit model, firmware version, receiver VID:PID, steps to reproduce, and relevant diagnostic logs. Remove personal information from logs before sharing.

### Teyes CC3 emulator profile

An AVD profile and helper scripts for a Teyes CC3-like device are available in [tools/README.md](tools/README.md). This is a development aid, not a guarantee that the emulator reproduces the behavior of physical head-unit firmware.

### Car artwork

The vehicle renders in \`app/src/main/res/drawable-nodpi/car_3d_*.webp\` are generated with the scripts in [tools/car_render](tools/car_render/README.md). See that document for the rendering workflow and asset details.

## Credits and license

- **Upstream project:** [drrhaos/tpms](https://github.com/drrhaos/tpms). The original project and its authors retain their respective copyright.
- **This fork:** [gresuk/tpms](https://github.com/gresuk/tpms). Fork-specific changes are maintained here.
- **Source code license:** MIT — see [LICENSE](LICENSE).
- **Car model:** “Generic Sedan Car” by MMC Works, licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).
- **Studio HDRI:** “Studio Small 09” by Poly Haven, licensed under CC0.

This project is an independent community fork. It is not affiliated with, endorsed by, or an official product of DUDU Launcher, Teyes, or any vehicle manufacturer.

For original project history and upstream changes, see [upstream releases](https://github.com/drrhaos/tpms/releases). For changes in this fork, see [CHANGELOG.md](CHANGELOG.md).
