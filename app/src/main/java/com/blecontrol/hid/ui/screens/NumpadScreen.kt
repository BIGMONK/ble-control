package com.blecontrol.hid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blecontrol.hid.hid.HidConnectionState
import com.blecontrol.hid.hid.HidController
import com.blecontrol.hid.hid.HidKeyCodes
import com.blecontrol.hid.hid.SystemShortcut
import com.blecontrol.hid.ui.theme.BleColors

@Composable
fun NumpadScreen(
    hidController: HidController,
    hidState: HidConnectionState,
    onTriggerHaptic: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    fun tap(code: Int, mods: Int = 0) {
        hidController.sendKeyTap(code, extraModifiers = mods)
        onTriggerHaptic(false)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Top helper row: NumLock LED status + Excel/Calc quick actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(BleColors.SurfaceElevated)
                    .border(
                        1.dp,
                        if (hidState.ledState.numLock) BleColors.Connected.copy(alpha = 0.5f)
                        else BleColors.Border,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { tap(HidKeyCodes.KEY_NUM_LOCK) }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (hidState.ledState.numLock) BleColors.Connected
                            else BleColors.TextSecondary.copy(alpha = 0.35f)
                        )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "NumLock",
                    color = BleColors.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            listOf(
                "Tab" to { tap(HidKeyCodes.KEY_TAB) },
                "=" to { tap(HidKeyCodes.KEY_KP_EQUAL) },
                "复制" to {
                    hidController.sendShortcut(SystemShortcut.COPY)
                    onTriggerHaptic(false)
                },
                "粘贴" to {
                    hidController.sendShortcut(SystemShortcut.PASTE)
                    onTriggerHaptic(false)
                }
            ).forEach { (label, action) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BleColors.SurfaceCard)
                        .border(1.dp, BleColors.Border, RoundedCornerShape(12.dp))
                        .clickable(onClick = action)
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = label, color = BleColors.TextPrimary, fontSize = 12.sp)
                }
            }
        }

        // Row 1: Esc, /, *, Backspace
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NumpadKey("Esc", isSpecial = true, modifier = Modifier.weight(1f)) {
                tap(HidKeyCodes.KEY_ESC)
            }
            NumpadKey("/", isSpecial = true, modifier = Modifier.weight(1f)) {
                tap(HidKeyCodes.KEY_KP_SLASH)
            }
            NumpadKey("*", isSpecial = true, modifier = Modifier.weight(1f)) {
                tap(HidKeyCodes.KEY_KP_ASTERISK)
            }
            NumpadKey("⌫", isSpecial = true, modifier = Modifier.weight(1f)) {
                tap(HidKeyCodes.KEY_BACKSPACE)
            }
        }

        // Row 2: 7, 8, 9, -
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NumpadKey("7", modifier = Modifier.weight(1f)) { tap(HidKeyCodes.KEY_KP_7) }
            NumpadKey("8", modifier = Modifier.weight(1f)) { tap(HidKeyCodes.KEY_KP_8) }
            NumpadKey("9", modifier = Modifier.weight(1f)) { tap(HidKeyCodes.KEY_KP_9) }
            NumpadKey("-", isSpecial = true, modifier = Modifier.weight(1f)) {
                tap(HidKeyCodes.KEY_KP_MINUS)
            }
        }

        // Row 3: 4, 5, 6, +
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NumpadKey("4", modifier = Modifier.weight(1f)) { tap(HidKeyCodes.KEY_KP_4) }
            NumpadKey("5", modifier = Modifier.weight(1f)) { tap(HidKeyCodes.KEY_KP_5) }
            NumpadKey("6", modifier = Modifier.weight(1f)) { tap(HidKeyCodes.KEY_KP_6) }
            NumpadKey("+", isSpecial = true, modifier = Modifier.weight(1f)) {
                tap(HidKeyCodes.KEY_KP_PLUS)
            }
        }

        // Row 4-5: [1,2,3 / 0,.] + Tall Enter
        Row(
            modifier = Modifier
                .weight(2.08f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(3f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NumpadKey("1", modifier = Modifier.weight(1f)) { tap(HidKeyCodes.KEY_KP_1) }
                    NumpadKey("2", modifier = Modifier.weight(1f)) { tap(HidKeyCodes.KEY_KP_2) }
                    NumpadKey("3", modifier = Modifier.weight(1f)) { tap(HidKeyCodes.KEY_KP_3) }
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NumpadKey("0", modifier = Modifier.weight(2.05f)) { tap(HidKeyCodes.KEY_KP_0) }
                    NumpadKey(".", modifier = Modifier.weight(1f)) { tap(HidKeyCodes.KEY_KP_DOT) }
                }
            }

            NumpadKey(
                label = "Enter\n↵",
                isPrimary = true,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                tap(HidKeyCodes.KEY_KP_ENTER)
            }
        }
    }
}

@Composable
private fun NumpadKey(
    label: String,
    isSpecial: Boolean = false,
    isPrimary: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .background(
                when {
                    isPrimary -> BleColors.Accent.copy(alpha = 0.24f)
                    isSpecial -> BleColors.SurfaceElevated
                    else -> BleColors.SurfaceCard
                }
            )
            .border(
                width = 1.dp,
                color = if (isPrimary) BleColors.Accent else BleColors.Border,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isPrimary) BleColors.Accent else BleColors.TextPrimary,
            fontSize = if (isPrimary) 16.sp else 22.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
