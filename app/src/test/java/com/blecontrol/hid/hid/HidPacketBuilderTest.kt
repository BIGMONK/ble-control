package com.blecontrol.hid.hid

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HidPacketBuilderTest {

    @Test
    fun emptyReportsMatchDescriptorPayloadSizes() {
        assertEquals(5, HidDescriptors.emptyReportFor(HidDescriptors.MOUSE_REPORT_ID)?.size)
        assertEquals(8, HidDescriptors.emptyReportFor(HidDescriptors.KEYBOARD_REPORT_ID)?.size)
        assertEquals(4, HidDescriptors.emptyReportFor(HidDescriptors.CONSUMER_REPORT_ID)?.size)
        assertNull(HidDescriptors.emptyReportFor(99))
    }

    @Test
    fun splitMouseMovementChunksLargeDeltasWithoutOverflow() {
        val packets = HidPacketBuilder.splitMouseMovement(
            buttons = HidKeyCodes.MOUSE_LEFT,
            totalDx = 300,
            totalDy = -260,
            totalWheel = 2,
            totalPan = -1
        )
        assertEquals(3, packets.size)

        var sumDx = 0
        var sumDy = 0
        var sumWheel = 0
        var sumPan = 0
        for (pkt in packets) {
            assertEquals(5, pkt.size)
            assertEquals(HidKeyCodes.MOUSE_LEFT, pkt[0].toInt() and 0xFF)
            val dx = pkt[1].toInt()
            val dy = pkt[2].toInt()
            val wheel = pkt[3].toInt()
            val pan = pkt[4].toInt()
            assertTrue(dx in -127..127)
            assertTrue(dy in -127..127)
            sumDx += dx
            sumDy += dy
            sumWheel += wheel
            sumPan += pan
        }
        assertEquals(300, sumDx)
        assertEquals(-260, sumDy)
        assertEquals(2, sumWheel)
        assertEquals(-1, sumPan)
    }

    @Test
    fun keyboardReportLimitsToSixDistinctKeyCodes() {
        val keys = listOf(
            HidKeyCodes.KEY_A,
            HidKeyCodes.KEY_A, // duplicate
            HidKeyCodes.KEY_B,
            HidKeyCodes.KEY_C,
            HidKeyCodes.KEY_D,
            HidKeyCodes.KEY_E,
            HidKeyCodes.KEY_F,
            HidKeyCodes.KEY_G // 7th distinct key should be dropped
        )
        val report = HidPacketBuilder.buildKeyboardReport(
            modifiers = HidKeyCodes.MOD_LEFT_CTRL or HidKeyCodes.MOD_LEFT_SHIFT,
            keyCodes = keys
        )
        assertArrayEquals(
            byteArrayOf(
                0x03,
                0x00,
                HidKeyCodes.KEY_A.toByte(),
                HidKeyCodes.KEY_B.toByte(),
                HidKeyCodes.KEY_C.toByte(),
                HidKeyCodes.KEY_D.toByte(),
                HidKeyCodes.KEY_E.toByte(),
                HidKeyCodes.KEY_F.toByte()
            ),
            report
        )
    }

    @Test
    fun consumerReportEncodesLittleEndianSixteenBitUsages() {
        val single = HidPacketBuilder.buildConsumerReport(HidKeyCodes.CONSUMER_AC_HOME) // 0x0223
        assertArrayEquals(byteArrayOf(0x23, 0x02, 0x00, 0x00), single)

        val chord = HidPacketBuilder.buildConsumerReport(
            HidKeyCodes.CONSUMER_POWER,
            HidKeyCodes.CONSUMER_VOLUME_DOWN
        )
        assertArrayEquals(byteArrayOf(0x30, 0x00, 0xEA.toByte(), 0x00), chord)
    }

    @Test
    fun asciiMapperHandlesUpperLowerSymbolsAndSkipsNonAscii() {
        val strokes = AsciiToHidMapper.mapText("Ab1!中\n")
        assertEquals(5, strokes.size)
        assertEquals(HidKeyStroke(HidKeyCodes.KEY_A, HidKeyCodes.MOD_LEFT_SHIFT), strokes[0])
        assertEquals(HidKeyStroke(HidKeyCodes.KEY_B, HidKeyCodes.MOD_NONE), strokes[1])
        assertEquals(HidKeyStroke(HidKeyCodes.KEY_1, HidKeyCodes.MOD_NONE), strokes[2])
        assertEquals(HidKeyStroke(HidKeyCodes.KEY_1, HidKeyCodes.MOD_LEFT_SHIFT), strokes[3])
        assertEquals(HidKeyStroke(HidKeyCodes.KEY_ENTER, HidKeyCodes.MOD_NONE), strokes[4])
    }

    @Test
    fun resolveShortcutAdaptsModifiersPerHostOs() {
        val winCopy = HidPacketBuilder.resolveShortcut(SystemShortcut.COPY, HostOs.WINDOWS)
        val macCopy = HidPacketBuilder.resolveShortcut(SystemShortcut.COPY, HostOs.MACOS)

        assertEquals(ShortcutAction.Key(HidKeyCodes.KEY_C, HidKeyCodes.MOD_LEFT_CTRL), winCopy)
        assertEquals(ShortcutAction.Key(HidKeyCodes.KEY_C, HidKeyCodes.MOD_LEFT_GUI), macCopy)
    }

    @Test
    fun androidSystemShortcutsUseUnifiedConsumerControlCodes() {
        assertEquals(
            ShortcutAction.Consumer(HidKeyCodes.CONSUMER_POWER, 150L),
            HidPacketBuilder.resolveShortcut(SystemShortcut.LOCK_SCREEN, HostOs.ANDROID)
        )
        assertEquals(
            ShortcutAction.Consumer(HidKeyCodes.CONSUMER_SNAPSHOT, 80L),
            HidPacketBuilder.resolveShortcut(SystemShortcut.SCREENSHOT, HostOs.ANDROID)
        )
        assertEquals(
            ShortcutAction.Consumer(HidKeyCodes.CONSUMER_AC_ALL_WINDOWS, 80L),
            HidPacketBuilder.resolveShortcut(SystemShortcut.TASK_VIEW, HostOs.ANDROID)
        )
        assertEquals(
            ShortcutAction.Consumer(HidKeyCodes.CONSUMER_AC_HOME),
            HidPacketBuilder.resolveShortcut(SystemShortcut.DESKTOP, HostOs.ANDROID)
        )
    }
}
