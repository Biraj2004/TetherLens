<div align="center">
  <img src="./docs/android-chrome-192x192.png" alt="TetherLens Icon" width="84" height="84" />

  <h1>TetherLens</h1>

  <p>
    <strong>USB tethering root-cause diagnostics and non-root recovery for Android and Windows</strong>
  </p>

  <p>
    <a href="https://developer.android.com/"><img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026--36)-1850DB?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" /></a>
    <a href="https://developer.android.com/jetpack/compose"><img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203%20%2B%20Nav3-0D8572?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" /></a>
    <a href="./PRIVACY.md"><img src="https://img.shields.io/badge/INTERNET%20Permission-None%20(Offline)-059669?style=for-the-badge" alt="Offline No INTERNET Permission" /></a>
    <a href="./LICENSE"><img src="https://img.shields.io/badge/License-Apache%202.0-334155?style=for-the-badge" alt="Apache 2.0 License" /></a>
  </p>

  <p>
    <a href="https://biraj2004.github.io/TetherLens/">Website &amp; Guides</a>
    &middot;
    <a href="https://github.com/Biraj2004/TetherLens/releases">GitHub Releases</a>
    &middot;
    <a href="./PRIVACY.md">Privacy Policy</a>
    &middot;
    <a href="https://biraj2004.github.io/TetherLens/terms.html">Terms</a>
    &middot;
    <a href="./companion-windows/Win_Fix_And_Enable_USB_Tethering.bat">Windows Companion Script</a>
  </p>
</div>

<div align="center">
  <img src="./assets/banner.svg" alt="TetherLens Banner" width="100%" />
</div>

---

## Overview

Plugged in your phone, tapped **USB tethering**, watched the switch appear normal (or snap back), and saw **nothing** appear in Windows Network Connections?

Most guides blame missing laptop drivers. In reality, on modern Android (including Android 14 to 16 OEM builds such as OriginOS, Funtouch OS, HyperOS, and ColorOS), USB tethering stalls across **four distinct layers**:

1. **Phone OS / Carrier Entitlement Stall:** Android logs `startTethering`, yet carrier provisioning checks (`isCarrierConfigAffirmsEntitlementCheckRequired=true` with empty `provisioningApp`) keep `sys.usb.config` stuck on `charging` or `mtp`. Your laptop never receives an RNDIS or CDC-NCM USB interface.
2. **USB Role Swap Trap (`Connected device` vs `This device`):** Tapping **This device** under *USB controlled by* triggers an OTG host swap that fails with `"Could not switch"` on a PC USB port.
3. **Windows 10 CDC-NCM Driver Gap:** Modern phones often enumerate `CDC-NCM` (`USB\Class_02&SubClass_0d&Prot_00`) instead of `RNDIS`. Windows 10 Build 19045 leaves that generic class commented out in `usbncm.inf`, leaving Device Manager with an unrecognized device.
4. **Silent Blockers:** Charge-only cables, USB Selective Suspend, stopped `DsmSvc` or `PlugPlay`, or active VPN kill-switches (`Network Lock` or phone VPNs).

**TetherLens** inspects all four layers live so you know immediately whether the fault lies on the **Phone**, **Cable / Port**, **VPN / Upstream**, or **Laptop Driver**, and provides exact checklists and Settings shortcuts to fix it without root.

<div align="center">
  <img src="./assets/architecture.svg" alt="TetherLens Diagnostic Architecture" width="100%" />
</div>

---

## Features

| Screen / Capability | Privilege Needed | Description |
| :--- | :--- | :--- |
| **Diagnose Screen** | Standard App (No Special Perm) | Reads sticky `android.hardware.usb.action.USB_STATE` (`connected`, `configured`, `mtp`, `rndis`, `ncm`), kernel network interfaces (`rndis0`, `usb0`, IPv4/IPv6, MTU), and upstream Cellular / Wi-Fi / VPN state with a 6-scenario Root-Cause Verdict engine and instant `ON_RESUME` refresh when returning from Settings. |
| **One-Tap Native OS Shortcuts** | Standard App (No Special Perm) | OEM-aware Intent routing (`Vivo OriginOS`, `OPPO/OnePlus ColorOS`, `Samsung One UI`, `Xiaomi HyperOS`, `Pixel`) directly to native **Hotspot & Tethering**, **SIM & Mobile Data**, **VPN**, and **Developer Options**, plus a guided **How to open USB Preferences** bottom sheet where Android 9–16 enforces `MANAGE_USB`. |
| **Sequential Fix Guides** | Standard App (No Special Perm) | Clean, numbered read-first phone playbooks (*Vivo/iQOO, OPPO/Realme/OnePlus, Samsung, Xiaomi/HyperOS, Pixel/Stock*) plus Windows 10/11 and macOS playbooks paired with direct OS Settings shortcuts. |
| **Optional Shizuku Bridge** | Optional Shizuku (No Root) | For phones whose Settings UI ignores the USB tethering switch, an optional [Shizuku](https://shizuku.rikka.app/) `UID 2000` user service switches USB to `rndis` or `ncm` with one tap via a strict allow-list (`rndis`, `ncm`, `mtp`, reset). |
| **In-App Info & Legal Screen** | Standard App (No Special Perm) | Centered app identity, full-height Privacy Policy, Terms of Use, Apache-2.0 License sheets, Developer profile links, and Upstream & Open-Source credits. |
| **Zero-PII Diagnostic Export** | Standard App (No Special Perm) | Copies or shares a clean diagnostic snapshot omitting IMEI, serial numbers, phone numbers, and MAC addresses. |

---

## Privacy & Play Store Compliance

TetherLens is **provably offline by manifest**:
- **Zero `INTERNET` permission** in [`AndroidManifest.xml`](./app/src/main/AndroidManifest.xml) (`ACCESS_NETWORK_STATE` only).
- **Zero analytics, ads, or telemetry SDKs.**
- **Strict Shizuku Allow-List:** [`UsbBridgeService.kt`](./app/src/main/java/dev/biraj/tetherlens/shizuku/UsbBridgeService.kt) only permits `rndis`, `ncm`, `mtp`, or `""` (charging reset) via `svc usb setFunctions`.
- See [`PRIVACY.md`](./PRIVACY.md), [Terms of Use](https://biraj2004.github.io/TetherLens/terms.html), and [`SECURITY.md`](./SECURITY.md).

---

## Windows + Optional ADB Companion Script

Pair TetherLens with [`companion-windows/Win_Fix_And_Enable_USB_Tethering.bat`](./companion-windows/Win_Fix_And_Enable_USB_Tethering.bat) ([Companion Docs](./companion-windows/README.md)) on Windows 10/11:
- **Rule-Based Windows Mode (`--auto`, no Developer Options or ADB needed):** Starts `PlugPlay`, `DeviceInstall`, `DsmSvc`, `Dhcp`, `NlaSvc`, and `nsi`; disables USB Selective Suspend on AC and DC plans; cleans stale `VID_0000` nodes; rescans USB hubs; binds inbox RNDIS / `UsbNcm` drivers; and renews DHCP.
- **Optional Interactive ADB Mode (`--adb` or Menu Option `[2]`):** When an OEM phone UI ignores tethering, authorize USB Debugging, inspect live device/USB mode read-only, and choose interactively (`[A]` RNDIS, `[B]` CDC-NCM, `[C]` Inspect Only, `[D]` Restore MTP). Uses runtime-only `svc usb setFunctions` switches (zero firmware/NVRAM edits; unplugging or rebooting resets everything).

---

## Building from Source

```bash
git clone https://github.com/Biraj2004/TetherLens.git
cd TetherLens
./gradlew testDebugUnitTest lintDebug assembleDebug
```

### Release Channels & Dynamic Versioning
- **Path-Filtered CI ([`.github/workflows/android-ci.yml`](./.github/workflows/android-ci.yml)):** Runs Android unit tests and lint checks on `main` only when Android source or Gradle files change.
- **Tag-Triggered Public Releases ([`.github/workflows/android-release.yml`](./.github/workflows/android-release.yml)):** Builds and publishes a single clean universal release APK (`TetherLens-<tag>.apk`) plus `SHA256SUMS.txt` whenever a `v*.*.*` tag is pushed.
- **Dynamic Version Bumpers ([`.github/workflows/bump-patch-release.yml`](./.github/workflows/bump-patch-release.yml) & [`scripts/bump-patch-version.ps1`](./scripts/bump-patch-version.ps1)):** Dynamically compute next semantic versions and sync Gradle and website metadata.
- **Local Staging & Engineering Context:** See [`AGENT_CONTEXT.md`](./AGENT_CONTEXT.md) for maintainer context and git-ignored local build staging rules.

---

## Developer & Upstream Credits

- **Developer:** **Biraj Sarkar** ([@Biraj2004](https://github.com/Biraj2004))
- **Shizuku API & UserService:** [RikkaW &amp; Shizuku Contributors](https://shizuku.rikka.app/) (Apache-2.0) for optional non-root `UID 2000` USB function switching.
- **Jetpack Compose &amp; Navigation 3:** [Android Open Source Project (AOSP)](https://source.android.com/) (Apache-2.0) for Material 3, edge-to-edge system bar handling, and scene routing.
- **Visual System &amp; Companion Context:** [HypoMux](https://github.com/Biraj2004/HypoMux) &amp; [BitChord](https://github.com/Biraj2004) for Light &amp; Reflections surface tokens, Double-Bezel craft, and Windows multi-WAN troubleshooting context.
- **Fluid Motion &amp; Tactile Physics Reference:** [Apple Human Interface Guidelines / Fluid Interfaces](https://developer.apple.com/design/human-interface-guidelines/motion) for interruptible spring-driven feedback, gliding segmented controls, and zero-bounce natural transitions.
- **Unslop Design System:** [Damir Sokolovsky](https://heydamir.design/unslop) (CC BY 4.0) for quiet chrome and hierarchy principles.
- **Web Stack &amp; Typography:** [Tailwind CSS v4](https://tailwindcss.com/) (MIT), [Resvg-js](https://github.com/line/resvg-js) (MPL-2.0), [Inter &amp; Inter Display](https://rsms.me/inter/) (Rasmus Andersson, SIL OFL 1.1), [Plus Jakarta Sans](https://fonts.google.com/specimen/Plus+Jakarta+Sans) &amp; [JetBrains Mono](https://www.jetbrains.com/lp/mono/) (SIL OFL 1.1).

---

## Documentation & Web Index

- **Website &amp; Interactive Troubleshooter:** [biraj2004.github.io/TetherLens](https://biraj2004.github.io/TetherLens/)
- **AI / AEO Summary (`llms.txt`):** [`docs/llms.txt`](./docs/llms.txt)
- **Architecture &amp; Maintainer Context:** [`AGENT_CONTEXT.md`](./AGENT_CONTEXT.md)
- **Release History:** [`CHANGELOG.md`](./CHANGELOG.md)
- **Privacy &amp; Security:** [`PRIVACY.md`](./PRIVACY.md) &middot; [`SECURITY.md`](./SECURITY.md) &middot; [`CONTRIBUTING.md`](./CONTRIBUTING.md)
- **Windows Companion Spec:** [`companion-windows/README.md`](./companion-windows/README.md)

---

## License

Licensed under the [Apache License 2.0](./LICENSE).
