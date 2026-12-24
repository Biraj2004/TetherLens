# Privacy Policy | TetherLens

**Effective Date:** 2026-12-24  
**Developer:** Biraj Sarkar ([Biraj2004](https://github.com/Biraj2004))

## 1. Zero Data Collection, Zero Telemetry, Offline by Design
TetherLens is built to be **provably offline**:
- **No `INTERNET` permission:** `AndroidManifest.xml` intentionally omits `android.permission.INTERNET`. The app cannot transmit telemetry, analytics, crash logs, or user diagnostics over the network.
- **No Ads or Tracking SDKs:** TetherLens contains zero advertising, analytics, or third-party tracking libraries.
- **Zero Persistent Personal Data:** No account, phone number, IMEI, hardware serial number, or location data is ever read or stored (`android:allowBackup="false"`).

## 2. What Local System State TetherLens Reads
To diagnose why USB tethering is not working, TetherLens reads strictly in-memory on-device state while open:
1. Sticky `android.hardware.usb.action.USB_STATE` broadcast extras (`connected`, `configured`, `mtp`, `ptp`, `rndis`, `ncm`, `adb`).
2. Local OS `NetworkInterface` entries matching tethering names (`rndis*`, `usb*`, `ncm*`) and their local interface IP/MTU.
3. `ConnectivityManager` transport flags (`ACCESS_NETWORK_STATE`) to report whether Cellular, Wi-Fi, or a VPN tunnel is currently active.

## 3. Optional Shizuku Integration
If you separately install and authorize **Shizuku** (`moe.shizuku.privileged.api`), TetherLens binds to a local user service strictly to query or request standard Android USB gadget functions (`rndis` / `ncm` / `mtp`) when your OEM Settings UI stalls. This is completely optional and never runs without your explicit action and Shizuku authorization.

## 4. Exported Reports
When you tap **Copy Report** or **Share**, the generated text contains only OS version, device manufacturer/model, USB gadget booleans, and tethering interface names, never serial numbers, MAC addresses, or personal identifiers. You stay in complete control of where you paste or share it.

## 5. Google Play Data Safety Summary
- **Data collected:** None.
- **Data shared:** None.
- **Security practices:** Offline-only binary without `INTERNET` permission; open-source Apache-2.0 codebase.
