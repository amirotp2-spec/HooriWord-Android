# Building the Native Android APK (`app-debug.apk`)

This repository contains a **native Android Kotlin + Jetpack Compose** project (`app/` module, `settings.gradle.kts`, `build.gradle.kts`, `gradlew`, `gradle/wrapper/gradle-wrapper.properties`, and `.github/workflows/android-build.yml`) with **no WebView**.

> The existing Vite web preview (`index.html`, `src/`) is kept intact for browser previewing.

## Build with GitHub Actions

1. Push this repository to GitHub (on `main` or `master`, or trigger **Actions → Build Android Debug APK → Run workflow** manually via `workflow_dispatch`).
2. Wait for the **Build Android Debug APK** workflow (`.github/workflows/android-build.yml`) to complete.
   - Uses **JDK 17** (`temurin`), **Gradle 8.9**, and **Android SDK 35**.
   - Automatically generates `gradle/wrapper/gradle-wrapper.jar` if it is not yet committed in the repo.
   - Runs `./gradlew :app:assembleDebug --stacktrace --no-daemon`.
3. Open the completed workflow run and download the artifact named **`hoorivazheh-debug-apk`**.
4. Extract `app-debug.apk` and install it on your Android device (Android 7.0 / API 24+).

## Build Locally (Android Studio / CLI)

1. Open the repository root in **Android Studio** (JDK 17, Android SDK 35).
2. If `gradle/wrapper/gradle-wrapper.jar` is not present locally, run once with Gradle installed:
   ```bash
   gradle wrapper --gradle-version 8.9
   ```
3. Build the debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```
   Output: `app/build/outputs/apk/debug/app-debug.apk`

## Features Included (100% Offline)

- **Fresh-launch greeting**: Always shows `سلام حوری خوش اومدی` on every fresh app start.
- **50 chapters × 100 levels = 5,000 playable levels** generated deterministically from `WordBank.kt` and `CrosswordGenerator.kt`.
- **Native Jetpack Compose UI**: RTL layout, nocturnal navy/teal/gold palette, drag-or-tap letter wheel with golden connector line, shuffle, clear, submit, and animated feedback.
- **Offline persistence**: `SharedPreferences` + JSON saves coins (starts at 120), current unlocked level, completed levels, active level hints/found words, bonus words (+2 coins), and settings (sound, vibration, reduced motion).
- **Hints**: Reveal one letter (`20` coins) or one full word (`60` coins) via Material 3 `ModalBottomSheet`.
- **Audio & haptics**: Offline `AudioTrack` sine chimes and native `Vibrator` feedback (zero network calls).
