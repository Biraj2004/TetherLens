# Changelog

All notable changes to **TetherLens** are documented here. Version tags follow Semantic Versioning (`vMAJOR.MINOR.PATCH`).

## [1.0.0] - 2026-12-24
### Added
- Native Android Jetpack Compose + Material 3 + Navigation 3 app (`minSdk 26`, `targetSdk 36`) with Light & Reflections specular glass theme and bundled `Plus Jakarta Sans` + `JetBrains Mono` typography.
- **Live USB & Tethering Diagnostics:** Real-time detection of `USB_STATE` (`connected`, `configured`, `mtp`, `rndis`, `ncm`), kernel tethering interfaces (`rndis0`, `usb0`), cellular/Wi-Fi/VPN upstream status, and 6-scenario Root-Cause Verdict engine.
- **OEM-Aware Quick Settings Shortcuts:** Direct deep links to USB Preferences, Tethering Settings, SIM & Mobile Data, VPN Settings, and Developer Options with safe fallbacks.
- **Sequential Fix Guides:** Granular, checkable Phone checklists (Vivo/iQOO, OPPO/Realme/OnePlus, Samsung, Xiaomi, Pixel/Stock) and Laptop checklists (Windows 10/11 RNDIS, Windows 10 CDC-NCM `UsbNcm Host Device`, USB Selective Suspend, VPN Network Lock, macOS).
- **Optional Shizuku Bridge (No Root):** Play-Store-compatible optional `Shizuku` UID 2000 user service with strict allow-list (`rndis`, `ncm`, `mtp`) for phones whose Settings UI stalls on carrier entitlement checks.
- **Privacy-First Architecture:** Zero `INTERNET` permission, zero telemetry, zero ads, and PII-free diagnostic report export.
- **GitHub Pages Documentation Site & Automated Release Workflows:** Tailwind CSS v4 responsive showcase + automated APK & SHA-256 GitHub Release workflow.
