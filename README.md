# Dashcam (Kotlin / Jetpack Compose)

An honest dashcam app: records video in the background while a **visible
notification** stays on screen the whole time. Not a hidden or disguised camera.

## Build the APK (no PC needed)
This repo has a GitHub Actions workflow (`.github/workflows/build.yml`).
Every push builds a debug APK:

1. Go to the repo's **Actions** tab.
2. Wait for the **Build APK** run to finish (green check, ~5 min).
3. Open the run → **Artifacts** → download **app-debug-apk**.
4. Unzip it, then on your phone tap `app-debug.apk`
   (allow "install unknown apps" for your browser/file manager).

## What's inside
- `MainActivity.kt` — Compose UI (Start/Stop, live status), asks for CAMERA,
  RECORD_AUDIO, POST_NOTIFICATIONS on first launch.
- `RecordingService.kt` — foreground service (`camera|microphone` type) with an
  ongoing "Recording" notification + Stop action.
- Manifest, Gradle files, resources.

## Next step
Wire the CameraX `Recorder` into `startRecording()` to produce real video files
(saved to `Movies/Dashcam/` via MediaStore). Ask and it'll be added.

Requires Android 8.0+ (API 26+).