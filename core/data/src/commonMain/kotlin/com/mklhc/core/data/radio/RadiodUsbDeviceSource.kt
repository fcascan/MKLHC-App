package com.mklhc.core.data.radio

import com.mklhc.core.radio.RadioLink
import com.mklhc.core.radio.UsbDeviceEntry
import com.mklhc.core.radio.requestDeviceList
import kotlinx.coroutines.flow.StateFlow

/**
 * The [UsbDeviceSource] of the desktop: the devices are radiod's LIST_DEVICES answer.
 *
 * Business logic: [listDevices] sends one request and waits [scanTimeoutMs] for the DEVICE_LIST that echoes it; a
 * silent radiod gives null, and a request that cannot be sent (the link is down) throws what the link threw.
 * [available] is the connection flag it was given (on desktop `DesktopRadioLink.connected`).
 *
 * @param link the link to radiod.
 * @param connected whether radiod is connected.
 * @param scanTimeoutMs how long a scan waits for radiod's DEVICE_LIST.
 */
class RadiodUsbDeviceSource(
    private val link: RadioLink,
    connected: StateFlow<Boolean>,
    override val scanTimeoutMs: Long = DEFAULT_SCAN_TIMEOUT_MS,
) : UsbDeviceSource {

    override val available: StateFlow<Boolean> = connected

    override suspend fun listDevices(): List<UsbDeviceEntry>? = link.requestDeviceList(scanTimeoutMs)

    companion object {
        /** How long a scan waits for radiod's DEVICE_LIST by default. */
        const val DEFAULT_SCAN_TIMEOUT_MS = 3_000L
    }
}
