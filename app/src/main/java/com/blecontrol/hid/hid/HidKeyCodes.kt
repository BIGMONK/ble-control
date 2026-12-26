package com.blecontrol.hid.hid

/**
 * Standard USB HID Usage IDs (Keyboard/Keypad Page 0x07, Mouse Buttons, Consumer Page 0x0C).
 */
object HidKeyCodes {
    // Mouse button masks
    const val MOUSE_NONE = 0x00
    const val MOUSE_LEFT = 0x01
    const val MOUSE_RIGHT = 0x02
    const val MOUSE_MIDDLE = 0x04
    const val MOUSE_BACK = 0x08
    const val MOUSE_FORWARD = 0x10

    // Keyboard modifier bitmasks (byte 0 of Keyboard report)
    const val MOD_NONE = 0x00
    const val MOD_LEFT_CTRL = 0x01
    const val MOD_LEFT_SHIFT = 0x02
    const val MOD_LEFT_ALT = 0x04
    const val MOD_LEFT_GUI = 0x08
    const val MOD_RIGHT_CTRL = 0x10
    const val MOD_RIGHT_SHIFT = 0x20
    const val MOD_RIGHT_ALT = 0x40
    const val MOD_RIGHT_GUI = 0x80

    // Letters
    const val KEY_A = 0x04
    const val KEY_B = 0x05
    const val KEY_C = 0x06
    const val KEY_D = 0x07
    const val KEY_E = 0x08
    const val KEY_F = 0x09
    const val KEY_G = 0x0A
    const val KEY_H = 0x0B
    const val KEY_I = 0x0C
    const val KEY_J = 0x0D
    const val KEY_K = 0x0E
    const val KEY_L = 0x0F
    const val KEY_M = 0x10
    const val KEY_N = 0x11
    const val KEY_O = 0x12
    const val KEY_P = 0x13
    const val KEY_Q = 0x14
    const val KEY_R = 0x15
    const val KEY_S = 0x16
    const val KEY_T = 0x17
    const val KEY_U = 0x18
    const val KEY_V = 0x19
    const val KEY_W = 0x1A
    const val KEY_X = 0x1B
    const val KEY_Y = 0x1C
    const val KEY_Z = 0x1D

    // Numbers (top row)
    const val KEY_1 = 0x1E
    const val KEY_2 = 0x1F
    const val KEY_3 = 0x20
    const val KEY_4 = 0x21
    const val KEY_5 = 0x22
    const val KEY_6 = 0x23
    const val KEY_7 = 0x24
    const val KEY_8 = 0x25
    const val KEY_9 = 0x26
    const val KEY_0 = 0x27

    // Control & Punctuation
    const val KEY_ENTER = 0x28
    const val KEY_ESC = 0x29
    const val KEY_BACKSPACE = 0x2A
    const val KEY_TAB = 0x2B
    const val KEY_SPACE = 0x2C
    const val KEY_MINUS = 0x2D
    const val KEY_EQUAL = 0x2E
    const val KEY_LEFT_BRACKET = 0x2F
    const val KEY_RIGHT_BRACKET = 0x30
    const val KEY_BACKSLASH = 0x31
    const val KEY_SEMICOLON = 0x33
    const val KEY_APOSTROPHE = 0x34
    const val KEY_GRAVE = 0x35
    const val KEY_COMMA = 0x36
    const val KEY_DOT = 0x37
    const val KEY_SLASH = 0x38
    const val KEY_CAPS_LOCK = 0x39

    // Function keys
    const val KEY_F1 = 0x3A
    const val KEY_F2 = 0x3B
    const val KEY_F3 = 0x3C
    const val KEY_F4 = 0x3D
    const val KEY_F5 = 0x3E
    const val KEY_F6 = 0x3F
    const val KEY_F7 = 0x40
    const val KEY_F8 = 0x41
    const val KEY_F9 = 0x42
    const val KEY_F10 = 0x43
    const val KEY_F11 = 0x44
    const val KEY_F12 = 0x45

    // Navigation & Editing
    const val KEY_PRINT_SCREEN = 0x46
    const val KEY_SCROLL_LOCK = 0x47
    const val KEY_PAUSE = 0x48
    const val KEY_INSERT = 0x49
    const val KEY_HOME = 0x4A
    const val KEY_PAGE_UP = 0x4B
    const val KEY_DELETE = 0x4C
    const val KEY_END = 0x4D
    const val KEY_PAGE_DOWN = 0x4E
    const val KEY_RIGHT = 0x4F
    const val KEY_LEFT = 0x50
    const val KEY_DOWN = 0x51
    const val KEY_UP = 0x52

    // Numpad
    const val KEY_NUM_LOCK = 0x53
    const val KEY_KP_SLASH = 0x54
    const val KEY_KP_ASTERISK = 0x55
    const val KEY_KP_MINUS = 0x56
    const val KEY_KP_PLUS = 0x57
    const val KEY_KP_ENTER = 0x58
    const val KEY_KP_1 = 0x59
    const val KEY_KP_2 = 0x5A
    const val KEY_KP_3 = 0x5B
    const val KEY_KP_4 = 0x5C
    const val KEY_KP_5 = 0x5D
    const val KEY_KP_6 = 0x5E
    const val KEY_KP_7 = 0x5F
    const val KEY_KP_8 = 0x60
    const val KEY_KP_9 = 0x61
    const val KEY_KP_0 = 0x62
    const val KEY_KP_DOT = 0x63
    const val KEY_APPLICATION = 0x65
    const val KEY_POWER = 0x66
    const val KEY_KP_EQUAL = 0x67

    // Consumer Page (0x0C) 16-bit usages
    const val CONSUMER_POWER = 0x0030
    const val CONSUMER_SLEEP = 0x0032
    const val CONSUMER_SNAPSHOT = 0x0065
    const val CONSUMER_BRIGHTNESS_UP = 0x006F
    const val CONSUMER_BRIGHTNESS_DOWN = 0x0070
    const val CONSUMER_PLAY_PAUSE = 0x00CD
    const val CONSUMER_FAST_FORWARD = 0x00B3
    const val CONSUMER_REWIND = 0x00B4
    const val CONSUMER_NEXT_TRACK = 0x00B5
    const val CONSUMER_PREV_TRACK = 0x00B6
    const val CONSUMER_STOP = 0x00B7
    const val CONSUMER_MUTE = 0x00E2
    const val CONSUMER_VOLUME_UP = 0x00E9
    const val CONSUMER_VOLUME_DOWN = 0x00EA
    const val CONSUMER_AL_SELECT_TASK = 0x01A2
    const val CONSUMER_AC_SEARCH = 0x0221
    const val CONSUMER_AC_HOME = 0x0223
    const val CONSUMER_AC_BACK = 0x0224
    const val CONSUMER_AC_FORWARD = 0x0225
    const val CONSUMER_AC_ALL_WINDOWS = 0x029F
}

data class HidKeyStroke(
    val keyCode: Int,
    val modifiers: Int = HidKeyCodes.MOD_NONE
)

object AsciiToHidMapper {
    private val charMap: Map<Char, HidKeyStroke> = buildMap {
        for (i in 0 until 26) {
            val lower = ('a' + i)
            val upper = ('A' + i)
            val code = HidKeyCodes.KEY_A + i
            put(lower, HidKeyStroke(code))
            put(upper, HidKeyStroke(code, HidKeyCodes.MOD_LEFT_SHIFT))
        }

        val digitKeys = listOf(
            '1' to ('!' to HidKeyCodes.KEY_1),
            '2' to ('@' to HidKeyCodes.KEY_2),
            '3' to ('#' to HidKeyCodes.KEY_3),
            '4' to ('$' to HidKeyCodes.KEY_4),
            '5' to ('%' to HidKeyCodes.KEY_5),
            '6' to ('^' to HidKeyCodes.KEY_6),
            '7' to ('&' to HidKeyCodes.KEY_7),
            '8' to ('*' to HidKeyCodes.KEY_8),
            '9' to ('(' to HidKeyCodes.KEY_9),
            '0' to (')' to HidKeyCodes.KEY_0)
        )
        for ((digit, shiftedPair) in digitKeys) {
            put(digit, HidKeyStroke(shiftedPair.second))
            put(shiftedPair.first, HidKeyStroke(shiftedPair.second, HidKeyCodes.MOD_LEFT_SHIFT))
        }

        put(' ', HidKeyStroke(HidKeyCodes.KEY_SPACE))
        put('\n', HidKeyStroke(HidKeyCodes.KEY_ENTER))
        put('\t', HidKeyStroke(HidKeyCodes.KEY_TAB))

        val symbols = listOf(
            Triple('-', '_', HidKeyCodes.KEY_MINUS),
            Triple('=', '+', HidKeyCodes.KEY_EQUAL),
            Triple('[', '{', HidKeyCodes.KEY_LEFT_BRACKET),
            Triple(']', '}', HidKeyCodes.KEY_RIGHT_BRACKET),
            Triple('\\', '|', HidKeyCodes.KEY_BACKSLASH),
            Triple(';', ':', HidKeyCodes.KEY_SEMICOLON),
            Triple('\'', '"', HidKeyCodes.KEY_APOSTROPHE),
            Triple('`', '~', HidKeyCodes.KEY_GRAVE),
            Triple(',', '<', HidKeyCodes.KEY_COMMA),
            Triple('.', '>', HidKeyCodes.KEY_DOT),
            Triple('/', '?', HidKeyCodes.KEY_SLASH)
        )
        for ((plain, shifted, code) in symbols) {
            put(plain, HidKeyStroke(code))
            put(shifted, HidKeyStroke(code, HidKeyCodes.MOD_LEFT_SHIFT))
        }
    }

    fun mapChar(ch: Char): HidKeyStroke? = charMap[ch]

    fun mapText(text: String): List<HidKeyStroke> = text.mapNotNull { mapChar(it) }
}
