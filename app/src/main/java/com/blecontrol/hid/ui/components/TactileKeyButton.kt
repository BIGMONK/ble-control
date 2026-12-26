package com.blecontrol.hid.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.blecontrol.hid.ui.theme.BleColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Tactile key container that fires immediately on press, animates a subtle
 * physical press-down scale, and optionally auto-repeats while held.
 */
@Composable
fun TactilePressSurface(
    onTrigger: () -> Unit,
    modifier: Modifier = Modifier,
    repeatOnHold: Boolean = false,
    repeatInitialDelayMs: Long = 350L,
    repeatIntervalMs: Long = 65L,
    shape: Shape = RoundedCornerShape(10.dp),
    normalBackground: Color = BleColors.SurfaceCard,
    pressedBackground: Color = BleColors.Accent.copy(alpha = 0.24f),
    normalBorder: Color = BleColors.Border,
    pressedBorder: Color = BleColors.Accent,
    content: @Composable BoxScope.(pressed: Boolean) -> Unit
) {
    val latestTrigger by rememberUpdatedState(onTrigger)
    val latestRepeat by rememberUpdatedState(repeatOnHold)
    val scope = rememberCoroutineScope()
    var pressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = 900f),
        label = "keyScale"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(if (pressed) pressedBackground else normalBackground)
            .border(1.dp, if (pressed) pressedBorder else normalBorder, shape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    latestTrigger()
                    var repeatJob: Job? = null
                    if (latestRepeat) {
                        repeatJob = scope.launch {
                            delay(repeatInitialDelayMs)
                            while (isActive) {
                                latestTrigger()
                                delay(repeatIntervalMs)
                            }
                        }
                    }
                    try {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            if (event.changes.none { it.pressed }) {
                                break
                            }
                        }
                    } finally {
                        repeatJob?.cancel()
                        pressed = false
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        content(pressed)
    }
}
