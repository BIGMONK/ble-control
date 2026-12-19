package com.blecontrol.hid.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.TabletMac
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Window
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blecontrol.hid.hid.ConnectionStatus
import com.blecontrol.hid.hid.HidConnectionState
import com.blecontrol.hid.hid.HostOs
import com.blecontrol.hid.ui.theme.BleColors

@Composable
fun TopStatusBar(
    hidState: HidConnectionState,
    onOpenConnectionSheet: () -> Unit,
    onSelectHostOs: (HostOs) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dotColor by animateColorAsState(
        targetValue = when (hidState.status) {
            ConnectionStatus.CONNECTED -> BleColors.Connected
            ConnectionStatus.CONNECTING, ConnectionStatus.REGISTERING -> BleColors.Connecting
            ConnectionStatus.UNSUPPORTED, ConnectionStatus.BLUETOOTH_OFF,
            ConnectionStatus.PERMISSION_REQUIRED -> BleColors.Danger
            ConnectionStatus.DISCONNECTED -> BleColors.TextSecondary
        },
        label = "statusDot"
    )

    var showOsMenu by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Bluetooth connection status pill
        Row(
            modifier = Modifier
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(50))
                .background(BleColors.SurfaceElevated)
                .border(
                    width = 1.dp,
                    color = if (hidState.status == ConnectionStatus.CONNECTED) {
                        BleColors.Connected.copy(alpha = 0.45f)
                    } else {
                        BleColors.Border
                    },
                    shape = RoundedCornerShape(50)
                )
                .clickable(onClick = onOpenConnectionSheet)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = if (hidState.status == ConnectionStatus.CONNECTED) {
                    Icons.Rounded.BluetoothConnected
                } else {
                    Icons.Rounded.Bluetooth
                },
                contentDescription = null,
                tint = if (hidState.status == ConnectionStatus.CONNECTED) {
                    BleColors.Connected
                } else {
                    BleColors.Accent
                },
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            val label = if (hidState.status == ConnectionStatus.CONNECTED &&
                !hidState.connectedDeviceName.isNullOrBlank()
            ) {
                hidState.connectedDeviceName
            } else {
                hidState.status.label
            }
            Text(
                text = label,
                color = BleColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right: Target OS selector + Settings button
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(BleColors.SurfaceElevated)
                        .border(1.dp, BleColors.Border, RoundedCornerShape(12.dp))
                        .clickable { showOsMenu = true }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = hostOsIcon(hidState.hostOs),
                        contentDescription = "目标系统",
                        tint = BleColors.Accent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = shortOsLabel(hidState.hostOs),
                        color = BleColors.TextPrimary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                DropdownMenu(
                    expanded = showOsMenu,
                    onDismissRequest = { showOsMenu = false },
                    containerColor = BleColors.SurfaceElevated
                ) {
                    HostOs.entries.forEach { os ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = os.displayName,
                                    color = if (os == hidState.hostOs) {
                                        BleColors.Accent
                                    } else {
                                        BleColors.TextPrimary
                                    }
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = hostOsIcon(os),
                                    contentDescription = null,
                                    tint = if (os == hidState.hostOs) {
                                        BleColors.Accent
                                    } else {
                                        BleColors.TextSecondary
                                    }
                                )
                            },
                            onClick = {
                                onSelectHostOs(os)
                                showOsMenu = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "控制设置",
                    tint = BleColors.TextSecondary
                )
            }
        }
    }
}

private fun hostOsIcon(os: HostOs) = when (os) {
    HostOs.WINDOWS -> Icons.Rounded.Window
    HostOs.MACOS -> Icons.Rounded.LaptopMac
    HostOs.ANDROID -> Icons.Rounded.PhoneAndroid
    HostOs.IPADOS -> Icons.Rounded.TabletMac
}

private fun shortOsLabel(os: HostOs) = when (os) {
    HostOs.WINDOWS -> "Win"
    HostOs.MACOS -> "Mac"
    HostOs.ANDROID -> "Android"
    HostOs.IPADOS -> "iPad/iOS"
}
