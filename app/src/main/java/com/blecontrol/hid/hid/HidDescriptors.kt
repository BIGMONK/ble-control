package com.blecontrol.hid.hid

/**
 * Standard USB/Bluetooth Composite HID Report Descriptor supporting:
 * - Report ID 1: Relative 5-button Mouse + Vertical Wheel + Horizontal AC Pan (5 bytes)
 * - Report ID 2: Boot-compatible 6KRO Keyboard + 5-LED Output Report (8 bytes in, 1 byte out)
 * - Report ID 3: 16-bit Consumer Control for media, volume, brightness, browser/system keys (2 bytes)
 */
object HidDescriptors {
    const val MOUSE_REPORT_ID: Int = 1
    const val KEYBOARD_REPORT_ID: Int = 2
    const val CONSUMER_REPORT_ID: Int = 3

    const val MOUSE_REPORT_SIZE: Int = 5
    const val KEYBOARD_REPORT_SIZE: Int = 8
    const val CONSUMER_REPORT_SIZE: Int = 4

    val HID_REPORT_DESCRIPTOR: ByteArray = byteArrayOf(
        // ============================================================
        // Report ID 1: Mouse (5 buttons + X, Y, Wheel, AC Pan)
        // ============================================================
        0x05.toByte(), 0x01.toByte(),       // Usage Page (Generic Desktop)
        0x09.toByte(), 0x02.toByte(),       // Usage (Mouse)
        0xA1.toByte(), 0x01.toByte(),       // Collection (Application)
        0x85.toByte(), MOUSE_REPORT_ID.toByte(), // Report ID (1)
        0x09.toByte(), 0x01.toByte(),       //   Usage (Pointer)
        0xA1.toByte(), 0x00.toByte(),       //   Collection (Physical)
        0x05.toByte(), 0x09.toByte(),       //     Usage Page (Button)
        0x19.toByte(), 0x01.toByte(),       //     Usage Minimum (Button 1)
        0x29.toByte(), 0x05.toByte(),       //     Usage Maximum (Button 5)
        0x15.toByte(), 0x00.toByte(),       //     Logical Minimum (0)
        0x25.toByte(), 0x01.toByte(),       //     Logical Maximum (1)
        0x95.toByte(), 0x05.toByte(),       //     Report Count (5)
        0x75.toByte(), 0x01.toByte(),       //     Report Size (1)
        0x81.toByte(), 0x02.toByte(),       //     Input (Data, Variable, Absolute)
        0x95.toByte(), 0x01.toByte(),       //     Report Count (1)
        0x75.toByte(), 0x03.toByte(),       //     Report Size (3)
        0x81.toByte(), 0x03.toByte(),       //     Input (Constant) - 3 padding bits
        0x05.toByte(), 0x01.toByte(),       //     Usage Page (Generic Desktop)
        0x09.toByte(), 0x30.toByte(),       //     Usage (X)
        0x09.toByte(), 0x31.toByte(),       //     Usage (Y)
        0x09.toByte(), 0x38.toByte(),       //     Usage (Wheel)
        0x15.toByte(), 0x81.toByte(),       //     Logical Minimum (-127)
        0x25.toByte(), 0x7F.toByte(),       //     Logical Maximum (127)
        0x75.toByte(), 0x08.toByte(),       //     Report Size (8)
        0x95.toByte(), 0x03.toByte(),       //     Report Count (3)
        0x81.toByte(), 0x06.toByte(),       //     Input (Data, Variable, Relative)
        0x05.toByte(), 0x0C.toByte(),       //     Usage Page (Consumer)
        0x0A.toByte(), 0x38.toByte(), 0x02.toByte(), // Usage (AC Pan)
        0x15.toByte(), 0x81.toByte(),       //     Logical Minimum (-127)
        0x25.toByte(), 0x7F.toByte(),       //     Logical Maximum (127)
        0x75.toByte(), 0x08.toByte(),       //     Report Size (8)
        0x95.toByte(), 0x01.toByte(),       //     Report Count (1)
        0x81.toByte(), 0x06.toByte(),       //     Input (Data, Variable, Relative)
        0xC0.toByte(),                      //   End Collection (Physical)
        0xC0.toByte(),                      // End Collection (Application)

        // ============================================================
        // Report ID 2: Keyboard (Modifiers + Reserved + 6 Keycodes + LEDs)
        // ============================================================
        0x05.toByte(), 0x01.toByte(),       // Usage Page (Generic Desktop)
        0x09.toByte(), 0x06.toByte(),       // Usage (Keyboard)
        0xA1.toByte(), 0x01.toByte(),       // Collection (Application)
        0x85.toByte(), KEYBOARD_REPORT_ID.toByte(), // Report ID (2)
        0x05.toByte(), 0x07.toByte(),       //   Usage Page (Keyboard/Keypad)
        0x19.toByte(), 0xE0.toByte(),       //   Usage Minimum (Left Control)
        0x29.toByte(), 0xE7.toByte(),       //   Usage Maximum (Right GUI)
        0x15.toByte(), 0x00.toByte(),       //   Logical Minimum (0)
        0x25.toByte(), 0x01.toByte(),       //   Logical Maximum (1)
        0x75.toByte(), 0x01.toByte(),       //   Report Size (1)
        0x95.toByte(), 0x08.toByte(),       //   Report Count (8)
        0x81.toByte(), 0x02.toByte(),       //   Input (Data, Variable, Absolute)
        0x95.toByte(), 0x01.toByte(),       //   Report Count (1)
        0x75.toByte(), 0x08.toByte(),       //   Report Size (8)
        0x81.toByte(), 0x03.toByte(),       //   Input (Constant) - Reserved byte
        0x95.toByte(), 0x05.toByte(),       //   Report Count (5)
        0x75.toByte(), 0x01.toByte(),       //   Report Size (1)
        0x05.toByte(), 0x08.toByte(),       //   Usage Page (LEDs)
        0x19.toByte(), 0x01.toByte(),       //   Usage Minimum (Num Lock)
        0x29.toByte(), 0x05.toByte(),       //   Usage Maximum (Kana)
        0x91.toByte(), 0x02.toByte(),       //   Output (Data, Variable, Absolute)
        0x95.toByte(), 0x01.toByte(),       //   Report Count (1)
        0x75.toByte(), 0x03.toByte(),       //   Report Size (3)
        0x91.toByte(), 0x03.toByte(),       //   Output (Constant) - LED padding
        0x95.toByte(), 0x06.toByte(),       //   Report Count (6)
        0x75.toByte(), 0x08.toByte(),       //   Report Size (8)
        0x15.toByte(), 0x00.toByte(),       //   Logical Minimum (0)
        0x26.toByte(), 0xFF.toByte(), 0x00.toByte(), // Logical Maximum (255)
        0x05.toByte(), 0x07.toByte(),       //   Usage Page (Keyboard/Keypad)
        0x19.toByte(), 0x00.toByte(),       //   Usage Minimum (0)
        0x2A.toByte(), 0xFF.toByte(), 0x00.toByte(), // Usage Maximum (255)
        0x81.toByte(), 0x00.toByte(),       //   Input (Data, Array)
        0xC0.toByte(),                      // End Collection (Application)

        // ============================================================
        // Report ID 3: Consumer Control (2 simultaneous 16-bit Usages)
        // ============================================================
        0x05.toByte(), 0x0C.toByte(),       // Usage Page (Consumer)
        0x09.toByte(), 0x01.toByte(),       // Usage (Consumer Control)
        0xA1.toByte(), 0x01.toByte(),       // Collection (Application)
        0x85.toByte(), CONSUMER_REPORT_ID.toByte(), // Report ID (3)
        0x15.toByte(), 0x00.toByte(),       //   Logical Minimum (0)
        0x26.toByte(), 0xFF.toByte(), 0x03.toByte(), // Logical Maximum (0x03FF)
        0x19.toByte(), 0x00.toByte(),       //   Usage Minimum (0)
        0x2A.toByte(), 0xFF.toByte(), 0x03.toByte(), // Usage Maximum (0x03FF)
        0x75.toByte(), 0x10.toByte(),       //   Report Size (16)
        0x95.toByte(), 0x02.toByte(),       //   Report Count (2)
        0x81.toByte(), 0x00.toByte(),       //   Input (Data, Array)
        0xC0.toByte()                       // End Collection (Application)
    )

    fun emptyReportFor(reportId: Int): ByteArray? = when (reportId) {
        MOUSE_REPORT_ID -> ByteArray(MOUSE_REPORT_SIZE)
        KEYBOARD_REPORT_ID -> ByteArray(KEYBOARD_REPORT_SIZE)
        CONSUMER_REPORT_ID -> ByteArray(CONSUMER_REPORT_SIZE)
        else -> null
    }
}
