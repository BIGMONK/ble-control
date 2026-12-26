package com.blecontrol.hid.hid

enum class ConnectionStatus(val label: String) {
    UNSUPPORTED("设备不支持蓝牙 HID"),
    BLUETOOTH_OFF("蓝牙未开启"),
    PERMISSION_REQUIRED("需要蓝牙权限"),
    REGISTERING("正在初始化蓝牙 HID..."),
    DISCONNECTED("未连接"),
    CONNECTING("正在连接..."),
    CONNECTED("已连接")
}

data class BondedDeviceUi(
    val name: String,
    val address: String,
    val majorDeviceClass: Int,
    val isConnected: Boolean
)

data class HidLedState(
    val numLock: Boolean = false,
    val capsLock: Boolean = false,
    val scrollLock: Boolean = false
)

data class HidConnectionState(
    val status: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val isAppRegistered: Boolean = false,
    val connectedDeviceName: String? = null,
    val connectedDeviceAddress: String? = null,
    val lastConnectedAddress: String? = null,
    val autoReconnect: Boolean = true,
    val bondedDevices: List<BondedDeviceUi> = emptyList(),
    val hostOs: HostOs = HostOs.WINDOWS,
    val ledState: HidLedState = HidLedState(),
    val activeModifiers: Int = 0,
    val activeMouseButtons: Int = 0,
    val lastError: String? = null
)
