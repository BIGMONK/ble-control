package com.blecontrol.hid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PresentToAll
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blecontrol.hid.hid.HidConnectionState
import com.blecontrol.hid.hid.HidController
import com.blecontrol.hid.hid.HidKeyCodes
import com.blecontrol.hid.hid.HostOs
import com.blecontrol.hid.input.AirMouseEngine
import com.blecontrol.hid.input.AirMouseState
import com.blecontrol.hid.ui.ControlSettings
import com.blecontrol.hid.ui.PptTimerState
import com.blecontrol.hid.ui.components.TactilePressSurface
import com.blecontrol.hid.ui.theme.BleColors
import kotlin.math.abs

@Composable
fun PptScreen(
    hidController: HidController,
    hidState: HidConnectionState,
    airMouseEngine: AirMouseEngine,
    airMouseState: AirMouseState,
    timerState: PptTimerState,
    settings: ControlSettings,
    isImmersive: Boolean,
    onToggleImmersive: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSelectTargetMinutes: (Int) -> Unit,
    onTriggerHaptic: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var drawWithAirMouse by remember { mutableStateOf(false) }

    val displaySeconds = if (timerState.isCountdown) {
        abs(timerState.remainingSeconds)
    } else {
        timerState.elapsedSeconds
    }
    val minutes = displaySeconds / 60
    val seconds = displaySeconds % 60
    val formattedTime = if (timerState.isCountdown && timerState.remainingSeconds < 0) {
        "+%02d:%02d".format(minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }

    val timerColor = when {
        timerState.isCountdown && timerState.remainingSeconds <= 0 -> BleColors.Danger
        timerState.isCountdown && timerState.remainingSeconds <= 60 -> BleColors.Connecting
        timerState.isRunning -> BleColors.Connected
        else -> BleColors.TextPrimary
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        // Speech Timer Card with Stopwatch / Countdown presets
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BleColors.SurfaceElevated)
                .border(1.dp, BleColors.Border, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = if (timerState.isRunning) timerColor else BleColors.Accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = formattedTime,
                            color = timerColor,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = when {
                                timerState.isCountdown && timerState.remainingSeconds <= 0 ->
                                    "已超时 · 请收尾"
                                timerState.isCountdown && timerState.remainingSeconds <= 60 ->
                                    "剩余不足 1 分钟"
                                settings.volumeKeysForPpt -> "物理音量键与通知栏均可翻页"
                                else -> "演讲计时器"
                            },
                            color = BleColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            onToggleImmersive()
                            onTriggerHaptic(false)
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isImmersive) BleColors.Accent.copy(alpha = 0.22f)
                                else BleColors.SurfaceCard
                            )
                    ) {
                        Icon(
                            imageVector = if (isImmersive) {
                                Icons.Rounded.FullscreenExit
                            } else {
                                Icons.Rounded.Fullscreen
                            },
                            contentDescription = "沉浸模式",
                            tint = if (isImmersive) BleColors.Accent else BleColors.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            onToggleTimer()
                            onTriggerHaptic(false)
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BleColors.Accent.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = if (timerState.isRunning) {
                                Icons.Rounded.Pause
                            } else {
                                Icons.Rounded.PlayArrow
                            },
                            contentDescription = if (timerState.isRunning) "暂停计时" else "开始计时",
                            tint = BleColors.Accent
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            onResetTimer()
                            onTriggerHaptic(false)
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BleColors.SurfaceCard)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "重置计时",
                            tint = BleColors.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Countdown target presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "正计时" to 0,
                    "5分倒计时" to 5,
                    "10分倒计时" to 10,
                    "15分倒计时" to 15
                ).forEach { (label, mins) ->
                    val selected = timerState.targetMinutes == mins
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (selected) BleColors.Accent.copy(alpha = 0.18f)
                                else BleColors.SurfaceCard
                            )
                            .border(
                                1.dp,
                                if (selected) BleColors.Accent else BleColors.Border,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                onSelectTargetMinutes(mins)
                                onTriggerHaptic(false)
                            }
                            .padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (selected) BleColors.Accent else BleColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Slide Show Control Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PptActionChip(
                icon = Icons.Rounded.PresentToAll,
                label = "从头",
                onClick = {
                    if (hidState.hostOs == HostOs.MACOS) {
                        hidController.sendKeyTap(HidKeyCodes.KEY_ENTER, HidKeyCodes.MOD_LEFT_GUI)
                    } else {
                        hidController.sendKeyTap(HidKeyCodes.KEY_F5)
                    }
                    onTriggerHaptic(true)
                },
                modifier = Modifier.weight(1f)
            )
            PptActionChip(
                icon = Icons.Rounded.PlayArrow,
                label = "当前页",
                onClick = {
                    hidController.sendKeyTap(HidKeyCodes.KEY_F5, HidKeyCodes.MOD_LEFT_SHIFT)
                    onTriggerHaptic(true)
                },
                modifier = Modifier.weight(1.05f)
            )
            PptActionChip(
                icon = Icons.Rounded.DarkMode,
                label = "黑屏",
                onClick = {
                    hidController.sendKeyTap(HidKeyCodes.KEY_B)
                    onTriggerHaptic(false)
                },
                modifier = Modifier.weight(0.9f)
            )
            PptActionChip(
                icon = Icons.Rounded.LightMode,
                label = "白屏",
                onClick = {
                    hidController.sendKeyTap(HidKeyCodes.KEY_W)
                    onTriggerHaptic(false)
                },
                modifier = Modifier.weight(0.9f)
            )
            PptActionChip(
                icon = Icons.Rounded.Close,
                label = "退出",
                onClick = {
                    hidController.sendKeyTap(HidKeyCodes.KEY_ESC)
                    onTriggerHaptic(true)
                },
                modifier = Modifier.weight(0.9f)
            )
        }

        // Laser Pointer & Annotation Tools
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PptActionChip(
                icon = Icons.Rounded.Flare,
                label = "激光笔",
                active = false,
                onClick = {
                    hidController.sendKeyTap(HidKeyCodes.KEY_L, HidKeyCodes.MOD_LEFT_CTRL)
                    onTriggerHaptic(false)
                },
                modifier = Modifier.weight(1f)
            )
            PptActionChip(
                icon = Icons.Rounded.Brush,
                label = if (drawWithAirMouse) "画笔按住中" else "画笔模式",
                active = drawWithAirMouse,
                onClick = {
                    drawWithAirMouse = !drawWithAirMouse
                    if (drawWithAirMouse) {
                        hidController.sendKeyTap(HidKeyCodes.KEY_P, HidKeyCodes.MOD_LEFT_CTRL)
                    } else {
                        hidController.sendKeyTap(HidKeyCodes.KEY_A, HidKeyCodes.MOD_LEFT_CTRL)
                    }
                    onTriggerHaptic(true)
                },
                modifier = Modifier.weight(1.1f)
            )
            PptActionChip(
                icon = Icons.Rounded.CleaningServices,
                label = "擦除标注",
                onClick = {
                    hidController.sendKeyTap(HidKeyCodes.KEY_E)
                    onTriggerHaptic(false)
                },
                modifier = Modifier.weight(1f)
            )
        }

        // Hold-to-Aim Air Laser Pad
        Box(
            modifier = Modifier
                .weight(0.9f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.radialGradient(
                        colors = if (airMouseState.isMovingActive) {
                            listOf(BleColors.Danger.copy(alpha = 0.22f), BleColors.SurfaceElevated)
                        } else {
                            listOf(BleColors.SurfaceCard, BleColors.Surface)
                        }
                    )
                )
                .border(
                    1.5.dp,
                    if (airMouseState.isMovingActive) BleColors.Danger else BleColors.Border,
                    RoundedCornerShape(20.dp)
                )
                .pointerInput(drawWithAirMouse) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        airMouseEngine.setHoldPressed(true)
                        if (drawWithAirMouse) {
                            hidController.setMouseButton(HidKeyCodes.MOUSE_LEFT, true)
                        }
                        onTriggerHaptic(false)
                        try {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Main)
                                if (event.changes.none { it.pressed }) {
                                    break
                                }
                            }
                        } finally {
                            if (drawWithAirMouse) {
                                hidController.setMouseButton(HidKeyCodes.MOUSE_LEFT, false)
                            }
                            airMouseEngine.setHoldPressed(false)
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.Flare,
                    contentDescription = null,
                    tint = if (airMouseState.isMovingActive) BleColors.Danger else BleColors.Accent,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (airMouseState.isMovingActive) {
                        if (drawWithAirMouse) "正在隔空画笔标注..." else "飞鼠激光指示中..."
                    } else {
                        "按住此处 · 隔空控制激光笔 / 光标"
                    },
                    color = BleColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (airMouseState.hasGyroscope) {
                        "松开即自动停稳，避免光点抖动"
                    } else {
                        "当前设备无陀螺仪，仅支持翻页与快捷键"
                    },
                    color = BleColors.TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        // Giant Prev / Next Slide Buttons with tactile press feedback
        Row(
            modifier = Modifier
                .weight(1.35f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TactilePressSurface(
                onTrigger = {
                    hidController.sendKeyTap(HidKeyCodes.KEY_PAGE_UP)
                    onTriggerHaptic(true)
                },
                shape = RoundedCornerShape(22.dp),
                normalBackground = BleColors.SurfaceElevated,
                normalBorder = BleColors.Border,
                modifier = Modifier
                    .weight(0.75f)
                    .fillMaxHeight()
            ) { pressed ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "上一页",
                        tint = if (pressed) BleColors.Accent else BleColors.TextPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "上一页",
                        color = if (pressed) BleColors.Accent else BleColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            TactilePressSurface(
                onTrigger = {
                    hidController.sendKeyTap(HidKeyCodes.KEY_PAGE_DOWN)
                    onTriggerHaptic(true)
                },
                shape = RoundedCornerShape(22.dp),
                normalBackground = BleColors.Accent.copy(alpha = 0.22f),
                pressedBackground = BleColors.Accent.copy(alpha = 0.36f),
                normalBorder = BleColors.Accent,
                modifier = Modifier
                    .weight(1.25f)
                    .fillMaxHeight()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "下一页",
                        tint = BleColors.Accent,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "下一页",
                        color = BleColors.Accent,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun PptActionChip(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (active) BleColors.Accent.copy(alpha = 0.22f) else BleColors.SurfaceElevated
            )
            .border(
                1.dp,
                if (active) BleColors.Accent else BleColors.Border,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) BleColors.Accent else BleColors.TextSecondary,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            color = if (active) BleColors.Accent else BleColors.TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
