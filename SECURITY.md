# Security Policy

## Reporting a Vulnerability
If you discover a security issue in TetherLens or its optional Shizuku bridge, please open a private security advisory on GitHub or contact the maintainer via GitHub (`@Biraj2004`).

## Security Design Principles
- **Least Privilege:** No `INTERNET` permission, no `READ_PHONE_STATE`, no location permissions, and no root access required.
- **Allow-Listed Shizuku Commands:** `UsbBridgeService` enforces a strict allow-list (`rndis`, `ncm`, `mtp`, `""`) and rejects arbitrary shell commands.
- **No Persistent System Modification:** Any USB gadget switch requested via Shizuku is temporary and reverts cleanly on cable unplug or reboot.
