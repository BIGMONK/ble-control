package com.blecontrol.hid.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blecontrol.hid.hid.HidController
import com.blecontrol.hid.hid.HidKeyCodes
import com.blecontrol.hid.hid.SystemShortcut
import com.blecontrol.hid.ui.components.TactilePressSurface
import com.blecontrol.hid.ui.theme.BleColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MediaScreen(
    hidController: HidController,
    isPlaying: Boolean,
    isMuted: Boolean,
    onTogglePlayPause: (sendHid: Boolean) -> Unit,
    onToggleMute: (sendHid: Boolean) -> Unit,
    onTriggerHaptic: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    fun consumer(usage: Int) {
        hidController.sendConsumerTap(usage)
        onTriggerHaptic(false)
    }

    fun key(code: Int) {
        hidController.sendKeyTap(code)
        onTriggerHaptic(false)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // System Quick Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MediaMiniTile(Icons.Rounded.Lock, "锁屏", Modifier.weight(1f)) {
                hidController.sendShortcut(SystemShortcut.LOCK_SCREEN)
                onTriggerHaptic(true)
            }
            MediaMiniTile(Icons.Rounded.CameraAlt, "截图", Modifier.weight(1f)) {
                hidController.sendShortcut(SystemShortcut.SCREENSHOT)
                onTriggerHaptic(true)
            }
            MediaMiniTile(Icons.Rounded.ViewCarousel, "多任务", Modifier.weight(1f)) {
                hidController.sendShortcut(SystemShortcut.TASK_VIEW)
                onTriggerHaptic(false)
            }
            MediaMiniTile(Icons.Rounded.DesktopWindows, "桌面", Modifier.weight(1f)) {
                hidController.sendShortcut(SystemShortcut.DESKTOP)
                onTriggerHaptic(false)
            }
        }

        // Circular D-Pad + Side Navigation Buttons
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(BleColors.SurfaceElevated)
                .border(1.dp, BleColors.Border, RoundedCornerShape(24.dp))
                .padding(14.dp)
        ) {
            RemoteCircleButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                label = "返回",
                onClick = { consumer(HidKeyCodes.CONSUMER_AC_BACK) },
                modifier = Modifier.align(Alignment.TopStart)
            )
            RemoteCircleButton(
                icon = Icons.Rounded.Home,
                label = "主页",
                onClick = { consumer(HidKeyCodes.CONSUMER_AC_HOME) },
                modifier = Modifier.align(Alignment.TopEnd)
            )
            RemoteCircleButton(
                icon = Icons.Rounded.Search,
                label = "搜索",
                onClick = { consumer(HidKeyCodes.CONSUMER_AC_SEARCH) },
                modifier = Modifier.align(Alignment.BottomStart)
            )
            RemoteTextCircleButton(
                text = "ESC",
                onClick = { key(HidKeyCodes.KEY_ESC) },
                modifier = Modifier.align(Alignment.BottomEnd)
            )

            // Center D-Pad Ring (supports hold-to-repeat on directional arrows)
            Box(
                modifier = Modifier
                    .size(214.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(BleColors.SurfaceCard)
                    .border(1.5.dp, BleColors.Border, CircleShape)
            ) {
                DPadButton(
                    icon = Icons.Rounded.KeyboardArrowUp,
                    contentDesc = "上",
                    onClick = { key(HidKeyCodes.KEY_UP) },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                )
                DPadButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDesc = "下",
                    onClick = { key(HidKeyCodes.KEY_DOWN) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                )
                DPadButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDesc = "左",
                    onClick = { key(HidKeyCodes.KEY_LEFT) },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 8.dp)
                )
                DPadButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDesc = "右",
                    onClick = { key(HidKeyCodes.KEY_RIGHT) },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                )

                TactilePressSurface(
                    onTrigger = {
                        key(HidKeyCodes.KEY_ENTER)
                        onTriggerHaptic(true)
                    },
                    shape = CircleShape,
                    normalBackground = BleColors.Accent.copy(alpha = 0.22f),
                    normalBorder = BleColors.Accent,
                    modifier = Modifier
                        .size(78.dp)
                        .align(Alignment.Center)
                ) {
                    Text(
                        text = "OK",
                        color = BleColors.Accent,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Media Playback Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(BleColors.SurfaceElevated)
                .border(1.dp, BleColors.Border, RoundedCornerShape(18.dp))
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MediaTransportButton(Icons.Rounded.SkipPrevious, "上一曲") {
                consumer(HidKeyCodes.CONSUMER_PREV_TRACK)
            }
            MediaTransportButton(Icons.Rounded.FastRewind, "快退", repeatOnHold = true) {
                consumer(HidKeyCodes.CONSUMER_REWIND)
            }
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(
                        if (isPlaying) BleColors.Connected.copy(alpha = 0.22f)
                        else BleColors.Accent
                    )
                    .border(
                        width = if (isPlaying) 1.5.dp else 0.dp,
                        color = if (isPlaying) BleColors.Connected else BleColors.Accent,
                        shape = CircleShape
                    )
                    .combinedClickable(
                        onClick = {
                            onTogglePlayPause(true)
                            onTriggerHaptic(true)
                        },
                        onLongClick = {
                            onTogglePlayPause(false)
                            onTriggerHaptic(true)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) {
                        "播放中（点击暂停，长按可校准状态）"
                    } else {
                        "已暂停（点击播放，长按可校准状态）"
                    },
                    tint = if (isPlaying) BleColors.Connected else BleColors.Background,
                    modifier = Modifier.size(32.dp)
                )
            }
            MediaTransportButton(Icons.Rounded.FastForward, "快进", repeatOnHold = true) {
                consumer(HidKeyCodes.CONSUMER_FAST_FORWARD)
            }
            MediaTransportButton(Icons.Rounded.SkipNext, "下一曲") {
                consumer(HidKeyCodes.CONSUMER_NEXT_TRACK)
            }
            MediaTransportButton(Icons.Rounded.Stop, "停止") {
                consumer(HidKeyCodes.CONSUMER_STOP)
            }
        }

        // Volume & Brightness Row (volume/brightness support hold-to-repeat)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MediaMiniTile(
                icon = Icons.AutoMirrored.Rounded.VolumeOff,
                label = if (isMuted) "已静音" else "静音",
                active = isMuted,
                modifier = Modifier.weight(1f)
            ) {
                onToggleMute(true)
                onTriggerHaptic(true)
            }
            MediaMiniTile(
                icon = Icons.AutoMirrored.Rounded.VolumeDown,
                label = "音量-",
                repeatOnHold = true,
                modifier = Modifier.weight(1f)
            ) {
                consumer(HidKeyCodes.CONSUMER_VOLUME_DOWN)
            }
            MediaMiniTile(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                label = "音量+",
                repeatOnHold = true,
                modifier = Modifier.weight(1f)
            ) {
                consumer(HidKeyCodes.CONSUMER_VOLUME_UP)
            }
            MediaMiniTile(
                icon = Icons.Rounded.BrightnessLow,
                label = "亮度-",
                repeatOnHold = true,
                modifier = Modifier.weight(1f)
            ) {
                consumer(HidKeyCodes.CONSUMER_BRIGHTNESS_DOWN)
            }
            MediaMiniTile(
                icon = Icons.Rounded.BrightnessHigh,
                label = "亮度+",
                repeatOnHold = true,
                modifier = Modifier.weight(1f)
            ) {
                consumer(HidKeyCodes.CONSUMER_BRIGHTNESS_UP)
            }
        }
    }
}

@Composable
private fun MediaMiniTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    repeatOnHold: Boolean = false,
    onClick: () -> Unit
) {
    TactilePressSurface(
        onTrigger = onClick,
        repeatOnHold = repeatOnHold,
        repeatInitialDelayMs = 300L,
        repeatIntervalMs = 110L,
        shape = RoundedCornerShape(14.dp),
        normalBackground = if (active) BleColors.Accent.copy(alpha = 0.2f) else BleColors.SurfaceElevated,
        normalBorder = if (active) BleColors.Accent else BleColors.Border,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = BleColors.Accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = if (active) BleColors.Accent else BleColors.TextPrimary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun MediaTransportButton(
    icon: ImageVector,
    contentDesc: String,
    repeatOnHold: Boolean = false,
    onClick: () -> Unit
) {
    TactilePressSurface(
        onTrigger = onClick,
        repeatOnHold = repeatOnHold,
        repeatInitialDelayMs = 300L,
        repeatIntervalMs = 140L,
        shape = CircleShape,
        normalBackground = BleColors.SurfaceCard,
        normalBorder = BleColors.Border,
        modifier = Modifier.size(44.dp)
    ) { pressed ->
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = if (pressed) BleColors.Accent else BleColors.TextPrimary,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun DPadButton(
    icon: ImageVector,
    contentDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TactilePressSurface(
        onTrigger = onClick,
        repeatOnHold = true,
        repeatInitialDelayMs = 320L,
        repeatIntervalMs = 95L,
        shape = CircleShape,
        normalBackground = BleColors.SurfaceCard,
        normalBorder = BleColors.SurfaceCard,
        modifier = modifier.size(54.dp)
    ) { pressed ->
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = if (pressed) BleColors.Accent else BleColors.TextPrimary,
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
private fun RemoteCircleButton(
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
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = BleColors.TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, color = BleColors.TextSecondary, fontSize = 10.sp)
    }
}

@Composable
private fun RemoteTextCircleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BleColors.SurfaceCard)
            .border(1.dp, BleColors.Border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = BleColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
