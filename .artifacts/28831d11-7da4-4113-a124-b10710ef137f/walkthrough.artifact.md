# Rebranding Walkthrough: FrameX to GFX FrameMax Pro & GFX Gamer Lab

Complete code-level vector and drawable asset rebranding across the entire project.

## Summary of Changes

### 1. Code-Generated & XML Vector Assets
- **[framex_logo.xml](file:///C:/Users/123/Desktop/FrameX-Android-main/app/src/main/res/drawable/framex_logo.xml)**: Redesigned into an octagonal gaming shield vector with neon cyan borders and the bold "GFX" lettermark.
- **[ic_quick_tile_overlay.xml](file:///C:/Users/123/Desktop/FrameX-Android-main/app/src/main/res/drawable/ic_quick_tile_overlay.xml)**: Refactored Quick Settings tile vector to display the GFX monogram and gaming octagonal frame.
- **[SplashAnimatedLogo.kt](file:///C:/Users/123/Desktop/FrameX-Android-main/app/src/main/java/com/gfxgamerlab/ui/screens/splash/components/SplashAnimatedLogo.kt)**: Updated path geometry to draw the GFX emblem and updated typography reveal to `"GFX FrameMax Pro"`.

### 2. App Launcher Icons (res/mipmap)
- **[ic_launcher.xml](file:///C:/Users/123/Desktop/FrameX-Android-main/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml)** & **[ic_launcher_round.xml](file:///C:/Users/123/Desktop/FrameX-Android-main/app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml)**: Configured adaptive app launcher icons with background, foreground, and monochrome (Themed Icon) layers supporting Android 8.0+ and Android 13+.

### 3. Overlay Window & Floating HUD Assets
- **Overlay & Notifications**: Updated notification titles (`"GFX FrameMax Active"`, `"GFX FrameMax Stopped"`), service labels (`"GFX Gaming Mode"`), and export metadata (`"GFX FrameMax Performance & Thermal Telemetry Session"`).
- **Build Output**: Reconfigured APK export filenames to `GFX_FrameMax_Pro_v...apk`.

### 4. Verification & Testing
- **Build**: Successfully completed `./gradlew assembleDebug` with 0 errors.
- **Unit Tests**: Executed `./gradlew testDebugUnitTest` — **128 tests passed successfully** (0 failures).
