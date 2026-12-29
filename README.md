# Air Enissay (`com.airenissay.gesture`)

Native Android touchless hand & gesture control application built with **Kotlin**, **Jetpack Compose + Material 3**, **Clean Architecture**, **CameraX**, **MediaPipe Hand Landmarker**, **AccessibilityService**, **WindowManager Overlay**, **Foreground Service**, **Room**, and **DataStore**.

## Features
- **Real-Time Hand Tracking**: Front camera via CameraX (`ImageAnalysis` only, no preview overlay) + MediaPipe `HandLandmarker` (`hand_landmarker.task` bundled in `app/src/main/assets/`).
- **Virtual Cursor Overlay**: Floating customizable cursor (shape, size, color, opacity, sensitivity, speed, smoothing, click ripple) visible only when a hand is detected.
- **Gesture Recognition Engine**: Thumb+index pinch (left click), thumb+middle pinch (right click fallback), double pinch (double click), pinch & hold (drag & drop / long press), open palm, closed fist (pause/resume), directional hand swipes (scroll), thumb up, custom finger combinations, and gesture sequences with conflict detection.
- **4 Profiles**: General, Media, Browsing, and Custom (plus user-created profiles).
- **14 Complete Screens**: Splash, Onboarding, Dashboard, Gesture Manager, Gesture Editor, Cursor Settings, Calibration, Camera Settings, Gesture Profiles, Application Shortcuts, Language Settings (Arabic RTL / English LTR), Permissions Center, Help, and About.
- **100% Local & Private**: No accounts, no cloud uploads, no video recording.

## Build & Generate APK

```bash
cd AirEnissay
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The debug APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`

For a release APK:
```bash
./gradlew assembleRelease
```

## Physical Device Testing Checklist
1. Install `app-debug.apk` on a physical Android device (`adb install app/build/outputs/apk/debug/app-debug.apk`).
2. Open **Permissions Center** and grant Camera, Display over other apps, Notifications, and manually enable **Air Enissay Gesture Control** in Android Accessibility Settings.
3. Start control from the Dashboard, switch to another app (e.g. Launcher or Browser), and verify cursor movement, pinches, scrolling, drag-and-drop, Arabic RTL / English LTR switching, and clean service shutdown.
