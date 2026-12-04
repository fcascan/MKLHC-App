package com.mklhc.core.data.radio

import com.mklhc.core.radio.UsbDeviceEntry
import kotlinx.coroutines.flow.StateFlow

/**
 * Where the USB devices the adapter repository chooses from come from: radiod's libusb scan on the desktop, Android's
 * UsbManager on a phone (an app may not scan the bus there).
 *
 * Business logic: [listDevices] returns null when the source cannot answer now (radiod did not answer in time), which
 * the repository treats as "keep the previous list"; it throws when the request cannot be made at all. [available]
 * says whether asking makes sense (radiod connected), and is what the overview reports as the helper being connected.
 */
interface UsbDeviceSource {
    /** Whether the source can be asked now; the repository scans only while it is true. */
    val available: StateFlow<Boolean>

    /** How long [listDevices] waits for an answer before giving null, for the log; null when it never waits. */
    val scanTimeoutMs: Long? get() = null

    /** The devices present now, or null when the source did not answer; throws when the request cannot be made. */
    suspend fun listDevices(): List<UsbDeviceEntry>?
}
