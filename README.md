# Compact Analyzer Application

This repository contains an Android project split into two modules:

- `app`: the Android application module (Jetpack Compose UI and app entry point)
- `compactAnalyzer`: a reusable Android library module that scans installed apps for potentially vulnerable exported components and computes a risk score.

## Prerequisites

- **Android Studio** (recent stable version)
- **JDK 11** (the project compiles with Java 11 source/target compatibility)
- Android SDK with API level required by the project (`compileSdk`/`targetSdk` configured in Gradle)

---

## a) How to install dependencies

This project uses **Gradle** and the **Gradle Wrapper**. Dependencies are declared in module build files and in the version catalog (`gradle/libs.versions.toml`).

### Option 1: Android Studio (recommended)
1. Open the repository in Android Studio.
2. Let Gradle sync complete.
3. Android Studio will automatically download required plugins and dependencies.

### Option 2: Command line
From the repository root, run:

```bash
./gradlew tasks
```

This triggers Gradle initialization and downloads required dependencies into the local Gradle cache.

---

## b) How to run the project

### Run from Android Studio
1. Open the project.
2. Select the `app` run configuration.
3. Choose an emulator or connected Android device.
4. Click **Run**.

### Run from command line
Build the debug APK:

```bash
./gradlew :app:assembleDebug
```

Install/run on a connected device (after building):

```bash
./gradlew :app:installDebug
```

You can then launch the app from the device launcher.

---

## c) Overview of the project structure

```text
.
├── app/
│   ├── build.gradle.kts                # Application module config
│   └── src/main/
│       ├── AndroidManifest.xml         # App manifest and launcher activity
│       └── ...                         # UI/resources (Compose app)
├── compactAnalyzer/
│   ├── build.gradle.kts                # Library module config
│   └── src/main/
│       ├── AndroidManifest.xml         # Library manifest (package visibility queries)
│       └── java/
│           ├── componentAnalyzer.kt    # Scanner contract interface
│           ├── componentAnalyzerImpl.kt# Scanning implementation + risk score logic
│           ├── VulnerableAppInfo.kt    # Data model for scan results
│           └── RiskGaugeView.kt        # Custom risk gauge view
├── gradle/
│   └── libs.versions.toml              # Dependency version catalog
├── settings.gradle.kts                 # Modules + repositories
└── build.gradle.kts                    # Root build plugin declarations
```

---

## d) Background threading and Android 11 package visibility

### Background threading
The vulnerability scan is exposed as a Kotlin `Flow` in `componentAnalyzerImpl`.

- The scan work runs off the main thread using `flowOn(Dispatchers.IO)`.
- Results are emitted incrementally while scanning apps, which allows the UI to receive progressive updates.
- Exceptions per package are handled during iteration so one failing package does not stop the full scan.

This design keeps expensive package manager calls away from the UI thread and improves responsiveness.

### Android 11 package visibility
Android 11+ restricts visibility of installed packages unless explicitly declared.

In `compactAnalyzer/src/main/AndroidManifest.xml`, the library declares a `<queries>` block with `android.intent.action.MAIN` intent visibility, which allows discovery of packages that expose launcher/main-entry activities.

Notably, broad `QUERY_ALL_PACKAGES` is present only as a commented line and is not enabled. This keeps package visibility narrower and aligned with scoped visibility practices.
