package com.blecontrol.hid.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blecontrol.hid.hid.HidController
import com.blecontrol.hid.hid.HidKeyCodes
import com.blecontrol.hid.input.AirMouseActivationMode
import com.blecontrol.hid.input.AirMouseEngine
import com.blecontrol.hid.input.AirMouseState
import com.blecontrol.hid.ui.ControlSettings
import com.blecontrol.hid.ui.theme.BleColors
import kotlin.math.roundToInt

@Composable
fun AirMouseScreen(
    hidController: HidController,
    airMouseEngine: AirMouseEngine,
    airMouseState: AirMouseState,
    settings: ControlSettings,
    onSensitivityChange: (Float) -> Unit,
    onTriggerHaptic: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!airMouseState.hasGyroscope) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(BleColors.Danger.copy(alpha = 0.14f))
                    .border(1.dp, BleColors.Danger.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "当前手机未检测到陀螺仪传感器，飞鼠模式不可用，请使用触控板模式。",
                    color = BleColors.TextPrimary,
                    fontSize = 13.sp
                )
            }
        }

        // Top mode selector + calibration
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AirMouseActivationMode.entries.forEach { mode ->
                val selected = airMouseState.activationMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) BleColors.Accent.copy(alpha = 0.18f)
                            else BleColors.SurfaceElevated
                        )
                        .border(
                            1.dp,
                            if (selected) BleColors.Accent else BleColors.Border,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            airMouseEngine.setActivationMode(mode)
                            onTriggerHaptic(false)
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        color = if (selected) BleColors.Accent else BleColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(BleColors.SurfaceElevated)
                    .border(1.dp, BleColors.Border, RoundedCornerShape(12.dp))
                    .clickable {
                        airMouseEngine.startCalibration()
                        onTriggerHaptic(true)
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CenterFocusStrong,
                    contentDescription = "零漂校准",
                    tint = BleColors.Accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (airMouseState.isCalibrating) "校准中" else "校准",
                    color = BleColors.TextPrimary,
                    fontSize = 13.sp
                )
            }
        }

        if (airMouseState.isCalibrating) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BleColors.SurfaceElevated)
                    .padding(10.dp)
            ) {
                Text(
                    text = "请将手机平放或握持保持静止 1 秒，正在消除陀螺仪零漂...",
                    color = BleColors.Accent,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { airMouseState.calibrationProgress },
                    modifier = Modifier.fillMaxWidth(),
                    color = BleColors.Accent
                )
            }
        }

        // Main Air Mouse Trigger + Edge Scroll Strip
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val activeGlow by animateColorAsState(
                targetValue = if (airMouseState.isMovingActive) {
                    BleColors.Accent
                } else {
                    BleColors.Border
                },
                label = "airMouseGlow"
            )

            val padModifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.radialGradient(
                        colors = if (airMouseState.isMovingActive) {
                            listOf(BleColors.Accent.copy(alpha = 0.22f), BleColors.SurfaceElevated)
                        } else {
                            listOf(BleColors.SurfaceCard, BleColors.Surface)
                        }
                    )
                )
                .border(1.5.dp, activeGlow, RoundedCornerShape(24.dp))

            val interactivePadModifier = if (airMouseState.activationMode == AirMouseActivationMode.HOLD_TO_MOVE) {
                padModifier.pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        airMouseEngine.setHoldPressed(true)
                        onTriggerHaptic(false)
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            if (event.changes.none { it.pressed }) {
                                airMouseEngine.setHoldPressed(false)
                                break
                            }
                        }
                    }
                }
            } else {
                padModifier.clickable {
                    airMouseEngine.toggleContinuousPause()
                    onTriggerHaptic(false)
                }
            }

            Box(
                modifier = interactivePadModifier,
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(
                                if (airMouseState.isMovingActive) {
                                    BleColors.Accent.copy(alpha = 0.22f)
                                } else {
                                    BleColors.SurfaceElevated
                                }
                            )
                            .border(
                                2.dp,
                                if (airMouseState.isMovingActive) BleColors.Accent else BleColors.Border,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                airMouseState.activationMode == AirMouseActivationMode.CONTINUOUS &&
                                    airMouseState.isMovingActive -> Icons.Rounded.Pause
                                airMouseState.activationMode == AirMouseActivationMode.CONTINUOUS ->
                                    Icons.Rounded.PlayArrow
                                else -> Icons.Rounded.ScreenRotation
                            },
                            contentDescription = null,
                            tint = if (airMouseState.isMovingActive) BleColors.Accent else BleColors.TextSecondary,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = when {
                            airMouseState.activationMode == AirMouseActivationMode.HOLD_TO_MOVE &&
                                airMouseState.isMovingActive -> "正在隔空控鼠 · 晃动手机移动光标"
                            airMouseState.activationMode == AirMouseActivationMode.HOLD_TO_MOVE ->
                                "按住此区域 · 挥动手机移动鼠标"
                            airMouseState.isMovingActive -> "持续飞鼠已开启 · 点击可暂停"
                            else -> "持续飞鼠已暂停 · 点击恢复"
                        },
                        color = if (airMouseState.isMovingActive) BleColors.Accent else BleColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "手腕左右偏航控制 X 轴 · 上下俯仰控制 Y 轴",
                        color = BleColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            EdgeScrollStrip(
                naturalScrolling = settings.naturalScrolling,
                onScrollWheel = { wheel -> hidController.moveMouse(0, 0, wheel = wheel) },
                modifier = Modifier
                    .width(44.dp)
                    .fillMaxHeight()
            )
        }

        // Sensitivity inline bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BleColors.SurfaceElevated)
                .border(1.dp, BleColors.Border, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "飞鼠灵敏度",
                color = BleColors.TextSecondary,
                fontSize = 12.sp
            )
            Slider(
                value = airMouseState.sensitivity,
                onValueChange = onSensitivityChange,
                valueRange = 0.4f..2.8f,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                colors = SliderDefaults.colors(
                    thumbColor = BleColors.Accent,
                    activeTrackColor = BleColors.Accent
                )
            )
            Text(
                text = "${((airMouseState.sensitivity * 10).roundToInt() / 10f)}x",
                color = BleColors.Accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Left / Middle / Right mouse buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HoldableMouseButton(
                label = "左键",
                onPressChanged = { pressed ->
                    hidController.setMouseButton(HidKeyCodes.MOUSE_LEFT, pressed)
                    if (pressed) onTriggerHaptic(false)
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            HoldableMouseButton(
                label = "中键",
                onPressChanged = { pressed ->
                    hidController.setMouseButton(HidKeyCodes.MOUSE_MIDDLE, pressed)
                    if (pressed) onTriggerHaptic(false)
                },
                modifier = Modifier
                    .width(72.dp)
                    .fillMaxHeight()
            )
            HoldableMouseButton(
                label = "右键",
                onPressChanged = { pressed ->
                    hidController.setMouseButton(HidKeyCodes.MOUSE_RIGHT, pressed)
                    if (pressed) onTriggerHaptic(true)
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}
