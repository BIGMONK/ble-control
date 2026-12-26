package com.blecontrol.hid.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blecontrol.hid.ui.ControlSettings
import com.blecontrol.hid.ui.theme.AppThemeMode
import com.blecontrol.hid.ui.theme.BleColors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: ControlSettings,
    airMouseSensitivity: Float,
    autoReconnect: Boolean,
    onDismiss: () -> Unit,
    onTrackpadSensitivityChange: (Float) -> Unit,
    onAirMouseSensitivityChange: (Float) -> Unit,
    onPointerAccelerationChange: (Boolean) -> Unit,
    onNaturalScrollingChange: (Boolean) -> Unit,
    onHapticChange: (Boolean) -> Unit,
    onVolumePptChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onAutoReconnectChange: (Boolean) -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BleColors.Surface,
        contentColor = BleColors.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "触控与遥控设置",
                style = MaterialTheme.typography.titleLarge,
                color = BleColors.TextPrimary
            )

            // Theme selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("界面主题", fontSize = 14.sp, color = BleColors.TextPrimary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppThemeMode.entries.forEach { mode ->
                        val selected = settings.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) BleColors.Accent.copy(alpha = 0.18f)
                                    else BleColors.SurfaceCard
                                )
                                .border(
                                    1.dp,
                                    if (selected) BleColors.Accent else BleColors.Border,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onThemeModeChange(mode) }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                color = if (selected) BleColors.Accent else BleColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("触控板灵敏度", fontSize = 14.sp)
                    Text(
                        "${((settings.trackpadSensitivity * 10).roundToInt() / 10f)}x",
                        color = BleColors.Accent,
                        fontSize = 14.sp
                    )
                }
                Slider(
                    value = settings.trackpadSensitivity,
                    onValueChange = onTrackpadSensitivityChange,
                    valueRange = 0.5f..2.8f,
                    colors = SliderDefaults.colors(
                        thumbColor = BleColors.Accent,
                        activeTrackColor = BleColors.Accent
                    )
                )
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("飞鼠灵敏度", fontSize = 14.sp)
                    Text(
                        "${((airMouseSensitivity * 10).roundToInt() / 10f)}x",
                        color = BleColors.Accent,
                        fontSize = 14.sp
                    )
                }
                Slider(
                    value = airMouseSensitivity,
                    onValueChange = onAirMouseSensitivityChange,
                    valueRange = 0.4f..2.8f,
                    colors = SliderDefaults.colors(
                        thumbColor = BleColors.Accent,
                        activeTrackColor = BleColors.Accent
                    )
                )
            }

            SettingToggleRow(
                title = "启动自动回连上次设备",
                subtitle = "HID 就绪后自动尝试连接最近一次配对主机",
                checked = autoReconnect,
                onCheckedChange = onAutoReconnectChange
            )

            SettingToggleRow(
                title = "指针加速",
                subtitle = "慢滑精准微调，快滑大跨度移动",
                checked = settings.pointerAcceleration,
                onCheckedChange = onPointerAccelerationChange
            )

            SettingToggleRow(
                title = "自然滚动",
                subtitle = "开启后双指滚动方向与 Mac/手机一致",
                checked = settings.naturalScrolling,
                onCheckedChange = onNaturalScrollingChange
            )

            SettingToggleRow(
                title = "按键震动反馈",
                subtitle = "点击鼠标键、虚拟键盘或手势时提供轻触震动",
                checked = settings.hapticEnabled,
                onCheckedChange = onHapticChange
            )

            SettingToggleRow(
                title = "PPT 模式音量键翻页",
                subtitle = "演讲时可直接用手机物理音量键上下翻页",
                checked = settings.volumeKeysForPpt,
                onCheckedChange = onVolumePptChange
            )

            SettingToggleRow(
                title = "屏幕常亮",
                subtitle = "使用触控板、飞鼠或遥控时保持屏幕不自动熄灭",
                checked = settings.keepScreenOn,
                onCheckedChange = onKeepScreenOnChange
            )

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, color = BleColors.TextPrimary, fontSize = 14.sp)
            Text(text = subtitle, color = BleColors.TextSecondary, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = BleColors.Background,
                checkedTrackColor = BleColors.Accent
            )
        )
    }
}
