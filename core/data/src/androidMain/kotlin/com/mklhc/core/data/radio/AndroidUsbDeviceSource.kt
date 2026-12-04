package com.mklhc.core.data.radio

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import co.touchlab.kermit.Logger
import com.mklhc.core.radio.UsbDeviceEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

/**
 * The [UsbDeviceSource] of a phone: the devices are the ones Android's [UsbManager] lists, since an app may not scan
 * the bus itself.
 *
 * Business logic: [listDevices] maps each [UsbDevice] with [usbDeviceEntryFromAndroid], so a device with a
 * vendor-specific interface is OPENABLE once the user granted the permission and ACCESS_DENIED before; it never
 * returns null, because the manager answers at once. The manager's calls are blocking binder calls, so they run on
 * [Dispatchers.IO], and the permission is only asked for devices with a vendor-specific interface (hubs, mice and
 * keyboards cost no binder call). There are no attach or detach receivers: the repository rescans every couple of
 * seconds, which is how a plugged-in adapter and a granted permission show up. [requestPermission] only asks; its
 * outcome is seen by the next scan.
 *
 * @param context any context of the app.
 * @param available whether asking makes sense (the Android runtime gives radiod's connection, so "helper connected"
 * keeps its meaning).
 * @param log the logger; injectable so tests can assert what is logged.
 */
class AndroidUsbDeviceSource(
    context: Context,
    override val available: StateFlow<Boolean>,
    private val log: Logger = Logger.withTag(TAG),
) : UsbDeviceSource {

    private val appContext: Context = context.applicationContext ?: context
    private val usbManager: UsbManager = appContext.getSystemService(Context.USB_SERVICE) as UsbManager

    override suspend fun listDevices(): List<UsbDeviceEntry> = withContext(Dispatchers.IO) {
        usbManager.deviceList.values.mapNotNull { device ->
            val vendorSpecific = device.hasVendorSpecificInterface()
            usbDeviceEntryFromAndroid(
                vid = device.vendorId,
                pid = device.productId,
                deviceName = device.deviceName,
                deviceClass = device.deviceClass,
                hasVendorSpecificInterface = vendorSpecific,
                hasPermission = vendorSpecific && usbManager.hasPermission(device),
            )
        }
    }

    /**
     * Asks the user for the permission to open the device [vid]:[pid]; the answer is not delivered here, the next scan
     * sees it through [UsbManager.hasPermission]. Each call that asks opens a system dialog, so call it once per user
     * action. Does nothing but log when the device already has the permission, and logs a warning when no such device
     * is attached.
     */
    fun requestPermission(vid: Int, pid: Int) {
        val device = usbManager.deviceList.values.firstOrNull { it.vendorId == vid && it.productId == pid }
        if (device == null) {
            log.w { "requestPermission(): no attached device to ask the permission for -> vid=$vid pid=$pid" }
            return
        }
        if (usbManager.hasPermission(device)) {
            log.i { "requestPermission(): the permission is already granted, nothing to ask -> vid=$vid pid=$pid" }
            return
        }
        // Explicit broadcast (package set). Android 12+ requires the mutable flag so UsbManager can fill the extras;
        // before it a PendingIntent is mutable by default.
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        val intent = Intent(ACTION_USB_PERMISSION).setPackage(appContext.packageName)
        val pendingIntent = PendingIntent.getBroadcast(appContext, 0, intent, flags)
        usbManager.requestPermission(device, pendingIntent)
        log.i { "requestPermission(): the USB permission was requested -> vid=$vid pid=$pid" }
    }

    private fun UsbDevice.hasVendorSpecificInterface(): Boolean =
        (0 until interfaceCount).any { getInterface(it).interfaceClass == UsbConstants.USB_CLASS_VENDOR_SPEC }

    private companion object {
        const val TAG = "AndroidUsbDeviceSource"
        const val ACTION_USB_PERMISSION = "com.mklhc.USB_PERMISSION"
    }
}
