## The USB adapter list comes from a UsbDeviceSource (radiod on desktop, UsbManager on Android); the radiod supervisor is shared

- id: the-usb-adapter-list-comes-from-a-usbdevicesource-radiod-on-20261204-013218
- type: architecture_decision
- status: active
- platform: kmp
- area: data
- date: 2026-12-04
- verified: 2026-12-04

Decision: an app on Android cannot enumerate USB through libusb (no root), so the adapter repository (RadiodUsbAdapterRepository, name kept so its log tag and searches stay) takes a UsbDeviceSource: available (StateFlow, what the overview reports as the helper being connected), listDevices (null = no answer now, keep the previous list; throws when it cannot ask), and scanTimeoutMs only so the repository's did-not-answer warning keeps printing timeoutMs. Desktop passes RadiodUsbDeviceSource(link, link.connected) (LIST_DEVICES, unchanged behaviour); Android will pass AndroidUsbDeviceSource(context, radiodConnected): UsbManager.deviceList on Dispatchers.IO, mapped by the pure usbDeviceEntryFromAndroid (hubs, class 9, left out like radiod; bus and address from /dev/bus/usb/BBB/AAA, 0/0 when unparseable or above 255; no vendor-specific interface = NOT_PROBED, else OPENABLE with permission or ACCESS_DENIED), hasPermission asked only for vendor-specific devices; requestPermission(vid, pid) uses an explicit broadcast intent (action com.mklhc.USB_PERMISSION, FLAG_MUTABLE from Android 12, request code 0), returns early when already granted, and opens one system dialog per call, so it is called once per user action; no receivers: the 2 s rescan sees the grant. The scan-could-not-be-sent path now logs at error with the throwable. RadiodSupervisor, RestartBackoff, RadiodConfig and ProcessRadiodLauncher moved to jvmSharedMain (tests to jvmSharedTest, now also run by testDebugUnitTest); the start log prints the java.lang.Process instead of pid(), absent on Android at minSdk 26. Status: unit tests and gate green on 2026-12-04; AndroidUsbDeviceSource only compiled, not run on a phone yet.

### Files
- core/data/src/commonMain/kotlin/com/mklhc/core/data/radio/UsbDeviceSource.kt
- core/data/src/commonMain/kotlin/com/mklhc/core/data/radio/RadiodUsbDeviceSource.kt
- core/data/src/commonMain/kotlin/com/mklhc/core/data/radio/AndroidUsbDeviceMapping.kt
- core/data/src/androidMain/kotlin/com/mklhc/core/data/radio/AndroidUsbDeviceSource.kt
- core/data/src/commonMain/kotlin/com/mklhc/core/data/radio/RadiodUsbAdapterRepository.kt
- core/radio/src/jvmSharedMain/kotlin/com/mklhc/core/radio/RadiodSupervisor.kt
