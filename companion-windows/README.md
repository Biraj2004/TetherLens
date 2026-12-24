# TetherLens Companion for Windows (`Win_Fix_And_Enable_USB_Tethering.bat`)

A plaintext, auditable, rule-based Windows 10/11 diagnostic and recovery companion for **ALL USB-tethered phones** (Android RNDIS, Android CDC-NCM, Vivo, iQOO, OPPO, Realme, OnePlus, Samsung, Xiaomi, Pixel, Motorola, and Apple iPhone).

---

## Two Ways to Run It

### 1. Rule-Based Windows Repair (Default — No Developer Options, No ADB)
Run `Win_Fix_And_Enable_USB_Tethering.bat` (or pass `--auto`) to repair the Windows PC side safely without enabling Developer Options on your phone:
1. **System Services:** Ensures `PlugPlay`, `DeviceInstall`, `DsmSvc`, `Dhcp`, `NlaSvc`, `netprofm`, and `nsi` are enabled and started.
2. **USB Power Rules:** Disables USB Selective Suspend on AC & DC schemes so hubs do not drop enumeration.
3. **Bus Recovery:** Clears stale `VID_0000` phantom USB descriptor errors and triggers `pnputil /scan-devices`.
4. **Driver Binding:** Binds inbox Windows `RNDIS` drivers and detects Windows 10 Build 19045 `CDC-NCM` (`Class_02&SubClass_0d`) or vendor driver gaps.
5. **Adapter & DHCP:** Re-enables disabled tethering NICs, renews DHCP leases, pings the phone gateway, and warns if a VPN Network Lock is active.

### 2. Optional Interactive ADB Assistant (`--adb` or Menu Option `[2]`)
If an OEM phone ROM (for example OriginOS / Funtouch OS / HyperOS with carrier entitlement lock) refuses to switch out of `MTP / Charging` when you tap **USB tethering**, connect with **USB Debugging** authorized and run:

```bat
Win_Fix_And_Enable_USB_Tethering.bat --adb
```

It detects your phone model & Android version, displays current `svc usb getFunctions` state, and **asks interactively** what you want to run:
- `[A]` Trigger temporary USB Tethering (`rndis` with automatic `ncm` fallback) + bind Windows adapter
- `[B]` Trigger `CDC-NCM` directly (`svc usb setFunctions ncm`)
- `[C]` **Inspect Only** (read-only `sys.usb.config` & connectivity tethering flags — zero changes)
- `[D]` Restore safe `MTP` default
- `[Q]` Cancel without changes

---

## Security, Privacy & Zero-Brick Guarantee

- **Plaintext & Auditable:** Single hybrid `.bat` + PowerShell script you can inspect in any editor before running.
- **No Network Calls:** Makes zero HTTP requests, uploads zero logs, and collects zero personal identifiers (IMEI, contacts, photos, serial numbers are never exported or transmitted).
- **Non-Destructive & Reversible (Safe for Personal or Travel Devices):**
  - Never flashes partitions, unlocks bootloaders, modifies `/system`, edits `persist.*` NVRAM properties, or bypasses carrier billing.
  - Optional ADB commands invoke Android's standard volatile runtime gadget switch (`svc usb setFunctions`), which resets automatically when you unplug the cable or reboot the phone.
- **Idempotent:** Safe to run repeatedly; already-healthy Windows services and drivers are skipped automatically.

---

## CLI Quick Reference

| Command | Privilege | Action |
| :--- | :--- | :--- |
| `Win_Fix_And_Enable_USB_Tethering.bat` | Prompted UAC | Interactive diagnostic dashboard + 7 actions |
| `Win_Fix_And_Enable_USB_Tethering.bat --status` | Standard User | Read-only USB & adapter health report |
| `Win_Fix_And_Enable_USB_Tethering.bat --auto` | Prompted UAC | Automatic rule-based Windows repair + live watch |
| `Win_Fix_And_Enable_USB_Tethering.bat --adb` | Standard User (UAC if binding NICs) | Interactive ADB inspection & non-destructive USB switch |
| `Win_Fix_And_Enable_USB_Tethering.bat --help` | Standard User | Usage reference |
