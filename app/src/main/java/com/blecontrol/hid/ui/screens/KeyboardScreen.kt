package com.blecontrol.hid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blecontrol.hid.hid.HidConnectionState
import com.blecontrol.hid.hid.HidController
import com.blecontrol.hid.hid.HidKeyCodes
import com.blecontrol.hid.hid.HostOs
import com.blecontrol.hid.hid.SystemShortcut
import com.blecontrol.hid.ui.theme.BleColors

private data class KeySpec(
    val label: String,
    val keyCode: Int,
    val weight: Float = 1f,
    val isModifier: Boolean = false,
    val modifierMask: Int = 0
)

@Composable
fun KeyboardScreen(
    hidController: HidController,
    hidState: HidConnectionState,
    onTriggerHaptic: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    var feedbackNote by remember { mutableStateOf<String?>(null) }
    var keyboardTab by remember { mutableIntStateOf(0) } // 0 = QWERTY, 1 = Fn/Nav

    val guiLabel = if (hidState.hostOs == HostOs.MACOS || hidState.hostOs == HostOs.IPADOS) {
        "Cmd"
    } else {
        "Win"
    }

    fun sendInputText() {
        val text = inputText
        if (text.isBlank()) return
        val asciiCount = text.count { it.code in 0..127 }
        if (asciiCount == 0) {
            feedbackNote = "蓝牙 HID 仅能直接发送英文/数字/符号；中文请在目标电脑开启输入法后用下方键盘拼写"
            return
        }
        hidController.sendText(text)
        feedbackNote = if (asciiCount < text.length) {
            "已发送 $asciiCount 个英文/符号字符（非 ASCII 字符已跳过）"
        } else {
            null
        }
        inputText = ""
        onTriggerHaptic(false)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Quick text input bar (uses system IME for fast typing/pasting)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BleColors.SurfaceElevated)
                .border(1.dp, BleColors.Border, RoundedCornerShape(14.dp))
                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = inputText,
                onValueChange = { inputText = it },
                singleLine = true,
                textStyle = TextStyle(color = BleColors.TextPrimary, fontSize = 14.sp),
                cursorBrush = SolidColor(BleColors.Accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { sendInputText() }),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (inputText.isEmpty()) {
                        Text(
                            text = "输入或粘贴英文/数字/密码后点击发送...",
                            color = BleColors.TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                    inner()
                }
            )
            if (inputText.isNotEmpty()) {
                IconButton(
                    onClick = { inputText = "" },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "清空",
                        tint = BleColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            IconButton(
                onClick = { sendInputText() },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "发送文本",
                    tint = BleColors.Accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (!feedbackNote.isNullOrBlank()) {
            Text(
                text = feedbackNote!!,
                color = BleColors.Connecting,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // Cross-OS Quick Shortcut Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                SystemShortcut.COPY,
                SystemShortcut.PASTE,
                SystemShortcut.CUT,
                SystemShortcut.UNDO,
                SystemShortcut.SELECT_ALL,
                SystemShortcut.SAVE,
                SystemShortcut.APP_SWITCH,
                SystemShortcut.SCREENSHOT,
                SystemShortcut.FIND
            ).forEach { shortcut ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(BleColors.SurfaceCard)
                        .border(1.dp, BleColors.Border, RoundedCornerShape(10.dp))
                        .clickable {
                            hidController.sendShortcut(shortcut)
                            onTriggerHaptic(false)
                        }
                        .padding(horizontal = 11.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = shortcut.label,
                        color = BleColors.TextPrimary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Sub-mode switcher + CapsLock LED indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("主键盘" to 0, "功能键 F1-F12 / 方向" to 1).forEach { (title, idx) ->
                val selected = keyboardTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (selected) BleColors.Accent.copy(alpha = 0.18f)
                            else BleColors.SurfaceElevated
                        )
                        .border(
                            1.dp,
                            if (selected) BleColors.Accent else BleColors.Border,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { keyboardTab = idx }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = if (selected) BleColors.Accent else BleColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // CapsLock LED badge
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(BleColors.SurfaceElevated)
                    .border(1.dp, BleColors.Border, RoundedCornerShape(10.dp))
                    .clickable {
                        hidController.sendKeyTap(HidKeyCodes.KEY_CAPS_LOCK)
                        onTriggerHaptic(false)
                    }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (hidState.ledState.capsLock) BleColors.Connected
                            else BleColors.TextSecondary.copy(alpha = 0.35f)
                        )
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text("CAPS", color = BleColors.TextSecondary, fontSize = 11.sp)
            }
        }

        // Virtual Keyboard Body
        if (keyboardTab == 0) {
            QwertyKeyboardBody(
                guiLabel = guiLabel,
                activeModifiers = hidState.activeModifiers,
                capsLock = hidState.ledState.capsLock,
                onKeyTap = { code ->
                    hidController.sendKeyTap(code)
                    onTriggerHaptic(false)
                },
                onToggleModifier = { mask ->
                    hidController.toggleStickyModifier(mask)
                    onTriggerHaptic(true)
                },
                modifier = Modifier.weight(1f)
            )
        } else {
            FunctionAndNavKeyboardBody(
                hostOs = hidState.hostOs,
                activeModifiers = hidState.activeModifiers,
                onKeyTap = { code, extraMods ->
                    hidController.sendKeyTap(code, extraModifiers = extraMods)
                    onTriggerHaptic(false)
                },
                onClearModifiers = {
                    hidController.clearStickyModifiers()
                    onTriggerHaptic(true)
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QwertyKeyboardBody(
    guiLabel: String,
    activeModifiers: Int,
    capsLock: Boolean,
    onKeyTap: (Int) -> Unit,
    onToggleModifier: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val shiftActive = (activeModifiers and HidKeyCodes.MOD_LEFT_SHIFT) != 0
    val upperCase = shiftActive xor capsLock

    val rows = listOf(
        listOf(
            KeySpec("Esc", HidKeyCodes.KEY_ESC, 1.1f),
            KeySpec("Tab", HidKeyCodes.KEY_TAB, 1.1f),
            KeySpec("Ctrl", 0, 1.1f, true, HidKeyCodes.MOD_LEFT_CTRL),
            KeySpec("Alt", 0, 1.0f, true, HidKeyCodes.MOD_LEFT_ALT),
            KeySpec(guiLabel, 0, 1.1f, true, HidKeyCodes.MOD_LEFT_GUI),
            KeySpec("←", HidKeyCodes.KEY_LEFT, 0.95f),
            KeySpec("↓", HidKeyCodes.KEY_DOWN, 0.95f),
            KeySpec("↑", HidKeyCodes.KEY_UP, 0.95f),
            KeySpec("→", HidKeyCodes.KEY_RIGHT, 0.95f)
        ),
        listOf(
            KeySpec(if (shiftActive) "!" else "1", HidKeyCodes.KEY_1),
            KeySpec(if (shiftActive) "@" else "2", HidKeyCodes.KEY_2),
            KeySpec(if (shiftActive) "#" else "3", HidKeyCodes.KEY_3),
            KeySpec(if (shiftActive) "$" else "4", HidKeyCodes.KEY_4),
            KeySpec(if (shiftActive) "%" else "5", HidKeyCodes.KEY_5),
            KeySpec(if (shiftActive) "^" else "6", HidKeyCodes.KEY_6),
            KeySpec(if (shiftActive) "&" else "7", HidKeyCodes.KEY_7),
            KeySpec(if (shiftActive) "*" else "8", HidKeyCodes.KEY_8),
            KeySpec(if (shiftActive) "(" else "9", HidKeyCodes.KEY_9),
            KeySpec(if (shiftActive) ")" else "0", HidKeyCodes.KEY_0)
        ),
        listOf(
            KeySpec(if (upperCase) "Q" else "q", HidKeyCodes.KEY_Q),
            KeySpec(if (upperCase) "W" else "w", HidKeyCodes.KEY_W),
            KeySpec(if (upperCase) "E" else "e", HidKeyCodes.KEY_E),
            KeySpec(if (upperCase) "R" else "r", HidKeyCodes.KEY_R),
            KeySpec(if (upperCase) "T" else "t", HidKeyCodes.KEY_T),
            KeySpec(if (upperCase) "Y" else "y", HidKeyCodes.KEY_Y),
            KeySpec(if (upperCase) "U" else "u", HidKeyCodes.KEY_U),
            KeySpec(if (upperCase) "I" else "i", HidKeyCodes.KEY_I),
            KeySpec(if (upperCase) "O" else "o", HidKeyCodes.KEY_O),
            KeySpec(if (upperCase) "P" else "p", HidKeyCodes.KEY_P)
        ),
        listOf(
            KeySpec(if (upperCase) "A" else "a", HidKeyCodes.KEY_A),
            KeySpec(if (upperCase) "S" else "s", HidKeyCodes.KEY_S),
            KeySpec(if (upperCase) "D" else "d", HidKeyCodes.KEY_D),
            KeySpec(if (upperCase) "F" else "f", HidKeyCodes.KEY_F),
            KeySpec(if (upperCase) "G" else "g", HidKeyCodes.KEY_G),
            KeySpec(if (upperCase) "H" else "h", HidKeyCodes.KEY_H),
            KeySpec(if (upperCase) "J" else "j", HidKeyCodes.KEY_J),
            KeySpec(if (upperCase) "K" else "k", HidKeyCodes.KEY_K),
            KeySpec(if (upperCase) "L" else "l", HidKeyCodes.KEY_L),
            KeySpec(";", HidKeyCodes.KEY_SEMICOLON)
        ),
        listOf(
            KeySpec("Shift", 0, 1.35f, true, HidKeyCodes.MOD_LEFT_SHIFT),
            KeySpec(if (upperCase) "Z" else "z", HidKeyCodes.KEY_Z),
            KeySpec(if (upperCase) "X" else "x", HidKeyCodes.KEY_X),
            KeySpec(if (upperCase) "C" else "c", HidKeyCodes.KEY_C),
            KeySpec(if (upperCase) "V" else "v", HidKeyCodes.KEY_V),
            KeySpec(if (upperCase) "B" else "b", HidKeyCodes.KEY_B),
            KeySpec(if (upperCase) "N" else "n", HidKeyCodes.KEY_N),
            KeySpec(if (upperCase) "M" else "m", HidKeyCodes.KEY_M),
            KeySpec("⌫", HidKeyCodes.KEY_BACKSPACE, 1.45f)
        ),
        listOf(
            KeySpec("-", HidKeyCodes.KEY_MINUS, 0.9f),
            KeySpec("=", HidKeyCodes.KEY_EQUAL, 0.9f),
            KeySpec(",", HidKeyCodes.KEY_COMMA, 0.9f),
            KeySpec("Space", HidKeyCodes.KEY_SPACE, 3.1f),
            KeySpec(".", HidKeyCodes.KEY_DOT, 0.9f),
            KeySpec("/", HidKeyCodes.KEY_SLASH, 0.9f),
            KeySpec("↵", HidKeyCodes.KEY_ENTER, 1.6f)
        )
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                row.forEach { key ->
                    val modActive = key.isModifier && (activeModifiers and key.modifierMask) != 0
                    KeyCapButton(
                        label = key.label,
                        isActive = modActive,
                        isSpecial = key.isModifier || key.keyCode == HidKeyCodes.KEY_ENTER ||
                            key.keyCode == HidKeyCodes.KEY_BACKSPACE || key.keyCode == HidKeyCodes.KEY_ESC,
                        onClick = {
                            if (key.isModifier) {
                                onToggleModifier(key.modifierMask)
                            } else {
                                onKeyTap(key.keyCode)
                            }
                        },
                        modifier = Modifier
                            .weight(key.weight)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun FunctionAndNavKeyboardBody(
    hostOs: HostOs,
    activeModifiers: Int,
    onKeyTap: (keyCode: Int, extraMods: Int) -> Unit,
    onClearModifiers: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // F1 - F12
        val fKeys1 = listOf(
            "F1" to HidKeyCodes.KEY_F1,
            "F2" to HidKeyCodes.KEY_F2,
            "F3" to HidKeyCodes.KEY_F3,
            "F4" to HidKeyCodes.KEY_F4,
            "F5" to HidKeyCodes.KEY_F5,
            "F6" to HidKeyCodes.KEY_F6
        )
        val fKeys2 = listOf(
            "F7" to HidKeyCodes.KEY_F7,
            "F8" to HidKeyCodes.KEY_F8,
            "F9" to HidKeyCodes.KEY_F9,
            "F10" to HidKeyCodes.KEY_F10,
            "F11" to HidKeyCodes.KEY_F11,
            "F12" to HidKeyCodes.KEY_F12
        )

        listOf(fKeys1, fKeys2).forEach { row ->
            Row(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEach { (label, code) ->
                    KeyCapButton(
                        label = label,
                        isSpecial = true,
                        onClick = { onKeyTap(code, 0) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }

        // Symbols & Editing cluster
        val editRow1 = listOf(
            "Ins" to HidKeyCodes.KEY_INSERT,
            "Home" to HidKeyCodes.KEY_HOME,
            "PgUp" to HidKeyCodes.KEY_PAGE_UP,
            "[" to HidKeyCodes.KEY_LEFT_BRACKET,
            "]" to HidKeyCodes.KEY_RIGHT_BRACKET,
            "\\" to HidKeyCodes.KEY_BACKSLASH
        )
        val editRow2 = listOf(
            "Del" to HidKeyCodes.KEY_DELETE,
            "End" to HidKeyCodes.KEY_END,
            "PgDn" to HidKeyCodes.KEY_PAGE_DOWN,
            "`" to HidKeyCodes.KEY_GRAVE,
            "'" to HidKeyCodes.KEY_APOSTROPHE,
            "PrtSc" to HidKeyCodes.KEY_PRINT_SCREEN
        )

        listOf(editRow1, editRow2).forEach { row ->
            Row(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEach { (label, code) ->
                    KeyCapButton(
                        label = label,
                        onClick = { onKeyTap(code, 0) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }

        // Combo shortcuts + Arrow pad
        Row(
            modifier = Modifier
                .weight(1.4f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                KeyCapButton(
                    label = if (hostOs == HostOs.MACOS) "Cmd + Q" else "Alt + F4",
                    isSpecial = true,
                    onClick = {
                        if (hostOs == HostOs.MACOS) {
                            onKeyTap(HidKeyCodes.KEY_Q, HidKeyCodes.MOD_LEFT_GUI)
                        } else {
                            onKeyTap(HidKeyCodes.KEY_F4, HidKeyCodes.MOD_LEFT_ALT)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
                KeyCapButton(
                    label = if (activeModifiers != 0) "清除粘滞修饰键" else "Ctrl + Shift + Esc",
                    isActive = activeModifiers != 0,
                    isSpecial = true,
                    onClick = {
                        if (activeModifiers != 0) {
                            onClearModifiers()
                        } else {
                            onKeyTap(
                                HidKeyCodes.KEY_ESC,
                                HidKeyCodes.MOD_LEFT_CTRL or HidKeyCodes.MOD_LEFT_SHIFT
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }

            // Arrow cluster
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    KeyCapButton(
                        label = "▲",
                        isSpecial = true,
                        onClick = { onKeyTap(HidKeyCodes.KEY_UP, 0) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    KeyCapButton(
                        label = "◀",
                        isSpecial = true,
                        onClick = { onKeyTap(HidKeyCodes.KEY_LEFT, 0) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    KeyCapButton(
                        label = "▼",
                        isSpecial = true,
                        onClick = { onKeyTap(HidKeyCodes.KEY_DOWN, 0) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    KeyCapButton(
                        label = "▶",
                        isSpecial = true,
                        onClick = { onKeyTap(HidKeyCodes.KEY_RIGHT, 0) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
fun KeyCapButton(
    label: String,
    isActive: Boolean = false,
    isSpecial: Boolean = false,
    isPrimary: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        isPrimary -> BleColors.Accent.copy(alpha = 0.24f)
        isActive -> BleColors.Accent.copy(alpha = 0.25f)
        isSpecial -> BleColors.SurfaceElevated
        else -> BleColors.SurfaceCard
    }
    val borderColor = when {
        isPrimary || isActive -> BleColors.Accent
        else -> BleColors.Border
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        when (label) {
            "⌫" -> Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "退格",
                tint = BleColors.TextPrimary,
                modifier = Modifier.size(17.dp)
            )
            "↵" -> Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                contentDescription = "回车",
                tint = BleColors.Accent,
                modifier = Modifier.size(18.dp)
            )
            else -> Text(
                text = label,
                color = if (isActive || isPrimary) BleColors.Accent else BleColors.TextPrimary,
                fontSize = if (label.length > 4) 11.sp else 14.sp,
                fontWeight = if (isSpecial || isPrimary) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}
