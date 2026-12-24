package dev.biraj.tetherlens

import dev.biraj.tetherlens.core.UsbTetherAnalyzer
import dev.biraj.tetherlens.model.FaultOwner
import dev.biraj.tetherlens.model.GuideContent
import dev.biraj.tetherlens.model.OemBrand
import dev.biraj.tetherlens.model.TetheringInterfaceInfo
import dev.biraj.tetherlens.model.UpstreamSnapshot
import dev.biraj.tetherlens.model.UsbStateSnapshot
import dev.biraj.tetherlens.model.VerdictCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UsbTetherAnalyzerTest {

    @Test
    fun `disconnected usb reports NO_USB`() {
        val verdict = UsbTetherAnalyzer.analyze(
            usb = UsbStateSnapshot(connected = false),
            interfaces = emptyList(),
            upstream = UpstreamSnapshot(hasCellular = true, isValidated = true),
            userMarkedTetherAttempt = false
        )
        assertEquals(VerdictCode.NO_USB, verdict.code)
        assertEquals(FaultOwner.WAITING, verdict.faultOwner)
        assertFalse(verdict.canOfferShizukuFix)
    }

    @Test
    fun `connected unconfigured usb reports USB_NOT_CONFIGURED`() {
        val verdict = UsbTetherAnalyzer.analyze(
            usb = UsbStateSnapshot(connected = true, configured = false),
            interfaces = emptyList(),
            upstream = UpstreamSnapshot(hasCellular = true),
            userMarkedTetherAttempt = false
        )
        assertEquals(VerdictCode.USB_NOT_CONFIGURED, verdict.code)
        assertEquals(FaultOwner.CABLE_OR_PORT, verdict.faultOwner)
    }

    @Test
    fun `mtp while user attempted tethering attributes fault to PHONE_OS and offers Shizuku`() {
        val verdict = UsbTetherAnalyzer.analyze(
            usb = UsbStateSnapshot(connected = true, configured = true, mtp = true),
            interfaces = emptyList(),
            upstream = UpstreamSnapshot(hasCellular = true, isValidated = true),
            userMarkedTetherAttempt = true
        )
        assertEquals(VerdictCode.GADGET_STUCK_MTP, verdict.code)
        assertEquals(FaultOwner.PHONE_OS, verdict.faultOwner)
        assertTrue(verdict.canOfferShizukuFix)
        assertTrue(verdict.summary.contains("not a laptop driver bug", ignoreCase = true))
    }

    @Test
    fun `charging only while configured reports GADGET_STUCK_CHARGING`() {
        val verdict = UsbTetherAnalyzer.analyze(
            usb = UsbStateSnapshot(connected = true, configured = true),
            interfaces = emptyList(),
            upstream = UpstreamSnapshot(hasCellular = true),
            userMarkedTetherAttempt = true
        )
        assertEquals(VerdictCode.GADGET_STUCK_CHARGING, verdict.code)
        assertEquals(FaultOwner.PHONE_OS, verdict.faultOwner)
        assertTrue(verdict.canOfferShizukuFix)
    }

    @Test
    fun `rndis active with cellular and rndis0 up reports TETHER_ACTIVE`() {
        val verdict = UsbTetherAnalyzer.analyze(
            usb = UsbStateSnapshot(connected = true, configured = true, rndis = true),
            interfaces = listOf(TetheringInterfaceInfo("rndis0", isUp = true, mtu = 1500, ipv4Address = "10.205.99.119", ipv6Address = null)),
            upstream = UpstreamSnapshot(hasCellular = true, isValidated = true),
            userMarkedTetherAttempt = true
        )
        assertEquals(VerdictCode.TETHER_ACTIVE, verdict.code)
        assertEquals(FaultOwner.NONE, verdict.faultOwner)
        assertTrue(verdict.headline.contains("RNDIS"))
    }

    @Test
    fun `ncm active without cellular or wifi reports NO_UPSTREAM`() {
        val verdict = UsbTetherAnalyzer.analyze(
            usb = UsbStateSnapshot(connected = true, configured = true, ncm = true),
            interfaces = listOf(TetheringInterfaceInfo("usb0", isUp = true, mtu = 1500, ipv4Address = "192.168.42.129", ipv6Address = null)),
            upstream = UpstreamSnapshot(hasCellular = false, hasWifi = false),
            userMarkedTetherAttempt = false
        )
        assertEquals(VerdictCode.NO_UPSTREAM, verdict.code)
        assertEquals(FaultOwner.UPSTREAM_OR_VPN, verdict.faultOwner)
    }

    @Test
    fun `rndis active with phone VPN warns about VPN_CONFLICT`() {
        val verdict = UsbTetherAnalyzer.analyze(
            usb = UsbStateSnapshot(connected = true, configured = true, rndis = true),
            interfaces = listOf(TetheringInterfaceInfo("rndis0", isUp = true, mtu = 1500, ipv4Address = "192.168.42.129", ipv6Address = null)),
            upstream = UpstreamSnapshot(hasCellular = true, isVpnActive = true),
            userMarkedTetherAttempt = false
        )
        assertEquals(VerdictCode.VPN_CONFLICT, verdict.code)
        assertEquals(FaultOwner.UPSTREAM_OR_VPN, verdict.faultOwner)
    }

    @Test
    fun `oem brand auto detection maps vivo and samsung cleanly`() {
        assertEquals(OemBrand.VIVO, GuideContent.detectDefaultBrand("vivo"))
        assertEquals(OemBrand.SAMSUNG, GuideContent.detectDefaultBrand("samsung"))
        assertEquals(OemBrand.OPPO_REALME_ONEPLUS, GuideContent.detectDefaultBrand("OnePlus"))
        assertEquals(OemBrand.PIXEL_STOCK, GuideContent.detectDefaultBrand("Google"))
    }
}
