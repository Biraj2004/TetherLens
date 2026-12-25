# Changelog

All notable changes to **TetherLens** are documented here. Version tags follow Semantic Versioning (`vMAJOR.MINOR.PATCH`).

## [1.0.10] - 2026-12-25
### Added
- **iOS-Inspired Inter Display + Inter Typography (`Type.kt`, `res/font/inter_*.ttf`):** Bundled official Inter v4.1 (`InterDisplay` for `>= 20sp` headings and `InterText` for UI/body with `cv02, cv03, cv04, cv11, tnum` optical/tabular features) paired with `JetBrainsMono` for wire telemetry.
- **Anchored iOS-Inspired Tab Bar & Instant Resume Refresh (`GlassSurfaces.kt`, `MainActivity.kt`):** Replaced bulky Material 3 `NavigationBar` with a compact `62dp` `TetherLensAnchoredTabBar` featuring crisp top hairline, spring-scaled icon pill, and haptic feedback; added `LifecycleEventEffect(ON_RESUME)` so returning from Android Settings refreshes diagnostics immediately.
- **Dark-Mode Cold Launch Window Theme (`values-night/themes.xml` + `values/themes.xml`):** Added matched dark/light window backgrounds (`#090B10` / `#F3F5F9`) to eliminate white flash on dark-mode app startup.

### Fixed
- **Website Opaque Floating Navbar (`docs/src/app.css`, `docs/*.html`):** Replaced translucent header glass with a 100% opaque frosted-white gradient (`#ffffff` to `#f6f9ff`) and switched the header wrapper from `sticky` to `fixed inset-x-0 top-4` across `index.html`, `privacy.html`, `terms.html`, and `legal.html` with `?v=2` cache-busting so underlying text and buttons never bleed through or jitter.
- **Mobile Hamburger Menu Scroll Lock & Zero Layout Shift (`docs/assets/app.js`, `docs/src/app.css`, `docs/index.html`):** Added `position: fixed` background scroll lock (`nav-scroll-locked`) with exact `scrollY` restoration, `touchmove`/`wheel` containment, `mt-auto` footer pinning, opaque drawer backdrop, and GPU-composited `transform: translate3d(...)` transitions so mobile menu items never shift when scrolling up or down.
- **Compose Tactile Press & State Polish (`GlassSurfaces.kt`, `TetherLensViewModel.kt`, `NavRoutes.kt`):** Fixed `tactilePressScale` using passive `pointerInput` gesture tracking (replacing its previously disconnected `MutableInteractionSource`), switched full-width `VaultListRow` and `CreditRow` to non-scaling iOS press highlights, locked `TetherShapes` geometry, unified `ReflectionPalette.accentText` tokens, made the `DiagnoseScreen` tethering toggle card full-row accessible (`Role.Switch`), added stable `LazyColumn` keys across all 4 screens, and removed unused ViewModel fields.

### Changed
- **Apple Fluid Interfaces-Inspired Spring UX (Android App):** Upgraded `CalmSegmentedBar` with a spring-gliding thumb (`animateDpAsState`), added `animateContentSize` fluid card transitions, animated verdict/signal colors (`animateColorAsState`), live status dot breathing pulse, spring refresh rotation, `AnimatedContent` guide transitions, and styled `SheetDragHandle` bottom sheets.
- **SEO, AEO & Complete Credits (`docs/` + `InfoScreen.kt` + `README.md`):** Added pure-ASCII `docs/llms.txt`, enriched JSON-LD `@graph` with `SpeakableSpecification`, `SoftwareSourceCode`, `WebPage`, and `BreadcrumbList`, added an AEO Symptom-to-Fix attribution matrix table in `docs/index.html`, updated `sitemap.xml`, and aligned full upstream credits (including Inter & Inter Display and Apple Fluid Interfaces) across `InfoScreen.kt`, `docs/legal.html`, and `README.md`.

## [1.0.9] - 2026-12-24
### Fixed
- **USB Preferences Routing & Guided Helper Sheet (`SettingsNavigator.kt` + `GlassSurfaces.kt`):** Added runtime permission checking (`resolved.permission`) so Android 9-16 `MANAGE_USB`-protected `UsbDetailsActivity` / `UsbModeChooserActivity` components never throw silent `SecurityException`s or dump users onto unrelated Bluetooth menus when USB Debugging is off. When the OS restricts third-party apps from opening the 'Use USB for' popup directly, TetherLens now presents an in-app **How to open USB Preferences** bottom sheet with numbered Notification Shade instructions plus one-tap **Tethering Settings** and **Connected Devices** shortcuts.
- **OEM-Native Mobile Network Routing Across Manufacturers:** Updated `SettingsNavigator.buildMobileDataTargets` and `<queries>` (`AndroidManifest.xml`) so **Vivo OriginOS/Funtouch OS** opens `Settings$NetworkDashboardActivity` (`SIM_SETTINGS` / `MANAGE_ALL_SIM_PROFILES_SETTINGS` fallbacks), **Samsung One UI** opens `SimCardManagerSettings` / `Settings$ConnectionsSettingsActivity`, **OPPO/OnePlus/Realme ColorOS** opens `com.oplus.wirelesssettings.SimAndMobileNetworkActivity`, **Xiaomi HyperOS/MIUI** opens `DualCardSettings` / `MobileNetworkSettings`, and **Pixel/AOSP** opens `Settings$NetworkDashboardActivity`.

## [1.0.8] - 2026-12-24
### Changed
- **Single Clean Public Release APK (`TetherLens-<tag>.apk`):** Simplified `.github/workflows/android-release.yml` so GitHub Releases attach only the single universal release APK named cleanly `TetherLens-<tag>.apk` plus `SHA256SUMS.txt`, with clear open-source install-safety and code-audit release notes.

### Fixed
- **Full-Height Legal Bottom Sheets & Safe Area Padding (`InfoScreen.kt`):** Added `key(doc)` + `rememberModalBottomSheetState(skipPartiallyExpanded = true)`, `WindowInsets.safeDrawing` horizontal/bottom insets, scrollable body layout, and pinned **Open Web Page** / **Close** action buttons so **Privacy Policy**, **Terms of Use**, and **Apache License 2.0 & Trademarks** all open fully without half-sheet truncation or navigation-bar obstruction.
- **Clean Optical Logo Geometry & Transparent Corners Everywhere:** Wrapped [`assets/logo.svg`](./assets/logo.svg) layers inside an `rx="30"` `<clipPath>` (synced automatically to `docs/assets/logo.svg`, `docs/favicon.svg`, `apple-touch-icon.png`, `android-chrome-*.png`, and circular/squircle `mipmap-*` launchers) so all 4 corners stay 100% transparent, and removed the off-center white inner arc and hard top wave from `assets/logo.svg`, `assets/og-image.svg`, `ic_launcher_background.xml`, and `ic_launcher_foreground.xml` in favor of a smooth feathered top-left optical glow.

## [1.0.7] - 2026-12-24
### Added
- **Local Release Staging & Maintainer Context (`scripts/build-local-release.ps1` + `AGENT_CONTEXT.md`):** Added git-ignored `local-builds/` staging generating all 4 dynamic maintainer artifacts (`universal.apk`, `release-unsigned.apk`, `debug.apk`, `.aab`, plus `SHA256SUMS.txt`) and added [`AGENT_CONTEXT.md`](./AGENT_CONTEXT.md) capturing architecture, OEM routing, and CI rules without hardcoded values.

### Changed
- **Minimal Public Releases:** Restricted `.github/workflows/android-release.yml` and past GitHub Releases to publish only end-user APKs (`universal.apk`, `release-unsigned.apk`, `SHA256SUMS.txt`), keeping `.aab` and `-debug.apk` strictly local/owner-managed and removing Play Store submission notes from public `README.md` and website FAQs.

### Fixed
- **OEM-Native Android Settings Routing (`SettingsNavigator.kt` + `AndroidManifest.xml`):** Replaced generic `ACTION_DATA_ROAMING_SETTINGS` primary routing with OEM-aware intent resolution (`android.settings.MOBILE_NETWORK_LIST` / `VIVO_TETHER_SETTINGS` / ColorOS / One UI / HyperOS targets + expanded `<queries>` declarations) so SIM & Mobile Data and Hotspot & Tethering open the manufacturer's native OS screens cleanly.
- **Dynamic Labeling & Unit Coverage:** Aligned `UsbTetherAnalyzer` tab copy with `Guides -> Laptop / PC`, added detected OEM profile readout to `InfoScreen`, expanded `UsbTetherAnalyzerTest` to 10 passing JVM tests covering OEM intent ordering and PII scrubbing, and updated [architecture.svg](./assets/architecture.svg) & [README.md](./README.md).

## [1.0.6] - 2026-12-24
### Changed
- **Instant 0ms Tab Switching:** Disabled slide/fade `NavDisplay` animations (`EnterTransition.None togetherWith ExitTransition.None`) and redundant top-level re-stacking so switching between `Diagnose`, `Guides`, `Bridge`, and `Info` is instantaneous.
- **Obsidian Dark Mode & Crisp Daylight UI/UX Revamp:** Replaced blue-washed dark surfaces with neutral deep Obsidian (`#0A0C12` / `#151923`) and vivid Cobalt primary buttons (`#2563EB` with `#FFFFFF` labels), refined `PlusJakartaSans` semibold/medium weights and line-heights, removed multi-box clutter in `GuidesScreen` in favor of a calm grouped card with subtle hairlines, and replaced Material 3 checkmark `SegmentedButton`s with a custom sleek `CalmSegmentedBar`.

## [1.0.5] - 2026-12-24
### Fixed
- **Original App Icon Parity Across Dark Mode, Light Mode & Launchers:** Layered `ic_launcher_background` + `ic_launcher_foreground` inside `TetherLensEmblem` so in-app icons always preserve the original optical daylight badge in both Dark Mode and Light Mode, added dedicated clean-contour `ic_launcher_monochrome.xml` for Android 13–16 themed launchers, centered foreground rings comfortably inside the `66dp` adaptive safe zone, and generated standard `mipmap-mdpi` through `mipmap-xxxhdpi` fallback launcher icons.

## [1.0.4] - 2026-12-24
### Added
- **Strict Path-Filtered Android CI & Release Workflows:** Split Android CI ([`.github/workflows/android-ci.yml`](./.github/workflows/android-ci.yml)) to run only on Android code changes (`app/**`, Gradle files) so website, README, and docs updates never trigger Android CI, while keeping tag releases ([`.github/workflows/android-release.yml`](./.github/workflows/android-release.yml)) publishing universal/unsigned/debug APKs, Play Store `.aab`, and `SHA256SUMS.txt`.
- **Dynamic Rule-Based Patch Version Bumper:** Added [`scripts/bump-patch-version.ps1`](./scripts/bump-patch-version.ps1) and upgraded [`.github/workflows/bump-patch-release.yml`](./.github/workflows/bump-patch-release.yml) to compute next semantic versions dynamically and sync `app/build.gradle.kts`, `docs/index.html`, and `docs/sitemap.xml`.

### Fixed
- **Edge-to-Edge Status Bar Scrim, Bottom Sheet & Unified Cobalt Tokens:** Added a subtle top status-bar fade scrim in `MainActivity.kt` so scrolling list cards never clash with status bar clock/battery icons, styled `ModalBottomSheet` (`InfoScreen`) and custom `Snackbar` to match Light & Dark Reflection surfaces, avoided duplicate Android 13+ system copy snackbars, and unified `SegmentedButton` / `FilterChip` / `NavigationBar` active indicators on Cobalt Blue (`#1652E6` / `#7AA7FF`).

## [1.0.3] - 2026-12-24
### Changed
- **Bitwarden-Inspired Calm UI Redesign (Android):** Upgraded `DiagnoseScreen`, `GuidesScreen`, `BridgeScreen`, and `InfoScreen` with shared Double-Bezel vault trays, outside uppercase section headers, grouped full-width icon rows with clear plain-English copy + underlying technical flags, centered screen headers, tactile button press physics, and compact single-line pill safety (`maxLines = 1`).
- **Cleaner Guides Experience:** Removed unnecessary step checkboxes and horizontal brand scrolling in `GuidesScreen`; steps now render as scannable numbered editorial trays with wrapped OEM filter pills and zero horizontal overflow.
- **Website Header Opacity & Compact Pill Sizing:** Increased `.floating-chrome` backdrop opacity so scrolled text never shows distractingly underneath the top bar, and tightened mobile hero status pill copy so it remains a crisp single pill on compact screens.

## [1.0.2] - 2026-12-24
### Added
- **Interactive ADB Companion Mode (`--adb`):** Upgraded [`Win_Fix_And_Enable_USB_Tethering.bat`](./companion-windows/Win_Fix_And_Enable_USB_Tethering.bat) and added [`companion-windows/README.md`](./companion-windows/README.md) with device inspection, interactive `[A/B/C/D/Q]` consent prompts, read-only connectivity inspection, and zero-brick volatile-only guarantees alongside zero-ADB rule-based Windows recovery.
- **Full SEO Meta Mapping & Rich Schema:** Added complete `@graph` structured data (`WebSite`, `SoftwareApplication`, `HowTo`, `FAQPage`), `BreadcrumbList` schemas on legal pages, `hreflang` / `robots` / `canonical` consistency, updated `sitemap.xml`, verifiable engineering metrics, edge-case matrix, Trust & Safety breakdown, and a 7-question FAQ accordion on the website.
- **Play Store Submission Readiness:** Added [`PLAY_STORE_CHECKLIST.md`](./PLAY_STORE_CHECKLIST.md) and verified `bundleRelease` (`.aab`) compilation for Google Play Console submission.

### Fixed
- **Sticky Header Scroll Margin & Top-Icon Scroll:** Increased section `scroll-mt-28` (`112px`) so anchor navigation never clips card borders beneath the floating navbar, wired clicking the TetherLens header icon to smooth-scroll directly to top (`y = 0`), and refined Double-Bezel hover shadows and tablet navbar wrapping.

## [1.0.1] - 2026-12-24
### Added
- **Dedicated Info Screen:** Added a 4th top-level Info screen (`InfoRoute`) featuring centered brand emblem, developer attribution (`Biraj Sarkar · @Biraj2004`), direct GitHub/Repo/Website/Releases links, Upstream & Open-Source credits (`Shizuku`, `AOSP`, `HypoMux & BitChord`, `Unslop`, `Plus Jakarta Sans`, `JetBrains Mono`), and in-app Privacy Policy, Terms of Use, and Apache-2.0 License sheets.
- **SEO & Social Asset Pipeline:** Added automated generation (`docs/scripts/generate-assets.mjs`) for `og-image.png` (`1200x630`), `apple-touch-icon.png` (`180x180`), `favicon-16x16.png`, `favicon-32x32.png`, `favicon.ico`, `android-chrome-192x192.png`, `android-chrome-512x512.png`, `site.webmanifest`, `robots.txt`, and `sitemap.xml`.
- **Dedicated Web Legal Pages:** Added `docs/terms.html` and `docs/legal.html` alongside redesigned `docs/privacy.html`.

### Changed
- **App & Website Craft Upgrade:** Replaced flat styling with Double-Bezel (Doppelrand) hardware cards, hairline rims, crisp SVG stroke icons, zero layout shift dynamic panels, animated mobile glass navigation, centered screen headers, and zero em-dashes across app copy, website, and documentation.

## [1.0.0] - 2026-12-24
### Added
- Native Android Jetpack Compose + Material 3 + Navigation 3 app (`minSdk 26`, `targetSdk 36`) with Light & Reflections specular glass theme and bundled `Plus Jakarta Sans` + `JetBrains Mono` typography.
- **Live USB & Tethering Diagnostics:** Real-time detection of `USB_STATE` (`connected`, `configured`, `mtp`, `rndis`, `ncm`), kernel tethering interfaces (`rndis0`, `usb0`), cellular/Wi-Fi/VPN upstream status, and 6-scenario Root-Cause Verdict engine.
- **OEM-Aware Quick Settings Shortcuts:** Direct deep links to USB Preferences, Tethering Settings, SIM & Mobile Data, VPN Settings, and Developer Options with safe fallbacks.
- **Sequential Fix Guides:** Granular, checkable Phone checklists (Vivo/iQOO, OPPO/Realme/OnePlus, Samsung, Xiaomi, Pixel/Stock) and Laptop checklists (Windows 10/11 RNDIS, Windows 10 CDC-NCM `UsbNcm Host Device`, USB Selective Suspend, VPN Network Lock, macOS).
- **Optional Shizuku Bridge (No Root):** Play-Store-compatible optional `Shizuku` UID 2000 user service with strict allow-list (`rndis`, `ncm`, `mtp`) for phones whose Settings UI stalls on carrier entitlement checks.
- **Privacy-First Architecture:** Zero `INTERNET` permission, zero telemetry, zero ads, and PII-free diagnostic report export.
- **GitHub Pages Documentation Site & Automated Release Workflows:** Tailwind CSS v4 responsive showcase + automated APK & SHA-256 GitHub Release workflow.
