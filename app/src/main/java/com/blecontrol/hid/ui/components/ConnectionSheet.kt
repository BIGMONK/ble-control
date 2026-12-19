package com.blecontrol.hid.ui.components

import android.bluetooth.BluetoothClass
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsBluetooth
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blecontrol.hid.hid.BondedDeviceUi
import com.blecontrol.hid.hid.ConnectionStatus
import com.blecontrol.hid.hid.HidConnectionState
import com.blecontrol.hid.ui.theme.BleColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BluetoothConnectionSheet(
    hidState: HidConnectionState,
    onDismiss: () -> Unit,
    onRequestPermissions: () -> Unit,
    onEnableBluetooth: () -> Unit,
    onMakeDiscoverable: () -> Unit,
    onOpenSystemBluetoothSettings: () -> Unit,
    onRefreshDevices: () -> Unit,
    onConnectDevice: (String) -> Unit,
    onDisconnect: () -> Unit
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
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "蓝牙设备连接",
                        style = MaterialTheme.typography.titleLarge,
                        color = BleColors.TextPrimary
                    )
                    Text(
                        text = if (hidState.isAppRegistered) {
                            "HID 服务已就绪 · 可连接电脑、平板、手机"
                        } else {
                            "状态：${hidState.status.label}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = BleColors.TextSecondary
                    )
                }
                IconButton(onClick = onRefreshDevices) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "刷新设备",
                        tint = BleColors.Accent
                    )
                }
            }

            if (!hidState.lastError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(BleColors.Danger.copy(alpha = 0.14f))
                        .border(1.dp, BleColors.Danger.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = hidState.lastError,
                        color = BleColors.TextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    if (!hidState.isAppRegistered) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onRefreshDevices,
                                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                    brush = SolidColor(BleColors.Accent)
                                )
                            ) {
                                Text("重试注册 HID", fontSize = 12.sp, color = BleColors.Accent)
                            }
                            OutlinedButton(
                                onClick = onOpenSystemBluetoothSettings,
                                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                    brush = SolidColor(BleColors.Border)
                                )
                            ) {
                                Text("重启蓝牙", fontSize = 12.sp, color = BleColors.TextPrimary)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick action buttons depending on state
            when (hidState.status) {
                ConnectionStatus.PERMISSION_REQUIRED -> {
                    Button(
                        onClick = onRequestPermissions,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = BleColors.Accent)
                    ) {
                        Text("授予蓝牙与通知权限")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                ConnectionStatus.BLUETOOTH_OFF -> {
                    Button(
                        onClick = onEnableBluetooth,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = BleColors.Accent)
                    ) {
                        Text("开启手机蓝牙")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                else -> Unit
            }

            // Pairing guidance card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(BleColors.SurfaceElevated)
                    .border(1.dp, BleColors.Border, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.BluetoothSearching,
                    contentDescription = null,
                    tint = BleColors.Accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "首次配对：点击下方「开放被发现」，然后在电脑/平板/手机的蓝牙设置中搜索并配对本机，之后在下方列表点击即可连接。",
                    color = BleColors.TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onMakeDiscoverable,
                    modifier = Modifier.weight(1f),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                        brush = SolidColor(BleColors.Accent.copy(alpha = 0.5f))
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("开放被发现", fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = onOpenSystemBluetoothSettings,
                    modifier = Modifier.weight(1f),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                        brush = SolidColor(BleColors.Border)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SettingsBluetooth,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("系统蓝牙", fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "已配对设备 (${hidState.bondedDevices.size})",
                style = MaterialTheme.typography.labelMedium,
                color = BleColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (hidState.bondedDevices.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(BleColors.SurfaceElevated)
                        .padding(vertical = 26.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "暂无已配对设备，请先在系统蓝牙中与电脑/平板/手机完成配对",
                        color = BleColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(hidState.bondedDevices, key = { it.address }) { device ->
                        BondedDeviceRow(
                            device = device,
                            isConnecting = hidState.status == ConnectionStatus.CONNECTING &&
                                hidState.connectedDeviceAddress == device.address,
                            onConnect = { onConnectDevice(device.address) },
                            onDisconnect = onDisconnect
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BondedDeviceRow(
    device: BondedDeviceUi,
    isConnecting: Boolean,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    val icon = when (device.majorDeviceClass) {
        BluetoothClass.Device.Major.COMPUTER -> Icons.Rounded.Computer
        BluetoothClass.Device.Major.PHONE -> Icons.Rounded.PhoneAndroid
        else -> Icons.Rounded.Devices
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (device.isConnected) {
                    BleColors.Connected.copy(alpha = 0.12f)
                } else {
                    BleColors.SurfaceElevated
                }
            )
            .border(
                width = 1.dp,
                color = if (device.isConnected) {
                    BleColors.Connected.copy(alpha = 0.5f)
                } else {
                    BleColors.Border
                },
                shape = RoundedCornerShape(14.dp)
            )
            .clickable {
                if (device.isConnected) onDisconnect() else onConnect()
            }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (device.isConnected) BleColors.Connected else BleColors.Accent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = device.name,
                    color = BleColors.TextPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Text(
                    text = device.address,
                    color = BleColors.TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        val actionText = when {
            device.isConnected -> "已连接 · 断开"
            isConnecting -> "连接中..."
            else -> "连接"
        }
        Text(
            text = actionText,
            color = if (device.isConnected) BleColors.Connected else BleColors.Accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
