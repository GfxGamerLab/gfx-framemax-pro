# Implementation Plan - True 120Hz+ Shizuku FPS Monitoring & App Whitelist Search

Implement true real-time 120Hz+ FPS monitoring via Shizuku (`dumpsys gfxinfo [package_name] framestats` / SurfaceFlinger frame timing queries) across telemetry monitors and UI cards, and integrate a real-time search bar (`TextField`) into the App Whitelist / Game Launcher section for instant filtering.

## User Review Required

> [!IMPORTANT]
> - **Shizuku / ADB Gfxinfo**: Real-time true FPS collection requires Shizuku/ADB permissions when measuring active game packages (`dumpsys gfxinfo framestats`). If offline or without Shizuku, it falls back gracefully to Choreographer / surface telemetry without hard 60 FPS caps.
> - **Search Filter**: The App Whitelist / Game Launcher sections will feature an instantaneous search bar to filter installed or whitelisted apps by label or package name.

## Proposed Changes

### 1. True 120Hz+ FPS Monitoring (`metrics/Monitors.kt`, `ui/screens/dashboard/components/LiveFpsSparklineCard.kt`)
- Update `FpsMonitor` in `Monitors.kt` to query `dumpsys gfxinfo <package> framestats` (or surface frame interval timestamps via Shizuku) when an active game package is running, calculating true instantaneous refresh rates up to 120Hz+ (removing 60 FPS artificial ceiling).
- Scale live FPS sparkline and numerical metrics in `LiveFpsSparklineCard.kt` dynamically up to 120Hz+ range.

### 2. App Whitelist / Game Launcher Search Bar Integration (`ui/screens/performance/sections/AppWhitelistSection.kt`, `GameLauncherSection.kt`, `PerformanceViewModel.kt`)
- Add a search `OutlinedTextField` at the top of `AppWhitelistSection.kt` and `GameLauncherSection.kt`.
- Update `PerformanceViewModel` and UI state to maintain search query text and filter the list of apps in real-time by app label or package name.

## Verification Plan

### Automated Tests
- Build verification via `gradle_build` (`app:assembleDebug`).

### Manual Verification
- Deploy app, test live FPS monitor with and without Shizuku.
- Test searching apps in the Whitelist / Game Launcher section.
