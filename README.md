<div align="center">
  <img src="./assets/banner.svg" alt="TetherLens Banner" width="100%" />
</div>

<br />

<div align="center">

[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026–36)-1652E6?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203%20%2B%20Nav3-0D8572?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Offline](https://img.shields.io/badge/INTERNET%20Permission-None%20(100%25%20Offline)-0A8754?style=for-the-badge)](#-privacy--play-store-compliance)
[![License](https://img.shields.io/badge/License-Apache%202.0-334155?style=for-the-badge)](./LICENSE)

**Pinpoint why USB tethering silently fails between your Android phone and Windows/macOS laptop—and fix it step by step without root.**

[Website & Guides](https://biraj2004.github.io/TetherLens/) · [GitHub Releases](https://github.com/Biraj2004/TetherLens/releases) · [Privacy Policy](./PRIVACY.md) · [Windows Companion Script](./companion-windows/Win_Fix_And_Enable_USB_Tethering.bat)

</div>

---

## The Niche Problem TetherLens Solves

Have you ever plugged in your phone, tapped **USB tethering**, watched the toggle look normal (or snap back), and saw **nothing** appear in Windows Network Connections?

Most guides blame "missing laptop drivers." In reality, on modern Android (including Android 14–16 OEM builds like OriginOS, Funtouch OS, HyperOS, and ColorOS), USB tethering fails across **four distinct layers**:

1. **Phone OS / Carrier Entitlement Stall:** You tap *USB tethering*, Android logs `startTethering`, yet carrier provisioning checks (`isCarrierConfigAffirmsEntitlementCheckRequired=true` with empty `provisioningApp`) keep `sys.usb.config` stuck in `charging` or `mtp`. Your laptop never receives an RNDIS or CDC-NCM USB interface.
2. **USB Role Confusion (`Connected device` vs `This device`):** Tapping *This device* under *USB controlled by* triggers an OTG host swap that fails with `"Could not switch"` on a PC USB port.
3. **Windows 10 CDC-NCM Driver Gap:** Modern Android phones often switch to `CDC-NCM` (`USB\Class_02&SubClass_0d&Prot_00`) instead of `RNDIS`. Windows 10 Build 19045 leaves that generic class commented out in `usbncm.inf`, leaving Device Manager with an unrecognized device.
4. **Silent Blockers:** Charge-only cables, USB Selective Suspend, disabled `DsmSvc` / `PlugPlay`, or active VPN kill-switches (`Network Lock` / phone VPNs).

**TetherLens** separates all four layers in real time so you know in 2 seconds whether the fault is on the **Phone**, **Cable/Port**, **VPN/Data**, or **Laptop Driver**—and gives you exact sequential steps and direct Settings shortcuts to resolve it.

<div align="center">
  <img src="./assets/architecture.svg" alt="TetherLens Diagnostic Architecture" width="100%" />
</div>

---

## Features

| Capability | Privilege Needed | Description |
| :--- | :--- | :--- |
| **Live USB & Interface Telemetry** | None (Standard App) | Reads sticky `android.hardware.usb.action.USB_STATE` (`connected`, `configured`, `mtp`, `rndis`, `ncm`), kernel network interfaces (`rndis0`, `usb0`, IPv4/IPv6, MTU), and upstream Cellular / Wi-Fi / VPN state. |
| **6-Scenario Root-Cause Verdict** | None (Standard App) | Clearly attributes issues (`Phone OS / Carrier`, `Cable / USB Port`, `Data / VPN Routing`, or `Link Healthy`) instead of guessing. |
| **One-Tap System Shortcuts** | None (Standard App) | OEM-safe Intent jumps straight to **USB Preferences**, **Tethering Settings**, **SIM & Mobile Data**, **VPN Settings**, and **Developer Options**. |
| **Sequential Checkable Guides** | None (Standard App) | Brand-tailored Phone checklists (*Vivo/iQOO, OPPO/Realme/OnePlus, Samsung, Xiaomi/HyperOS, Pixel/Stock*) and Windows 10/11 + macOS steps. |
| **Optional Shizuku Bridge** | Optional Shizuku (No Root) | For phones whose Settings UI ignores the USB tethering switch, an optional [Shizuku](https://shizuku.rikka.app/) `UID 2000` user service lets you switch USB to `rndis` or `ncm` with one tap (strict allow-list, no arbitrary shell execution). |
| **Zero-PII Diagnostic Export** | None (Standard App) | Copy or share a clean snapshot excluding serial numbers, IMEI, MACs, and personal data. |

---

## Privacy & Play Store Compliance

TetherLens is engineered to be **provably offline**:
- **Zero `INTERNET` permission** in [`AndroidManifest.xml`](./app/src/main/AndroidManifest.xml) (`ACCESS_NETWORK_STATE` only).
- **Zero analytics, ads, or crash beacons.**
- **Strict Shizuku Allow-List:** [`UsbBridgeService.kt`](./app/src/main/java/dev/biraj/tetherlens/shizuku/UsbBridgeService.kt) only permits `rndis`, `ncm`, `mtp`, or `""` (charging reset) via standard `svc usb setFunctions`.
- See [`PRIVACY.md`](./PRIVACY.md) and [`SECURITY.md`](./SECURITY.md) for full details.

---

## Windows Companion Script

Pair TetherLens with [`companion-windows/Win_Fix_And_Enable_USB_Tethering.bat`](./companion-windows/Win_Fix_And_Enable_USB_Tethering.bat) on Windows 10/11 to automatically:
- Start required PnP/DHCP services (`PlugPlay`, `DeviceInstall`, `DsmSvc`, `Dhcp`, `NlaSvc`, `nsi`)
- Disable USB Selective Suspend (AC & DC)
- Clean stale `VID_0000` descriptor failures and rescan USB hubs
- Re-bind inbox RNDIS / `UsbNcm` drivers, renew DHCP, and ping the phone gateway

---

## Building from Source

```bash
git clone https://github.com/Biraj2004/TetherLens.git
cd TetherLens
./gradlew testDebugUnitTest lintDebug assembleDebug
```

### Automated Releases & Patch Versioning
- Pushing a semantic version tag (`v1.0.0`, `v1.0.1`, ...) triggers [`.github/workflows/android-release.yml`](./.github/workflows/android-release.yml), which runs unit tests, lint, builds both APKs + `SHA256SUMS.txt`, and publishes a GitHub Release automatically.
- You can also trigger [`.github/workflows/bump-patch-release.yml`](./.github/workflows/bump-patch-release.yml) from GitHub Actions (`workflow_dispatch`) to automatically increment the patch version (`v1.0.x` -> `v1.0.(x+1)`), commit the version bump, and tag the next release.

---

## License

Licensed under the [Apache License 2.0](./LICENSE).
