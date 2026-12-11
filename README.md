# LifeTrack Android

A native Android activity journal with a black/neon-purple flowing-light aesthetic.

## Features
- Daily activity log with duration and optional notes.
- Monthly calendar heatmap: red (<20 min), yellow (20–44 min), blue (45–74 min), green (75+ min). Blank means no activity was recorded.
- Daily and overall activity totals.
- Optional private measurement journal, with no targets, body scoring, or weight-loss prompts.
- Data is stored locally on the device using app preferences.

## Build an APK using GitHub (no Android Studio required)

1. Sign in to GitHub and create a **new empty repository** named `LifeTrack`.
2. On a computer, unzip this project. On Android, you can use the GitHub website in your browser and upload the unzipped files/folders using **Add file → Upload files**. Keep the folder structure intact, including `.github/workflows/build-apk.yml`.
3. Commit the files to the repository's `main` branch.
4. Open the repository's **Actions** tab. Select **Build LifeTrack APK**, then **Run workflow** if it has not started automatically.
5. Wait for the green check mark. Open the completed workflow run and scroll to **Artifacts**.
6. Download `LifeTrack-debug-apk`, extract the downloaded ZIP, and install `app-debug.apk` on your Android phone.
7. Android may ask you to allow your browser or file manager to install apps from that source. Only enable this for the app you trust, then turn it off again after installation.

## Technical details
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- Gradle 8.9
- Java 17
- Minimum Android version: Android 8.0 (API 26)

The first build is a debug APK, suitable for personal testing. It is not a Play Store release.
