package com.mklhc.core.data.radio

import com.mklhc.core.radio.UsbAccess
import com.mklhc.core.radio.UsbDeviceEntry

private val ANDROID_DEVICE_NAME = Regex("""^/dev/bus/usb/(\d{1,3})/(\d{1,3})$""")

private const val USB_CLASS_HUB = 9
private const val MAX_U8 = 255

/**
 * Turns what Android's `UsbDevice` reports into the [UsbDeviceEntry] radiod would have listed for it, so the adapter
 * repository chooses among the same kind of entries on a phone as on the desktop.
 *
 * Business logic:
 * - A hub ([deviceClass] 9) gives null: radiod leaves hubs out too.
 * - The bus and the address come from Android's [deviceName], `/dev/bus/usb/001/007` (bus 1, address 7). A name that
 *   does not have that shape, or whose numbers do not fit a byte, gives 0 and 0: the pair only identifies the device
 *   on screen and in the logs, so it never fails a scan.
 * - The access: without a vendor-specific interface the device is [UsbAccess.NOT_PROBED] (as radiod lists it, no Wi-Fi
 *   adapter the driver knows looks like that); with one, [UsbAccess.OPENABLE] when the user granted the permission and
 *   [UsbAccess.ACCESS_DENIED] when not.
 *
 * @param vid the vendor id.
 * @param pid the product id.
 * @param deviceName Android's `UsbDevice.getDeviceName()`.
 * @param deviceClass the device's `bDeviceClass`.
 * @param hasVendorSpecificInterface whether any interface of the device is of the vendor-specific class.
 * @param hasPermission whether the app holds the permission to open the device.
 * @return the entry, or null for a hub.
 */
fun usbDeviceEntryFromAndroid(
    vid: Int,
    pid: Int,
    deviceName: String,
    deviceClass: Int,
    hasVendorSpecificInterface: Boolean,
    hasPermission: Boolean,
): UsbDeviceEntry? {
    if (deviceClass == USB_CLASS_HUB) return null
    val (bus, address) = busAndAddressOfAndroidDeviceName(deviceName)
    val access = when {
        !hasVendorSpecificInterface -> UsbAccess.NOT_PROBED
        hasPermission -> UsbAccess.OPENABLE
        else -> UsbAccess.ACCESS_DENIED
    }
    return UsbDeviceEntry(vid = vid, pid = pid, bus = bus, address = address, deviceClass = deviceClass, access = access)
}

/** The bus and address in Android's [deviceName], or 0 and 0 when it does not parse or a number does not fit a byte. */
private fun busAndAddressOfAndroidDeviceName(deviceName: String): Pair<Int, Int> {
    val match = ANDROID_DEVICE_NAME.matchEntire(deviceName) ?: return 0 to 0
    val bus = match.groupValues[1].toInt()
    val address = match.groupValues[2].toInt()
    return if (bus > MAX_U8 || address > MAX_U8) 0 to 0 else bus to address
}
