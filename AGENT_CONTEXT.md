# TetherLens Architecture & Engineering Context

This document preserves technical, design, automation, and distribution context for contributors and future coding sessions without hardcoding device serials, user filesystem paths, or static version strings.

---

## 1. Core Problem Solved
TetherLens diagnoses silent USB tethering failures between Android phones and Windows/macOS computers across four isolated layers:
1. **Phone OS / Carrier Entitlement Stall:** Android logs `startTethering`, yet carrier provisioning checks leave `sys.usb.config` stuck on `charging` or `mtp`.
2. **USB Host Role Swap:** Selecting `This device` under *USB controlled by* requests OTG host mode, causing PC host ports to reject the switch (`"Could not switch"`).
3. **Windows 10 CDC-NCM Driver Gap:** Modern phones advertising `CDC-NCM` (`Class_02&SubClass_0d&Prot_00`) remain unmatched on Windows 10 Build 19045 unless bound to `UsbNcm Host Device`.
4. **Silent Routing Blockers:** Charge-only cables, USB Selective Suspend, stopped Windows PnP/DHCP services, or active VPN kill-switches (`Network Lock` / Always-On VPN).

---

## 2. Dynamic & Rule-Based Android Architecture
- **100% Offline Manifest (`app/src/main/AndroidManifest.xml`):**
  - Intentionally omits `android.permission.INTERNET` and sets `android:allowBackup="false"`.
  - Reads only sticky `android.hardware.usb.action.USB_STATE`, local `NetworkInterface` entries (`rndis*`, `usb*`, `ncm*`), and `ConnectivityManager` link/transport capabilities (`ACCESS_NETWORK_STATE`).
  - Declares explicit `<queries>` entries so `resolveActivityInfo()` reliably discovers native OEM Settings activities on Android 11+ (`targetSdk 36`).
- **Native OEM Settings Routing (`core/SettingsNavigator.kt` & `UsbPreferencesHelperSheet`):**
  - Dynamically inspects `Build.MANUFACTURER` via `GuideContent.detectDefaultBrand(...)` (`OemBrand`: Vivo/iQOO, OPPO/Realme/OnePlus, Samsung, Xiaomi/POCO/Redmi, Pixel/Stock).
  - Routes **SIM & Mobile Data**, **Hotspot & Tethering**, **USB Preferences**, **VPN**, and **Developer Options** to manufacturer-native activities first while checking `exported == true` and `resolved.permission` (`MANAGE_USB` boundary) before launching.
  - When Android 9–16 blocks unprivileged access to `UsbDetailsActivity` / `UsbModeChooserActivity`, `MainActivity.kt` opens `UsbPreferencesHelperSheet` with Notification Shade instructions and direct **Connected Devices** / **Tethering Settings** shortcuts.
- **Navigation & Design System (`ui/`):**
  - Navigation 3 `NavDisplay` uses `EnterTransition.None togetherWith ExitTransition.None` across all top-level routes (`DiagnoseRoute`, `GuidesRoute`, `BridgeRoute`, `InfoRoute`) for instantaneous tab switching, paired with a compact iOS-inspired `TetherLensAnchoredTabBar` and `LifecycleEventEffect(ON_RESUME)` instant diagnostics refresh on Settings return.
  - Shared `Theme.kt`, `Type.kt` (`InterDisplay` + `InterText` with SF Pro-inspired `cv02,cv03,cv04,cv11,tnum` features + `JetBrainsMono`), and `GlassSurfaces.kt` implement an Obsidian Dark / Daylight Paper theme with unified `ReflectionPalette` tokens, `values-night/themes.xml` dark cold-start parity, locked `TetherShapes` geometry, subtle status-bar fade scrim, iOS-inspired spring-gliding `CalmSegmentedBar`, passive `pointerInput` `tactilePressScale` spring compression, `animateContentSize` fluid card transitions, iOS-highlight `VaultListRow` lists, and read-first numbered guide cards.
  - `TetherLensEmblem` composites both `ic_launcher_background` and `ic_launcher_foreground` so in-app branding preserves the exact original icon in Dark and Light modes alongside `ic_launcher_monochrome.xml`.
- **Optional Non-Root Bridge (`core/ShizukuBridge.kt` & `shizuku/UsbBridgeService.kt`):**
  - Never required for core diagnostics. When user-authorized via Shizuku, `UsbBridgeService` enforces a strict allow-list (`rndis`, `ncm`, `mtp`, or charging reset) via volatile `svc usb setFunctions` calls that revert cleanly on cable disconnect or reboot.

---

## 3. Windows & Optional ADB Companion (`companion-windows/`)
- `Win_Fix_And_Enable_USB_Tethering.bat` defaults to rule-based Windows repair without Developer Options or ADB (`PlugPlay`, `DeviceInstall`, `DsmSvc`, `Dhcp`, `NlaSvc`, `nsi`, USB Selective Suspend disable, stale `VID_0000` cleanup, PnP rescan, inbox RNDIS/NCM binding, DHCP renewal).
- `--adb` (or interactive menu option `[2]`) adds an interactive USB Debugging assistant that displays connected device metadata, inspects read-only tethering state, and requires explicit confirmation before issuing volatile runtime USB mode switches (`rndis`, `ncm`, `mtp`). Zero firmware, bootloader, `/system`, or NVRAM writes.

---

## 4. Owner Distribution & Automated Release Channels

### Public GitHub Releases (Minimal End-User Artifacts Only)
- `.github/workflows/android-release.yml` runs ONLY on `v*.*.*` semantic tags (or manual `workflow_dispatch`).
- Public Releases attach **only**:
  - `TetherLens-<tag>.apk` (the universal minified release build, named cleanly without `-universal`)
  - `SHA256SUMS.txt`
- Public GitHub Releases intentionally **exclude** `.aab` Play Store bundles, `-debug.apk`, and duplicate unsigned APKs, and include an open-source install-safety disclaimer explaining the build is store-unsigned/self-signed, 100% offline (`NO INTERNET`), and open for full source review. Play Store / store submissions remain strictly owner-managed.

### Local Maintainer Staging (`local-builds/`, Git-Ignored)
- `local-builds/` (listed in `.gitignore`, never pushed) holds all four full maintainer artifacts generated dynamically for the current version in `app/build.gradle.kts` via `scripts/build-local-release.ps1`:
  - `TetherLens-<tag>-universal.apk`
  - `TetherLens-<tag>-release-unsigned.apk`
  - `TetherLens-<tag>-debug.apk`
  - `TetherLens-<tag>.aab` (Play Console bundle; `targetSdk 36`, R8 + resource shrinking enabled, zero `INTERNET` permission, Data Safety: None collected / None shared)
  - `SHA256SUMS.txt`

### Path-Filtered CI, Docs Site & Dynamic Version Bumping
- `.github/workflows/android-ci.yml` triggers on `main` only when Android/Gradle files change (`app/**`, `gradle/**`, `*.gradle.kts`, `gradle.properties`, `gradlew*`), preventing website/README/doc edits from running Android CI.
- `- `.github/workflows/pages.yml` deploys `docs/` cleanly when `docs/**` changes (100% opaque fixed floating header, scroll-locked opaque mobile drawer, `?v=2` asset cache-busting, Tailwind CSS v4 bundle, JSON-LD `@graph` + `SpeakableSpecification`, `#aeo-summary` matrix, `llms.txt`, and `sitemap.xml`).
- `scripts/bump-patch-version.ps1` and `.github/workflows/bump-patch-release.yml` calculate the next semantic version dynamically from `max(latest v*.*.* tag, app/build.gradle.kts)` and update `app/build.gradle.kts`, `docs/index.html`, and `docs/sitemap.xml` without hardcoded version strings.
