package com.mklhc.core.data.radio

import com.mklhc.core.radio.UsbAccess
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * [usbDeviceEntryFromAndroid]: how an Android `UsbDevice` becomes the [com.mklhc.core.radio.UsbDeviceEntry] radiod
 * would have listed.
 *
 * Business logic: hubs are left out, the bus and address come from the device name, and the access is NOT_PROBED
 * without a vendor-specific interface, otherwise OPENABLE with the user's permission and ACCESS_DENIED without it.
 */
class AndroidUsbDeviceMappingTest {

    @Test
    fun aHubIsLeftOut() {
        assertNull(map(deviceClass = 9))
    }

    @Test
    fun theBusAndAddressComeFromTheDeviceName() {
        val entry = map(deviceName = "/dev/bus/usb/001/007")!!

        assertEquals(1, entry.bus)
        assertEquals(7, entry.address)
    }

    @Test
    fun theIdsAndTheClassAreCarriedOver() {
        val entry = map(vid = 0x2357, pid = 0x012D, deviceClass = 0)!!

        assertEquals(0x2357, entry.vid)
        assertEquals(0x012D, entry.pid)
        assertEquals(0, entry.deviceClass)
    }

    @Test
    fun aNameThatDoesNotParseGivesZeroAndZero() {
        for (name in listOf("", "usb0", "/dev/bus/usb/abc/def", "/dev/bus/usb/001", "/dev/bus/usb/001/007/009", "/dev/bus/usb/-1/-2")) {
            val entry = map(deviceName = name)!!
            assertEquals(0, entry.bus, name)
            assertEquals(0, entry.address, name)
        }
    }

    @Test
    fun anOutOfRangeBusOrAddressGivesZeroAndZeroInsteadOfFailing() {
        val entry = map(deviceName = "/dev/bus/usb/999/300")!!

        assertEquals(0, entry.bus)
        assertEquals(0, entry.address)
    }

    @Test
    fun theLargestBusAndAddressThatFitAByteAreKeptAndOneMoreGivesZeroAndZero() {
        val largest = map(deviceName = "/dev/bus/usb/255/255")!!
        assertEquals(255, largest.bus)
        assertEquals(255, largest.address)

        val tooLarge = map(deviceName = "/dev/bus/usb/001/256")!!
        assertEquals(0, tooLarge.bus)
        assertEquals(0, tooLarge.address)
    }

    @Test
    fun noVendorSpecificInterfaceIsNotProbedWhateverThePermission() {
        assertEquals(UsbAccess.NOT_PROBED, map(hasVendorSpecificInterface = false, hasPermission = true)!!.access)
        assertEquals(UsbAccess.NOT_PROBED, map(hasVendorSpecificInterface = false, hasPermission = false)!!.access)
    }

    @Test
    fun aVendorSpecificInterfaceWithPermissionIsOpenable() {
        assertEquals(UsbAccess.OPENABLE, map(hasVendorSpecificInterface = true, hasPermission = true)!!.access)
    }

    @Test
    fun aVendorSpecificInterfaceWithoutPermissionIsAccessDenied() {
        assertEquals(UsbAccess.ACCESS_DENIED, map(hasVendorSpecificInterface = true, hasPermission = false)!!.access)
    }

    private fun map(
        vid: Int = 0x2357,
        pid: Int = 0x012D,
        deviceName: String = "/dev/bus/usb/001/004",
        deviceClass: Int = 0,
        hasVendorSpecificInterface: Boolean = true,
        hasPermission: Boolean = true,
    ) = usbDeviceEntryFromAndroid(vid, pid, deviceName, deviceClass, hasVendorSpecificInterface, hasPermission)
}
