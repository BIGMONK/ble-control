package com.blecontrol.hid.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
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
    onTriggerHaptic: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var showTvRemote by rememberSaveable { mutableStateOf(true) }

    fun tvConsumer(usage: Int, strong: Boolean = false) {
        hidController.sendConsumerTap(usage)
        onTriggerHaptic(strong)
    }

    fun tvKey(code: Int, strong: Boolean = false) {
        hidController.sendKeyTap(code)
        onTriggerHaptic(strong)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (!airMouseState.hasGyroscope) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(BleColors.Danger.copy(alpha = 0.14f))
                    .border(1.dp, BleColors.Danger.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "当前手机未检测到陀螺仪，可使用下方电视遥控按键或切换触控板。",
                    color = BleColors.TextPrimary,
                    fontSize = 12.sp
                )
            }
        }

        // Top mode selector + Calibration + TV Remote toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        color = if (selected) BleColors.Accent else BleColors.TextPrimary,
                        fontSize = 12.sp,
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
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CenterFocusStrong,
                    contentDescription = "零漂校准",
                    tint = BleColors.Accent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (airMouseState.isCalibrating) "校准中" else "校准",
                    color = BleColors.TextPrimary,
                    fontSize = 12.sp
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (showTvRemote) BleColors.Accent.copy(alpha = 0.18f)
                        else BleColors.SurfaceElevated
                    )
                    .border(
                        1.dp,
                        if (showTvRemote) BleColors.Accent else BleColors.Border,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        showTvRemote = !showTvRemote
                        onTriggerHaptic(false)
                    }
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tv,
                    contentDescription = "电视遥控面板",
                    tint = if (showTvRemote) BleColors.Accent else BleColors.TextSecondary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "TV",
                    color = if (showTvRemote) BleColors.Accent else BleColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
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
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.radialGradient(
                        colors = if (airMouseState.isMovingActive) {
                            listOf(BleColors.Accent.copy(alpha = 0.22f), BleColors.SurfaceElevated)
                        } else {
                            listOf(BleColors.SurfaceCard, BleColors.Surface)
                        }
                    )
                )
                .border(1.5.dp, activeGlow, RoundedCornerShape(22.dp))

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
                            .size(if (showTvRemote) 64.dp else 88.dp)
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
                            modifier = Modifier.size(if (showTvRemote) 28.dp else 36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(if (showTvRemote) 8.dp else 14.dp))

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
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )

                    if (!showTvRemote) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "手腕左右偏航控制 X 轴 · 上下俯仰控制 Y 轴",
                            color = BleColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            EdgeScrollStrip(
                naturalScrolling = settings.naturalScrolling,
                onScrollWheel = { wheel -> hidController.moveMouse(0, 0, wheel = wheel) },
                modifier = Modifier
                    .width(42.dp)
                    .fillMaxHeight()
            )
        }

        // Integrated Android TV Remote Deck
        AnimatedVisibility(visible = showTvRemote) {
            AndroidTvRemoteDeck(
                onPower = { tvConsumer(HidKeyCodes.CONSUMER_POWER, strong = true) },
                onHome = { tvConsumer(HidKeyCodes.CONSUMER_AC_HOME, strong = true) },
                onBack = { tvConsumer(HidKeyCodes.CONSUMER_AC_BACK) },
                onMenu = { tvConsumer(HidKeyCodes.CONSUMER_MENU) },
                onSearch = { tvConsumer(HidKeyCodes.CONSUMER_AC_SEARCH) },
                onUp = { tvKey(HidKeyCodes.KEY_UP) },
                onDown = { tvKey(HidKeyCodes.KEY_DOWN) },
                onLeft = { tvKey(HidKeyCodes.KEY_LEFT) },
                onRight = { tvKey(HidKeyCodes.KEY_RIGHT) },
                onOk = { tvKey(HidKeyCodes.KEY_ENTER, strong = true) },
                onVolumeUp = { tvConsumer(HidKeyCodes.CONSUMER_VOLUME_UP) },
                onVolumeDown = { tvConsumer(HidKeyCodes.CONSUMER_VOLUME_DOWN) },
                onMute = { tvConsumer(HidKeyCodes.CONSUMER_MUTE, strong = true) },
                onPlayPause = { tvConsumer(HidKeyCodes.CONSUMER_PLAY_PAUSE, strong = true) },
                onChannelUp = { tvConsumer(HidKeyCodes.CONSUMER_CHANNEL_INC) },
                onChannelDown = { tvConsumer(HidKeyCodes.CONSUMER_CHANNEL_DEC) }
            )
        }

        // Sensitivity inline bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(BleColors.SurfaceElevated)
                .border(1.dp, BleColors.Border, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "飞鼠灵敏度",
                color = BleColors.TextSecondary,
                fontSize = 11.sp
            )
            Slider(
                value = airMouseState.sensitivity,
                onValueChange = { airMouseEngine.setSensitivity(it) },
                valueRange = 0.4f..2.8f,
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .padding(horizontal = 6.dp),
                colors = SliderDefaults.colors(
                    thumbColor = BleColors.Accent,
                    activeTrackColor = BleColors.Accent
                )
            )
            Text(
                text = "${((airMouseState.sensitivity * 10).roundToInt() / 10f)}x",
                color = BleColors.Accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Left / Middle / Right mouse buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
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
                    .width(70.dp)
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

@Composable
private fun AndroidTvRemoteDeck(
    onPower: () -> Unit,
    onHome: () -> Unit,
    onBack: () -> Unit,
    onMenu: () -> Unit,
    onSearch: () -> Unit,
    onUp: () -> Unit,
    onDown: () -> Unit,
    onLeft: () -> Unit,
    onRight: () -> Unit,
    onOk: () -> Unit,
    onVolumeUp: () -> Unit,
    onVolumeDown: () -> Unit,
    onMute: () -> Unit,
    onPlayPause: () -> Unit,
    onChannelUp: () -> Unit,
    onChannelDown: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(BleColors.SurfaceElevated)
            .border(1.dp, BleColors.Border, RoundedCornerShape(18.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // System TV Keys Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TvTopPill(
                icon = Icons.Rounded.PowerSettingsNew,
                label = "电源",
                tint = BleColors.Danger,
                onClick = onPower,
                modifier = Modifier.weight(1f)
            )
            TvTopPill(
                icon = Icons.Rounded.Home,
                label = "主页",
                onClick = onHome,
                modifier = Modifier.weight(1f)
            )
            TvTopPill(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                label = "返回",
                onClick = onBack,
                modifier = Modifier.weight(1f)
            )
            TvTopPill(
                icon = Icons.Rounded.Menu,
                label = "菜单",
                onClick = onMenu,
                modifier = Modifier.weight(1f)
            )
            TvTopPill(
                icon = Icons.Rounded.Search,
                label = "搜索",
                onClick = onSearch,
                modifier = Modifier.weight(1f)
            )
        }

        // D-Pad + Volume/Channel/Playback Cluster
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Compact TV D-Pad
            Box(
                modifier = Modifier
                    .size(144.dp)
                    .clip(CircleShape)
                    .background(BleColors.SurfaceCard)
                    .border(1.dp, BleColors.Border, CircleShape)
            ) {
                TvDPadArrow(
                    icon = Icons.Rounded.KeyboardArrowUp,
                    desc = "上",
                    onClick = onUp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 4.dp)
                )
                TvDPadArrow(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    desc = "下",
                    onClick = onDown,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                )
                TvDPadArrow(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    desc = "左",
                    onClick = onLeft,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 4.dp)
                )
                TvDPadArrow(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    desc = "右",
                    onClick = onRight,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp)
                )

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(BleColors.Accent.copy(alpha = 0.22f))
                        .border(1.2.dp, BleColors.Accent, CircleShape)
                        .clickable(onClick = onOk),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "OK",
                        color = BleColors.Accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Right: Volume / Channel Rockers + Mute / Play-Pause
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Volume Rocker (VOL+ / VOL-)
                TvRockerColumn(
                    topIcon = Icons.AutoMirrored.Rounded.VolumeUp,
                    topLabel = "音量+",
                    onTopClick = onVolumeUp,
                    bottomIcon = Icons.AutoMirrored.Rounded.VolumeDown,
                    bottomLabel = "音量-",
                    onBottomClick = onVolumeDown,
                    modifier = Modifier.weight(1f)
                )

                // Channel / Media Rocker (CH+ / CH-)
                TvRockerColumn(
                    topIcon = Icons.Rounded.KeyboardArrowUp,
                    topLabel = "频道+",
                    onTopClick = onChannelUp,
                    bottomIcon = Icons.Rounded.KeyboardArrowDown,
                    bottomLabel = "频道-",
                    onBottomClick = onChannelDown,
                    modifier = Modifier.weight(1f)
                )

                // Mute & Play/Pause Column
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TvActionTile(
                        icon = Icons.AutoMirrored.Rounded.VolumeOff,
                        label = "静音",
                        onClick = onMute,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                    TvActionTile(
                        icon = Icons.Rounded.PlayArrow,
                        label = "播/停",
                        onClick = onPlayPause,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun TvTopPill(
    icon: ImageVector,
    label: String,
    tint: androidx.compose.ui.graphics.Color = BleColors.Accent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BleColors.SurfaceCard)
            .border(1.dp, BleColors.Border, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, color = BleColors.TextPrimary, fontSize = 10.sp)
    }
}

@Composable
private fun TvDPadArrow(
    icon: ImageVector,
    desc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = BleColors.TextPrimary,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun TvRockerColumn(
    topIcon: ImageVector,
    topLabel: String,
    onTopClick: () -> Unit,
    bottomIcon: ImageVector,
    bottomLabel: String,
    onBottomClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(14.dp))
            .background(BleColors.SurfaceCard)
            .border(1.dp, BleColors.Border, RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clickable(onClick = onTopClick),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = topIcon,
                contentDescription = topLabel,
                tint = BleColors.Accent,
                modifier = Modifier.size(18.dp)
            )
            Text(text = topLabel, color = BleColors.TextPrimary, fontSize = 10.sp)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BleColors.Border)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clickable(onClick = onBottomClick),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = bottomIcon,
                contentDescription = bottomLabel,
                tint = BleColors.Accent,
                modifier = Modifier.size(18.dp)
            )
            Text(text = bottomLabel, color = BleColors.TextPrimary, fontSize = 10.sp)
        }
    }
}

@Composable
private fun TvActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BleColors.SurfaceCard)
            .border(1.dp, BleColors.Border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = BleColors.Accent,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, color = BleColors.TextPrimary, fontSize = 10.sp)
    }
}
