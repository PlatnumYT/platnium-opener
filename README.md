# Platnium Opener

An Android 2D launcher prototype for organizing Windows `.exe` files on Android-based VR headsets.

- App name: **Platnium Opener**
- Package: `com.platniumandchilly.exeopener`
- Target: Android / VR headset sideloading
- Interface: Landscape 2D dashboard
- Build output: `app/build/outputs/apk/debug/app-debug.apk`

## Current prototype features

- Import `.exe` files through Android's system file picker.
- Persist selected document URI permissions where supported.
- Store an EXE library locally.
- Remove imported entries.
- 2D library, controls, and settings screens.
- Touch joystick prototypes and action buttons.
- Basic physical gamepad input detection.
- GitHub Actions workflow to build and upload a debug APK artifact.

## Important: EXE execution is not built in

Android does not run Windows PE `.exe` programs natively. This project is a launcher and input-interface foundation, not a bundled Windows emulator.

The Launch action sends an explicit integration contract as an Android intent:

- Action: `com.platniumandchilly.exeopener.action.RUN_EXE`
- Data URI: selected EXE document URI
- Extras: `exe_uri`, `display_name`
- Flag: `FLAG_GRANT_READ_URI_PERMISSION`

A compatible Windows runtime/bridge must register for that action and implement actual EXE execution. No claim is made that Wine, Winlator, or another runtime currently supports this custom contract out of the box. Runtime-specific integration must be developed and tested separately.

## Important: game controls

The touch sticks and buttons are currently a visual/input prototype inside Platnium Opener. Android apps cannot freely inject touch or controller input into another app. To control a running Windows game, the runtime needs an input bridge/API that accepts the mapped axes and buttons. That bridge is not yet implemented.

Physical gamepad events are detected while Platnium Opener is in the foreground. Passing them through to a Windows runtime requires the same integration work.

## Build locally

Requirements:
- JDK 17
- Android SDK Platform 35
- Android Gradle Plugin 8.7.3
- Gradle 8.9 or compatible

Run:

```bash
gradle assembleDebug
```

APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Build with GitHub Actions

Push this repository to GitHub. The workflow at `.github/workflows/android.yml` runs `gradle assembleDebug` and uploads `app-debug.apk` as a workflow artifact.

## Package identity

`com.platniumandchilly.exeopener`
