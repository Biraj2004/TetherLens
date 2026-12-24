package dev.biraj.tetherlens.model

object GuideContent {

    fun phoneStepsFor(brand: OemBrand): List<GuideStep> = when (brand) {
        OemBrand.VIVO -> listOf(
            GuideStep(
                id = "vivo_1",
                title = "Unlock phone and turn Mobile Data ON first",
                detail = "OriginOS and Funtouch OS run a carrier entitlement check before enabling RNDIS. Ensure SIM mobile data is switched ON (or Wi-Fi is active) and your screen is unlocked."
            ),
            GuideStep(
                id = "vivo_2",
                title = "Unplug cable, replug, and skip File Transfer",
                detail = "When the USB prompt appears, leave it on 'Charging only'. Selecting File Transfer locks the Vivo USB gadget onto MTP + Virtual CD-ROM (PID_6012) on many builds."
            ),
            GuideStep(
                id = "vivo_3",
                title = "Keep 'USB controlled by' on 'Connected device'",
                detail = "Open USB Preferences: 'Connected device' means your Windows or Mac laptop is the USB host. Tapping 'This device' tries an OTG host swap and fails with 'Could not switch'.",
                shortcutAction = GuideShortcut.OPEN_USB_PREFS
            ),
            GuideStep(
                id = "vivo_4",
                title = "Tap 'USB tethering' under 'Use USB for'",
                detail = "Select USB tethering directly inside USB Preferences, or toggle it in Hotspot & tethering, then return here to see if RNDIS or CDC-NCM turned active.",
                shortcutAction = GuideShortcut.OPEN_TETHER_SETTINGS
            ),
            GuideStep(
                id = "vivo_5",
                title = "If RNDIS stays OFF despite tapping (Android 16 / Carrier bug)",
                detail = "Some OriginOS / Android 16 carrier profiles stall startTethering(). Check for a Vivo System OTA update, or use the optional Shizuku bridge tab (no root) to trigger RNDIS cleanly."
            )
        )

        OemBrand.OPPO_REALME_ONEPLUS -> listOf(
            GuideStep(
                id = "oppo_1",
                title = "Enable Mobile Data and turn off Wi-Fi Hotspot",
                detail = "ColorOS, OxygenOS, and Realme UI may ignore USB tethering if Mobile Data is off or an incompatible hotspot band is locked.",
                shortcutAction = GuideShortcut.OPEN_MOBILE_DATA
            ),
            GuideStep(
                id = "oppo_2",
                title = "Open Connection & Sharing -> USB tethering",
                detail = "Plug in a data-capable cable with the screen unlocked, leave USB mode off MTP, and switch USB tethering ON directly.",
                shortcutAction = GuideShortcut.OPEN_TETHER_SETTINGS
            ),
            GuideStep(
                id = "oppo_3",
                title = "Verify USB Preferences stays on 'Connected device'",
                detail = "Confirm 'USB controlled by' is set to 'Connected device' and 'Use USB for' updates to 'USB tethering'.",
                shortcutAction = GuideShortcut.OPEN_USB_PREFS
            )
        )

        OemBrand.SAMSUNG -> listOf(
            GuideStep(
                id = "sam_1",
                title = "Connect directly to a motherboard or laptop USB port",
                detail = "Avoid unpowered passive USB hubs during RNDIS handshakes. Unlock your Galaxy phone before toggling tethering."
            ),
            GuideStep(
                id = "sam_2",
                title = "Enable USB tethering in Mobile Hotspot and Tethering",
                detail = "Open Tethering settings and turn ON USB tethering. Samsung exposes VID_04E8&PID_6863 (RNDIS).",
                shortcutAction = GuideShortcut.OPEN_TETHER_SETTINGS
            ),
            GuideStep(
                id = "sam_3",
                title = "Check USB Settings if stuck on Transferring files",
                detail = "Tap the Android System USB notification and switch directly to 'USB tethering'.",
                shortcutAction = GuideShortcut.OPEN_USB_PREFS
            )
        )

        OemBrand.XIAOMI -> listOf(
            GuideStep(
                id = "mi_1",
                title = "Avoid MIUI / HyperOS 'Charge only' lock",
                detail = "HyperOS sometimes reverts USB functions when the screen locks. Keep the phone unlocked while toggling USB tethering."
            ),
            GuideStep(
                id = "mi_2",
                title = "Toggle Portable Hotspot -> USB tethering",
                detail = "Switch USB tethering ON from Settings, then verify rndis0 or usb0 appears in TetherLens Diagnose.",
                shortcutAction = GuideShortcut.OPEN_TETHER_SETTINGS
            ),
            GuideStep(
                id = "mi_3",
                title = "Check VPN and Private DNS if internet stalls",
                detail = "Disable always-on VPN on the phone temporarily to confirm tethering traffic flows.",
                shortcutAction = GuideShortcut.OPEN_VPN_SETTINGS
            )
        )

        OemBrand.PIXEL_STOCK -> listOf(
            GuideStep(
                id = "px_1",
                title = "Confirm 'USB controlled by' is 'Connected device'",
                detail = "In Settings -> Connected devices -> USB, keep host control on 'Connected device' and select 'USB tethering' under 'Use USB for'.",
                shortcutAction = GuideShortcut.OPEN_USB_PREFS
            ),
            GuideStep(
                id = "px_2",
                title = "Note CDC-NCM on Pixel and Android 12 to 16",
                detail = "Modern Pixel phones often expose CDC-NCM (usb0) instead of RNDIS (rndis0). If TetherLens shows CDC-NCM active, check the Windows 10 driver step in the Laptop tab.",
                shortcutAction = GuideShortcut.OPEN_TETHER_SETTINGS
            )
        )
    }

    val laptopSteps: List<GuideStep> = listOf(
        GuideStep(
            id = "pc_1",
            title = "Verify TetherLens shows RNDIS or CDC-NCM active first",
            detail = "Windows cannot detect a USB network adapter if the phone is still advertising MTP or Charging only. Confirm Diagnose shows RNDIS or CDC-NCM active before troubleshooting Windows."
        ),
        GuideStep(
            id = "pc_2",
            title = "Windows 10 Build 19045 CDC-NCM driver (yellow '!' in Device Manager)",
            detail = "If your phone uses CDC-NCM and shows an Unknown or CDC NCM device in Device Manager: right-click, choose Update driver, Browse my computer, Let me pick, Network adapters, Microsoft, and select UsbNcm Host Device."
        ),
        GuideStep(
            id = "pc_3",
            title = "Windows RNDIS driver manual bind (if Remote NDIS shows Code 28)",
            detail = "In Device Manager: Update driver -> Browse -> Let me pick -> Network adapters -> Microsoft -> select 'Remote NDIS Compatible Device' or 'USB RNDIS6 Adapter'."
        ),
        GuideStep(
            id = "pc_4",
            title = "Disable USB Selective Suspend and check VPN Network Lock",
            detail = "Power-saving USB Selective Suspend can interrupt mode switches, and desktop VPN kill-switches (such as ExpressVPN Network Lock) can block new USB adapters until paused or refreshed."
        ),
        GuideStep(
            id = "pc_5",
            title = "Run the Windows Companion Script or check macOS Network",
            detail = "On Windows, run Win_Fix_And_Enable_USB_Tethering.bat to auto-start PnP, DsmSvc, and DHCP services, disable Selective Suspend, and bind inbox RNDIS drivers. On macOS, CDC-NCM works natively in System Settings -> Network."
        )
    )

    fun detectDefaultBrand(manufacturer: String): OemBrand {
        val m = manufacturer.lowercase()
        return when {
            m.contains("vivo") || m.contains("iqoo") -> OemBrand.VIVO
            m.contains("oppo") || m.contains("realme") || m.contains("oneplus") -> OemBrand.OPPO_REALME_ONEPLUS
            m.contains("samsung") -> OemBrand.SAMSUNG
            m.contains("xiaomi") || m.contains("redmi") || m.contains("poco") -> OemBrand.XIAOMI
            else -> OemBrand.PIXEL_STOCK
        }
    }
}
