package com.mklhc.core.data.radio

import com.mklhc.core.radio.FakeRadioLink
import com.mklhc.core.radio.RadioMessage
import com.mklhc.core.radio.UsbAccess
import com.mklhc.core.radio.UsbDeviceEntry
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/**
 * [RadiodUsbDeviceSource] over a [FakeRadioLink] that plays radiod's LIST_DEVICES answers.
 *
 * Business logic: an answer is returned as is, a radiod that stays silent gives null after the timeout, a scan that
 * cannot be sent throws, and [UsbDeviceSource.available] is the connection flag it was given.
 */
@OptIn(ExperimentalCoroutinesApi::class) // runTest's virtual time drives the timeout
class RadiodUsbDeviceSourceTest {

    @Test
    fun theDevicesRadiodAnswersAreReturned() = runTest {
        val radio = FakeRadioLink().also { it.deviceListReply = listOf(ENTRY) }
        val source = RadiodUsbDeviceSource(radio, MutableStateFlow(true), scanTimeoutMs = 1_000L)

        assertEquals(listOf(ENTRY), source.listDevices())
        assertEquals(1, radio.sentOfType<RadioMessage.ListDevices>().size)
    }

    @Test
    fun aRadiodThatDoesNotAnswerGivesNull() = runTest {
        val radio = FakeRadioLink()
        val source = RadiodUsbDeviceSource(radio, MutableStateFlow(true), scanTimeoutMs = 1_000L)

        assertNull(source.listDevices())
        assertEquals(1_000L, testScheduler.currentTime, "the configured timeout reached the link")
    }

    @Test
    fun aScanThatCannotBeSentThrows() = runTest {
        val radio = FakeRadioLink().also { it.failure = IllegalStateException("radiod is not connected") }
        val source = RadiodUsbDeviceSource(radio, MutableStateFlow(true), scanTimeoutMs = 1_000L)

        assertFailsWith<IllegalStateException> { source.listDevices() }
    }

    @Test
    fun availableFollowsTheConnection() {
        val connection = MutableStateFlow(false)
        val source = RadiodUsbDeviceSource(FakeRadioLink(), connection)

        assertEquals(false, source.available.value)
        connection.value = true
        assertEquals(true, source.available.value)
    }

    private companion object {
        val ENTRY = UsbDeviceEntry(vid = 0x2357, pid = 0x012D, bus = 1, address = 4, deviceClass = 0, access = UsbAccess.OPENABLE)
    }
}
