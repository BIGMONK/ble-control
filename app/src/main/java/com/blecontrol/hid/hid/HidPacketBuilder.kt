package com.blecontrol.hid.hid

import kotlin.math.abs
import kotlin.math.max

enum class HostOs(val displayName: String) {
    WINDOWS("Windows"),
    MACOS("macOS"),
    ANDROID("Android"),
    IPADOS("iPadOS / iOS")
}

enum class SystemShortcut(val label: String) {
    COPY("复制"),
    PASTE("粘贴"),
    CUT("剪切"),
    UNDO("撤销"),
    REDO("重做"),
    SELECT_ALL("全选"),
    SAVE("保存"),
    FIND("查找"),
    TASK_VIEW("多任务"),
    DESKTOP("桌面"),
    APP_SWITCH("切换窗口"),
    LOCK_SCREEN("锁屏"),
    SCREENSHOT("截图"),
    WORKSPACE_LEFT("左工作区"),
    WORKSPACE_RIGHT("右工作区"),
    ZOOM_IN("放大"),
    ZOOM_OUT("缩小"),
    BROWSER_BACK("后退"),
    BROWSER_FORWARD("前进")
}

object HidPacketBuilder {

    fun buildMouseReport(
        buttons: Int,
        dx: Int,
        dy: Int,
        wheel: Int = 0,
        pan: Int = 0
    ): ByteArray = byteArrayOf(
        (buttons and 0x1F).toByte(),
        dx.coerceIn(-127, 127).toByte(),
        dy.coerceIn(-127, 127).toByte(),
        wheel.coerceIn(-127, 127).toByte(),
        pan.coerceIn(-127, 127).toByte()
    )

    /**
     * Splits large relative mouse/scroll deltas into sequential 8-bit HID packets [-127, 127]
     * so rapid trackpad or air-mouse motion never clips or wraps.
     */
    fun splitMouseMovement(
        buttons: Int,
        totalDx: Int,
        totalDy: Int,
        totalWheel: Int = 0,
        totalPan: Int = 0
    ): List<ByteArray> {
        val maxAbs = max(
            max(abs(totalDx), abs(totalDy)),
            max(abs(totalWheel), abs(totalPan))
        )
        if (maxAbs == 0) {
            return listOf(buildMouseReport(buttons, 0, 0, 0, 0))
        }

        val packets = mutableListOf<ByteArray>()
        var remX = totalDx
        var remY = totalDy
        var remW = totalWheel
        var remP = totalPan

        while (remX != 0 || remY != 0 || remW != 0 || remP != 0) {
            val stepX = remX.coerceIn(-127, 127)
            val stepY = remY.coerceIn(-127, 127)
            val stepW = remW.coerceIn(-127, 127)
            val stepP = remP.coerceIn(-127, 127)
            packets += buildMouseReport(buttons, stepX, stepY, stepW, stepP)
            remX -= stepX
            remY -= stepY
            remW -= stepW
            remP -= stepP
        }
        return packets
    }

    fun buildKeyboardReport(
        modifiers: Int,
        keyCodes: Collection<Int> = emptyList()
    ): ByteArray {
        val report = ByteArray(HidDescriptors.KEYBOARD_REPORT_SIZE)
        report[0] = (modifiers and 0xFF).toByte()
        report[1] = 0x00
        val distinctKeys = keyCodes.filter { it in 1..255 }.distinct().take(6)
        distinctKeys.forEachIndexed { index, code ->
            report[2 + index] = code.toByte()
        }
        return report
    }

    fun buildConsumerReport(usage: Int, secondaryUsage: Int = 0): ByteArray = byteArrayOf(
        (usage and 0xFF).toByte(),
        ((usage shr 8) and 0xFF).toByte(),
        (secondaryUsage and 0xFF).toByte(),
        ((secondaryUsage shr 8) and 0xFF).toByte()
    )

    fun resolveShortcut(shortcut: SystemShortcut, hostOs: HostOs): ShortcutAction {
        val primaryMod = when (hostOs) {
            HostOs.MACOS, HostOs.IPADOS -> HidKeyCodes.MOD_LEFT_GUI
            HostOs.WINDOWS, HostOs.ANDROID -> HidKeyCodes.MOD_LEFT_CTRL
        }

        return when (shortcut) {
            SystemShortcut.COPY -> ShortcutAction.Key(HidKeyCodes.KEY_C, primaryMod)
            SystemShortcut.PASTE -> ShortcutAction.Key(HidKeyCodes.KEY_V, primaryMod)
            SystemShortcut.CUT -> ShortcutAction.Key(HidKeyCodes.KEY_X, primaryMod)
            SystemShortcut.UNDO -> ShortcutAction.Key(HidKeyCodes.KEY_Z, primaryMod)
            SystemShortcut.REDO -> when (hostOs) {
                HostOs.MACOS, HostOs.IPADOS -> ShortcutAction.Key(
                    HidKeyCodes.KEY_Z,
                    HidKeyCodes.MOD_LEFT_GUI or HidKeyCodes.MOD_LEFT_SHIFT
                )
                HostOs.WINDOWS, HostOs.ANDROID -> ShortcutAction.Key(
                    HidKeyCodes.KEY_Y,
                    HidKeyCodes.MOD_LEFT_CTRL
                )
            }
            SystemShortcut.SELECT_ALL -> ShortcutAction.Key(HidKeyCodes.KEY_A, primaryMod)
            SystemShortcut.SAVE -> ShortcutAction.Key(HidKeyCodes.KEY_S, primaryMod)
            SystemShortcut.FIND -> ShortcutAction.Key(HidKeyCodes.KEY_F, primaryMod)
            SystemShortcut.TASK_VIEW -> when (hostOs) {
                HostOs.WINDOWS -> ShortcutAction.Key(HidKeyCodes.KEY_TAB, HidKeyCodes.MOD_LEFT_GUI)
                HostOs.MACOS -> ShortcutAction.Key(HidKeyCodes.KEY_UP, HidKeyCodes.MOD_LEFT_CTRL)
                HostOs.IPADOS -> ShortcutAction.Key(HidKeyCodes.KEY_H, HidKeyCodes.MOD_LEFT_GUI)
                HostOs.ANDROID -> ShortcutAction.Consumer(
                    HidKeyCodes.CONSUMER_AC_ALL_WINDOWS,
                    holdMs = 80L
                )
            }
            SystemShortcut.DESKTOP -> when (hostOs) {
                HostOs.WINDOWS -> ShortcutAction.Key(HidKeyCodes.KEY_D, HidKeyCodes.MOD_LEFT_GUI)
                HostOs.MACOS -> ShortcutAction.Key(HidKeyCodes.KEY_F11)
                HostOs.IPADOS -> ShortcutAction.Key(HidKeyCodes.KEY_H, HidKeyCodes.MOD_LEFT_GUI)
                HostOs.ANDROID -> ShortcutAction.Consumer(HidKeyCodes.CONSUMER_AC_HOME)
            }
            SystemShortcut.APP_SWITCH -> when (hostOs) {
                HostOs.MACOS, HostOs.IPADOS -> ShortcutAction.Key(
                    HidKeyCodes.KEY_TAB,
                    HidKeyCodes.MOD_LEFT_GUI
                )
                HostOs.WINDOWS -> ShortcutAction.Key(
                    HidKeyCodes.KEY_TAB,
                    HidKeyCodes.MOD_LEFT_ALT
                )
                HostOs.ANDROID -> ShortcutAction.Consumer(
                    HidKeyCodes.CONSUMER_AC_ALL_WINDOWS,
                    holdMs = 80L
                )
            }
            SystemShortcut.LOCK_SCREEN -> when (hostOs) {
                HostOs.WINDOWS -> ShortcutAction.Key(HidKeyCodes.KEY_L, HidKeyCodes.MOD_LEFT_GUI)
                HostOs.MACOS -> ShortcutAction.Key(
                    HidKeyCodes.KEY_Q,
                    HidKeyCodes.MOD_LEFT_CTRL or HidKeyCodes.MOD_LEFT_GUI
                )
                HostOs.IPADOS -> ShortcutAction.Key(
                    HidKeyCodes.KEY_Q,
                    HidKeyCodes.MOD_LEFT_CTRL or HidKeyCodes.MOD_LEFT_GUI
                )
                HostOs.ANDROID -> ShortcutAction.Consumer(
                    HidKeyCodes.CONSUMER_POWER,
                    holdMs = 150L
                )
            }
            SystemShortcut.SCREENSHOT -> when (hostOs) {
                HostOs.WINDOWS -> ShortcutAction.Key(
                    HidKeyCodes.KEY_S,
                    HidKeyCodes.MOD_LEFT_GUI or HidKeyCodes.MOD_LEFT_SHIFT
                )
                HostOs.MACOS, HostOs.IPADOS -> ShortcutAction.Key(
                    HidKeyCodes.KEY_4,
                    HidKeyCodes.MOD_LEFT_GUI or HidKeyCodes.MOD_LEFT_SHIFT
                )
                HostOs.ANDROID -> ShortcutAction.Consumer(
                    HidKeyCodes.CONSUMER_SNAPSHOT,
                    holdMs = 80L
                )
            }
            SystemShortcut.WORKSPACE_LEFT -> when (hostOs) {
                HostOs.WINDOWS -> ShortcutAction.Key(
                    HidKeyCodes.KEY_LEFT,
                    HidKeyCodes.MOD_LEFT_CTRL or HidKeyCodes.MOD_LEFT_GUI
                )
                HostOs.MACOS -> ShortcutAction.Key(HidKeyCodes.KEY_LEFT, HidKeyCodes.MOD_LEFT_CTRL)
                HostOs.IPADOS, HostOs.ANDROID -> ShortcutAction.Key(
                    HidKeyCodes.KEY_LEFT,
                    HidKeyCodes.MOD_LEFT_GUI
                )
            }
            SystemShortcut.WORKSPACE_RIGHT -> when (hostOs) {
                HostOs.WINDOWS -> ShortcutAction.Key(
                    HidKeyCodes.KEY_RIGHT,
                    HidKeyCodes.MOD_LEFT_CTRL or HidKeyCodes.MOD_LEFT_GUI
                )
                HostOs.MACOS -> ShortcutAction.Key(HidKeyCodes.KEY_RIGHT, HidKeyCodes.MOD_LEFT_CTRL)
                HostOs.IPADOS, HostOs.ANDROID -> ShortcutAction.Key(
                    HidKeyCodes.KEY_RIGHT,
                    HidKeyCodes.MOD_LEFT_GUI
                )
            }
            SystemShortcut.ZOOM_IN -> ShortcutAction.Key(HidKeyCodes.KEY_EQUAL, primaryMod)
            SystemShortcut.ZOOM_OUT -> ShortcutAction.Key(HidKeyCodes.KEY_MINUS, primaryMod)
            SystemShortcut.BROWSER_BACK -> when (hostOs) {
                HostOs.MACOS, HostOs.IPADOS -> ShortcutAction.Key(
                    HidKeyCodes.KEY_LEFT_BRACKET,
                    HidKeyCodes.MOD_LEFT_GUI
                )
                HostOs.WINDOWS -> ShortcutAction.Key(HidKeyCodes.KEY_LEFT, HidKeyCodes.MOD_LEFT_ALT)
                HostOs.ANDROID -> ShortcutAction.Consumer(HidKeyCodes.CONSUMER_AC_BACK)
            }
            SystemShortcut.BROWSER_FORWARD -> when (hostOs) {
                HostOs.MACOS, HostOs.IPADOS -> ShortcutAction.Key(
                    HidKeyCodes.KEY_RIGHT_BRACKET,
                    HidKeyCodes.MOD_LEFT_GUI
                )
                HostOs.WINDOWS -> ShortcutAction.Key(HidKeyCodes.KEY_RIGHT, HidKeyCodes.MOD_LEFT_ALT)
                HostOs.ANDROID -> ShortcutAction.Key(HidKeyCodes.KEY_RIGHT, HidKeyCodes.MOD_LEFT_ALT)
            }
        }
    }
}

sealed interface ShortcutAction {
    data class Key(val keyCode: Int, val modifiers: Int = HidKeyCodes.MOD_NONE) : ShortcutAction
    data class Consumer(val usage: Int, val holdMs: Long = 36L) : ShortcutAction
}
