# VirtualCam (standalone, non-root rewrite)

A self-contained Android app built with CameraX + Media3 ExoPlayer, Kotlin,
and Material Design 3. No root, no Xposed/LSPosed, no hooking framework of
any kind.

## What it does

- **Media tab** — pick a photo or video from storage and play it on a loop
  inside this app, with mirror/play/pause/restart controls.
- **Camera tab** — live preview of this device's own front or rear camera,
  switchable, via CameraX.
- **Apps tab** — a plain launcher/directory of installed apps. Tapping an
  entry opens it; this screen has no effect on any other app's permissions,
  camera access, or process state.
- **Settings tab** — theme and basic performance info.
- Optional **on-screen overlay**: a small draggable window on this device's
  own screen that replays your chosen media, for personal reference. A
  screen overlay is not visible to the camera sensor and is not captured by
  any other app's camera pipeline.

## What it intentionally does not do

Android's platform does not let an ordinary, non-rooted app substitute its
own output for another app's camera session (Camera2/CameraX calls a given
app makes are sandboxed to that app's process). This project does not try
to work around that — there is no Xposed/LSPosed module, no root shell
commands against other packages, and no attempt to intercept or replace
another app's camera feed. If you need to understand why that
restriction exists, it's intentional: it's also what stops any app
installed on your phone from spoofing a video feed into your banking app's
liveness check or into someone else's video call without their knowledge.

## Build on GitHub (no Android Studio needed)

1. Push the contents of this folder to a new GitHub repository, with
   `.github/workflows/android-build.yml` at the repo root.
2. Push to `main` or `master` (or trigger manually from the Actions tab —
   `workflow_dispatch` is enabled).
3. Open the **Actions** tab, open the **Build Android APK** run, and
   download the **VirtualCam-debug-apk** artifact (`app-debug.apk`).

The workflow uses `gradle/actions/setup-gradle` and
`android-actions/setup-android`, so you do not need to commit a Gradle
wrapper jar — GitHub's runner provisions Gradle and the Android SDK itself.

## Build locally

Open in Android Studio (JDK 17, Android SDK 34, AGP 8.2.2, Kotlin 1.9.22)
and build the `:app` debug variant, or from the command line with a system
Gradle install:

```
gradle assembleDebug
```

## Project layout

```
VirtualCam/
  app/src/main/java/com/virtualcam/app/
    MainActivity.kt          tabs + ViewPager2 host
    MediaFragment.kt         photo/video picker + ExoPlayer preview
    CameraFragment.kt        CameraX front/rear preview
    AppsFragment.kt          installed-app launcher list
    SettingsFragment.kt      theme toggle, performance info
    VirtualCamController.kt  this app's own SharedPreferences state
    OverlayPreviewService.kt optional floating reference overlay
    AppAdapter.kt            RecyclerView adapter for the Apps tab
    MainPagerAdapter.kt      ViewPager2 fragment adapter
  app/src/main/res/          layouts, themes, strings
  .github/workflows/         CI build
```
