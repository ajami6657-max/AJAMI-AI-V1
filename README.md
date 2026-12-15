# AJAMI OS

AJAMI OS is an Android-based launcher experience for Samsung Galaxy A53 5G (SM-A536E, Exynos 1280, Mali-G68). It combines an iOS-inspired visual language with Android app compatibility and an offline-first AI assistant.

## Current implementation
- Dedicated home-screen activity that can be selected as the Android default Home app.
- iOS-inspired dark glass visual design, clock/island-style top panel, app search and app grid.
- Opens installed Android applications through their launch intents.
- Control Center sheet with shortcuts to real Android network, Bluetooth, display, battery and system settings.
- Dock shortcut opens the existing AJAMI-AI offline assistant.
- Existing AJAMI-AI, local model and media studio source is retained.

## Important boundaries
- This is an Android launcher/application, not a replacement Android firmware or a port of Apple's iOS.
- The Dynamic Island-style area is an in-app visual panel, not a system-level overlay.
- Android restricts privileged system controls. The control panel opens the corresponding Android settings instead of pretending to toggle protected settings.
- The launcher must be selected as the default Home app in Android settings before it replaces the current home screen.
- A successful CI build confirms compilation only. Real-device verification is still required on the Galaxy A53. No claim is made that this branch has already been tested on the phone.
- AI inference remains local after the required model is installed. No cloud AI service is introduced by this launcher.

## Build
GitHub Actions builds an ARM64 Android APK using Java 17 and Gradle 8.9. The artifact is named `AJAMI-OS-debug-apk`.
