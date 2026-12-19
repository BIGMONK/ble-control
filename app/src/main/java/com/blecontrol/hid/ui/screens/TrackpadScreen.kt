package com.blecontrol.hid.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blecontrol.hid.hid.HidController
import com.blecontrol.hid.hid.HidKeyCodes
import com.blecontrol.hid.hid.SystemShortcut
import com.blecontrol.hid.input.PointerCurve
import com.blecontrol.hid.input.SubpixelAccumulator
import com.blecontrol.hid.ui.ControlSettings
import com.blecontrol.hid.ui.theme.BleColors
import kotlin.math.abs
import kotlin.math.hypot

@Composable
fun TrackpadScreen(
    hidController: HidController,
    settings: ControlSettings,
    onTriggerHaptic: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val currentSettings by rememberUpdatedState(settings)

    var dragLock by remember { mutableStateOf(false) }
    var gestureHint by remember { mutableStateOf("单指移动/点击 · 双指滚动/右键 · 三指手势") }
    var activeTouchPoint by remember { mutableStateOf<Offset?>(null) }

    val accumulator = remember { SubpixelAccumulator() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Quick action bar above trackpad
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrackpadQuickChip(
                icon = if (dragLock) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                label = if (dragLock) "拖拽已锁定" else "拖拽锁定",
                active = dragLock,
                onClick = {
                    dragLock = !dragLock
                    hidController.setMouseButton(HidKeyCodes.MOUSE_LEFT, dragLock)
                    onTriggerHaptic(true)
                },
                modifier = Modifier.weight(1.2f)
            )
            TrackpadQuickChip(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                label = "后退",
                active = false,
                onClick = {
                    hidController.sendShortcut(SystemShortcut.BROWSER_BACK)
                    onTriggerHaptic(false)
                },
                modifier = Modifier.weight(0.85f)
            )
            TrackpadQuickChip(
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                label = "前进",
                active = false,
                onClick = {
                    hidController.sendShortcut(SystemShortcut.BROWSER_FORWARD)
                    onTriggerHaptic(false)
                },
                modifier = Modifier.weight(0.85f)
            )
        }

        // Main Trackpad Surface + Right Edge Quick Scroll Strip
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(BleColors.SurfaceElevated, BleColors.Surface)
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = if (activeTouchPoint != null) {
                            BleColors.Accent.copy(alpha = 0.55f)
                        } else {
                            BleColors.Border
                        },
                        shape = RoundedCornerShape(22.dp)
                    )
                    .pointerInput(Unit) {
                        var lastTapUpMs = 0L
                        var lastTapPos = Offset.Zero

                        awaitEachGesture {
                            val firstDown = awaitFirstDown(requireUnconsumed = false)
                            val gestureStartMs = System.currentTimeMillis()
                            var maxPointers = 1
                            var totalTravel = 0f
                            var threeFingerAccumX = 0f
                            var threeFingerAccumY = 0f
                            var threeFingerTriggered = false
                            var scrollAccumX = 0f
                            var scrollAccumY = 0f
                            var isDoubleTapDrag = false

                            if (!dragLock &&
                                (gestureStartMs - lastTapUpMs) < 260L &&
                                hypot(
                                    firstDown.position.x - lastTapPos.x,
                                    firstDown.position.y - lastTapPos.y
                                ) < 64f
                            ) {
                                isDoubleTapDrag = true
                                hidController.setMouseButton(HidKeyCodes.MOUSE_LEFT, true)
                                gestureHint = "双击拖拽中..."
                            }

                            accumulator.reset()
                            activeTouchPoint = firstDown.position

                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Main)
                                val activePointers = event.changes.filter { it.pressed }
                                if (activePointers.isEmpty()) {
                                    val upPos = event.changes.firstOrNull()?.position ?: lastTapPos
                                    val elapsed = System.currentTimeMillis() - gestureStartMs

                                    if (isDoubleTapDrag) {
                                        hidController.setMouseButton(HidKeyCodes.MOUSE_LEFT, false)
                                    } else if (elapsed < 240L && totalTravel < 16f) {
                                        when (maxPointers) {
                                            1 -> {
                                                hidController.clickMouse(HidKeyCodes.MOUSE_LEFT)
                                                onTriggerHaptic(false)
                                                lastTapUpMs = System.currentTimeMillis()
                                                lastTapPos = upPos
                                                gestureHint = "左键单击"
                                            }
                                            2 -> {
                                                hidController.clickMouse(HidKeyCodes.MOUSE_RIGHT)
                                                onTriggerHaptic(true)
                                                gestureHint = "双指右键"
                                            }
                                            else -> {
                                                hidController.clickMouse(HidKeyCodes.MOUSE_MIDDLE)
                                                onTriggerHaptic(true)
                                                gestureHint = "三指中键"
                                            }
                                        }
                                    } else {
                                        gestureHint = "单指移动/点击 · 双指滚动/右键 · 三指手势"
                                    }
                                    activeTouchPoint = null
                                    break
                                }

                                if (activePointers.size > maxPointers) {
                                    maxPointers = activePointers.size
                                }

                                val avgPos = activePointers.fold(Offset.Zero) { acc, c ->
                                    acc + c.position
                                } / activePointers.size.toFloat()
                                activeTouchPoint = avgPos

                                // Calculate average delta for currently active pointers that did not just appear
                                val movedPointers = activePointers.filter {
                                    !it.changedToDownIgnoreConsumed() && !it.changedToUpIgnoreConsumed()
                                }
                                val avgDelta = if (movedPointers.isNotEmpty()) {
                                    movedPointers.fold(Offset.Zero) { acc, c ->
                                        acc + c.positionChange()
                                    } / movedPointers.size.toFloat()
                                } else {
                                    Offset.Zero
                                }

                                totalTravel += hypot(avgDelta.x, avgDelta.y)

                                when (activePointers.size) {
                                    1 -> {
                                        if (maxPointers == 1 && (avgDelta.x != 0f || avgDelta.y != 0f)) {
                                            val (sx, sy) = PointerCurve.scaleTrackpadDelta(
                                                dx = avgDelta.x,
                                                dy = avgDelta.y,
                                                sensitivity = currentSettings.trackpadSensitivity,
                                                pointerAcceleration = currentSettings.pointerAcceleration
                                            )
                                            val (dx, dy) = accumulator.accumulate(sx, sy)
                                            if (dx != 0 || dy != 0) {
                                                hidController.moveMouse(dx, dy)
                                            }
                                        }
                                    }
                                    2 -> {
                                        gestureHint = "双指滚动"
                                        val dirSign = if (currentSettings.naturalScrolling) 1f else -1f
                                        scrollAccumY += avgDelta.y * dirSign
                                        scrollAccumX += avgDelta.x * dirSign
                                        val (wheelSteps, remY) = PointerCurve.smoothScrollSteps(scrollAccumY, 26f)
                                        val (panSteps, remX) = PointerCurve.smoothScrollSteps(scrollAccumX, 34f)
                                        scrollAccumY = remY
                                        scrollAccumX = remX
                                        if (wheelSteps != 0 || panSteps != 0) {
                                            hidController.moveMouse(0, 0, wheel = wheelSteps, pan = -panSteps)
                                        }
                                    }
                                    else -> {
                                        threeFingerAccumX += avgDelta.x
                                        threeFingerAccumY += avgDelta.y
                                        if (!threeFingerTriggered) {
                                            when {
                                                threeFingerAccumY < -85f -> {
                                                    threeFingerTriggered = true
                                                    hidController.sendShortcut(SystemShortcut.TASK_VIEW)
                                                    onTriggerHaptic(true)
                                                    gestureHint = "三指上滑：多任务视图"
                                                }
                                                threeFingerAccumY > 85f -> {
                                                    threeFingerTriggered = true
                                                    hidController.sendShortcut(SystemShortcut.DESKTOP)
                                                    onTriggerHaptic(true)
                                                    gestureHint = "三指下滑：显示桌面"
                                                }
                                                threeFingerAccumX < -95f -> {
                                                    threeFingerTriggered = true
                                                    hidController.sendShortcut(SystemShortcut.WORKSPACE_RIGHT)
                                                    onTriggerHaptic(true)
                                                    gestureHint = "三指左滑：下一工作区"
                                                }
                                                threeFingerAccumX > 95f -> {
                                                    threeFingerTriggered = true
                                                    hidController.sendShortcut(SystemShortcut.WORKSPACE_LEFT)
                                                    onTriggerHaptic(true)
                                                    gestureHint = "三指右滑：上一工作区"
                                                }
                                            }
                                        }
                                    }
                                }

                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
            ) {
                // Subtle dot grid + live touch glow
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 28.dp.toPx()
                    val dotColor = Color(0xFF2B3A55).copy(alpha = 0.45f)
                    var x = step
                    while (x < size.width) {
                        var y = step
                        while (y < size.height) {
                            drawCircle(color = dotColor, radius = 1.4.dp.toPx(), center = Offset(x, y))
                            y += step
                        }
                        x += step
                    }

                    activeTouchPoint?.let { pos ->
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    BleColors.Accent.copy(alpha = 0.32f),
                                    Color.Transparent
                                ),
                                center = pos,
                                radius = 56.dp.toPx()
                            ),
                            radius = 56.dp.toPx(),
                            center = pos
                        )
                        drawCircle(
                            color = BleColors.Accent,
                            radius = 6.dp.toPx(),
                            center = pos
                        )
                    }
                }

                // Subtle hint at top center of trackpad
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = BleColors.TextSecondary.copy(alpha = 0.6f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = gestureHint,
                        color = BleColors.TextSecondary.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }
            }

            // Dedicated Edge Vertical Scroll Strip (single-finger effortless scroll)
            EdgeScrollStrip(
                naturalScrolling = settings.naturalScrolling,
                onScrollWheel = { wheel -> hidController.moveMouse(0, 0, wheel = wheel) },
                modifier = Modifier
                    .width(42.dp)
                    .fillMaxHeight()
            )
        }

        // Physical Left / Middle / Right Mouse Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HoldableMouseButton(
                label = "左键",
                onPressChanged = { pressed ->
                    if (!dragLock) {
                        hidController.setMouseButton(HidKeyCodes.MOUSE_LEFT, pressed)
                    } else if (pressed) {
                        dragLock = false
                        hidController.setMouseButton(HidKeyCodes.MOUSE_LEFT, false)
                    }
                    if (pressed) view.let { onTriggerHaptic(false) }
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

@Composable
fun EdgeScrollStrip(
    naturalScrolling: Boolean,
    onScrollWheel: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentNatural by rememberUpdatedState(naturalScrolling)
    var scrollAccum by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(BleColors.SurfaceElevated)
            .border(1.dp, BleColors.Border, RoundedCornerShape(18.dp))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = { scrollAccum = 0f },
                    onDragCancel = { scrollAccum = 0f }
                ) { change, dragAmount ->
                    change.consume()
                    val sign = if (currentNatural) 1f else -1f
                    scrollAccum += dragAmount.y * sign
                    val (steps, rem) = PointerCurve.smoothScrollSteps(scrollAccum, 24f)
                    scrollAccum = rem
                    if (steps != 0) {
                        onScrollWheel(steps)
                    }
                }
            }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("▲", color = BleColors.TextSecondary, fontSize = 10.sp)
        Icon(
            imageVector = Icons.Rounded.DragIndicator,
            contentDescription = "滚轮条",
            tint = BleColors.Accent.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp)
        )
        Text("滚\n轮", color = BleColors.TextSecondary, fontSize = 10.sp, lineHeight = 13.sp)
        Text("▼", color = BleColors.TextSecondary, fontSize = 10.sp)
    }
}

@Composable
fun HoldableMouseButton(
    label: String,
    onPressChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (pressed) BleColors.Accent.copy(alpha = 0.22f) else BleColors.SurfaceElevated
            )
            .border(
                width = 1.dp,
                color = if (pressed) BleColors.Accent else BleColors.Border,
                shape = RoundedCornerShape(16.dp)
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPressChanged(true)
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        if (event.changes.none { it.pressed }) {
                            pressed = false
                            onPressChanged(false)
                            break
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (pressed) BleColors.Accent else BleColors.TextPrimary,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun TrackpadQuickChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) BleColors.Accent.copy(alpha = 0.2f) else BleColors.SurfaceElevated)
            .border(
                1.dp,
                if (active) BleColors.Accent else BleColors.Border,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) BleColors.Accent else BleColors.TextSecondary,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            color = if (active) BleColors.Accent else BleColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
