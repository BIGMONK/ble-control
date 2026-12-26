package com.blecontrol.hid.hid

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

class HidController(private val appContext: Context) {

    private val prefs = appContext.getSharedPreferences("ble_control_prefs", Context.MODE_PRIVATE)

    private val bluetoothManager: BluetoothManager? =
        appContext.getSystemService(BluetoothManager::class.java)
    private val bluetoothAdapter: BluetoothAdapter?
        get() = bluetoothManager?.adapter

    private val hidExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "BleControl-HID-Tx").apply { isDaemon = true }
    }
    private val callbackExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "BleControl-HID-Cb").apply { isDaemon = true }
    }

    private val _state = MutableStateFlow(
        HidConnectionState(
            lastConnectedAddress = prefs.getString("last_device_address", null),
            autoReconnect = prefs.getBoolean("auto_reconnect", true)
        )
    )
    val state: StateFlow<HidConnectionState> = _state.asStateFlow()

    @Volatile
    private var hidDeviceProxy: BluetoothHidDevice? = null

    @Volatile
    private var activeDevice: BluetoothDevice? = null

    private val isProxyRequested = AtomicBoolean(false)
    private val isRegisteringApp = AtomicBoolean(false)
    private val hasAttemptedAutoReconnect = AtomicBoolean(false)
    private val packetsSentCounter = AtomicLong(0L)

    // Track active mouse buttons and keyboard modifiers so simultaneous inputs compose cleanly
    private var pressedMouseButtons: Int = 0
    private var stickyModifiers: Int = 0
    private val pressedKeys = LinkedHashSet<Int>()

    private val serviceListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            Log.i(TAG, "onServiceConnected profile=$profile proxy=$proxy")
            if (profile == BluetoothProfile.HID_DEVICE && proxy is BluetoothHidDevice) {
                hidDeviceProxy = proxy
                registerHidApp()
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            Log.w(TAG, "onServiceDisconnected profile=$profile")
            if (profile == BluetoothProfile.HID_DEVICE) {
                hidDeviceProxy = null
                activeDevice = null
                isProxyRequested.set(false)
                isRegisteringApp.set(false)
                _state.update {
                    it.copy(
                        status = ConnectionStatus.DISCONNECTED,
                        isAppRegistered = false,
                        connectedDeviceName = null,
                        connectedDeviceAddress = null
                    )
                }
            }
        }
    }

    private val hidCallback = object : BluetoothHidDevice.Callback() {
        @SuppressLint("MissingPermission")
        override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
            Log.i(TAG, "onAppStatusChanged registered=$registered plugged=${pluggedDevice?.address}")
            isRegisteringApp.set(false)
            _state.update { current ->
                current.copy(
                    isAppRegistered = registered,
                    status = when {
                        !registered -> ConnectionStatus.DISCONNECTED
                        current.status == ConnectionStatus.CONNECTED -> ConnectionStatus.CONNECTED
                        else -> ConnectionStatus.DISCONNECTED
                    },
                    lastError = if (registered) null else current.lastError
                )
            }
            refreshBondedDevices()
            if (registered && pluggedDevice != null && hasBluetoothConnectPermission()) {
                val state = hidDeviceProxy?.getConnectionState(pluggedDevice)
                if (state == BluetoothProfile.STATE_CONNECTED) {
                    onDeviceConnected(pluggedDevice)
                    return
                }
            }
            if (registered &&
                _state.value.autoReconnect &&
                activeDevice == null &&
                hasAttemptedAutoReconnect.compareAndSet(false, true)
            ) {
                val lastAddr = _state.value.lastConnectedAddress
                if (!lastAddr.isNullOrBlank() &&
                    _state.value.bondedDevices.any { it.address == lastAddr }
                ) {
                    Log.i(TAG, "Auto-reconnecting to last bonded device: $lastAddr")
                    connect(lastAddr)
                }
            }
        }

        @SuppressLint("MissingPermission")
        override fun onConnectionStateChanged(device: BluetoothDevice?, state: Int) {
            when (state) {
                BluetoothProfile.STATE_CONNECTED -> {
                    if (device != null) {
                        onDeviceConnected(device)
                    }
                }
                BluetoothProfile.STATE_CONNECTING -> {
                    val name = safeDeviceName(device)
                    _state.update {
                        it.copy(
                            status = ConnectionStatus.CONNECTING,
                            connectedDeviceName = name,
                            connectedDeviceAddress = device?.address,
                            lastError = null
                        )
                    }
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    activeDevice = null
                    pressedMouseButtons = 0
                    stickyModifiers = 0
                    pressedKeys.clear()
                    _state.update {
                        it.copy(
                            status = ConnectionStatus.DISCONNECTED,
                            connectedDeviceName = null,
                            connectedDeviceAddress = null,
                            activeModifiers = 0,
                            activeMouseButtons = 0,
                            ledState = HidLedState()
                        )
                    }
                    refreshBondedDevices()
                }
                BluetoothProfile.STATE_DISCONNECTING -> {
                    _state.update { it.copy(status = ConnectionStatus.DISCONNECTED) }
                }
            }
        }

        @SuppressLint("MissingPermission")
        override fun onGetReport(device: BluetoothDevice?, type: Byte, id: Byte, bufferSize: Int) {
            val proxy = hidDeviceProxy ?: return
            if (device == null || !hasBluetoothConnectPermission()) return
            val payload = HidDescriptors.emptyReportFor(id.toInt()) ?: ByteArray(0)
            proxy.replyReport(device, type, id, payload)
        }

        override fun onSetReport(device: BluetoothDevice?, type: Byte, id: Byte, data: ByteArray?) {
            handleLedOutput(id.toInt(), data)
        }

        override fun onInterruptData(device: BluetoothDevice?, reportId: Byte, data: ByteArray?) {
            handleLedOutput(reportId.toInt(), data)
        }
    }

    private fun handleLedOutput(reportId: Int, data: ByteArray?) {
        if (reportId == HidDescriptors.KEYBOARD_REPORT_ID && data != null && data.isNotEmpty()) {
            val bits = data[0].toInt() and 0xFF
            _state.update {
                it.copy(
                    ledState = HidLedState(
                        numLock = (bits and 0x01) != 0,
                        capsLock = (bits and 0x02) != 0,
                        scrollLock = (bits and 0x04) != 0
                    )
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun onDeviceConnected(device: BluetoothDevice) {
        activeDevice = device
        val name = safeDeviceName(device)
        val suggestedOs = guessHostOs(name, device.bluetoothClass?.majorDeviceClass ?: 0)
        prefs.edit().putString("last_device_address", device.address).apply()
        _state.update {
            it.copy(
                status = ConnectionStatus.CONNECTED,
                connectedDeviceName = name,
                connectedDeviceAddress = device.address,
                lastConnectedAddress = device.address,
                hostOs = suggestedOs,
                lastError = null
            )
        }
        refreshBondedDevices()
    }

    fun hasBluetoothConnectPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @Synchronized
    fun initialize() {
        val adapter = bluetoothAdapter
        if (adapter == null) {
            _state.update { it.copy(status = ConnectionStatus.UNSUPPORTED) }
            return
        }
        if (!hasBluetoothConnectPermission()) {
            _state.update { it.copy(status = ConnectionStatus.PERMISSION_REQUIRED) }
            return
        }
        if (!adapter.isEnabled) {
            isRegisteringApp.set(false)
            _state.update {
                it.copy(
                    status = ConnectionStatus.BLUETOOTH_OFF,
                    isAppRegistered = false,
                    lastError = null
                )
            }
            return
        }

        refreshBondedDevices()

        if (hidDeviceProxy != null) {
            if (!_state.value.isAppRegistered && !isRegisteringApp.get()) {
                registerHidApp()
            }
            return
        }

        if (isProxyRequested.compareAndSet(false, true)) {
            _state.update { it.copy(status = ConnectionStatus.REGISTERING, lastError = null) }
            val ok = adapter.getProfileProxy(appContext, serviceListener, BluetoothProfile.HID_DEVICE)
            Log.i(TAG, "getProfileProxy(HID_DEVICE) returned $ok")
            if (!ok) {
                isProxyRequested.set(false)
                _state.update {
                    it.copy(
                        status = ConnectionStatus.UNSUPPORTED,
                        lastError = "系统不支持 BluetoothHidDevice 服务"
                    )
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun registerHidApp() {
        val proxy = hidDeviceProxy ?: return
        if (!hasBluetoothConnectPermission()) return
        if (!isRegisteringApp.compareAndSet(false, true)) return

        val sdp = BluetoothHidDeviceAppSdpSettings(
            "妙控键鼠 (BleControl)",
            "蓝牙鼠标、飞鼠、键盘与多媒体遥控器",
            "BleControl",
            BluetoothHidDevice.SUBCLASS1_COMBO,
            HidDescriptors.HID_REPORT_DESCRIPTOR
        )

        val result = proxy.registerApp(sdp, null, null, callbackExecutor, hidCallback)
        Log.i(TAG, "proxy.registerApp() returned $result")
        if (!result) {
            isRegisteringApp.set(false)
            _state.update {
                it.copy(
                    status = ConnectionStatus.DISCONNECTED,
                    isAppRegistered = false,
                    lastError = "注册蓝牙 HID 失败：同一时间仅允许一个蓝牙键鼠应用注册（如「妙妙触控」等未退出，或系统清理后台导致状态残留）。请先关闭同类应用，或重启手机蓝牙后重试。"
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshBondedDevices() {
        val adapter = bluetoothAdapter ?: return
        if (!hasBluetoothConnectPermission() || !adapter.isEnabled) {
            _state.update { it.copy(bondedDevices = emptyList()) }
            return
        }
        val activeAddr = activeDevice?.address
        val list = adapter.bondedDevices
            .orEmpty()
            .map { dev ->
                BondedDeviceUi(
                    name = safeDeviceName(dev),
                    address = dev.address,
                    majorDeviceClass = dev.bluetoothClass?.majorDeviceClass ?: 0,
                    isConnected = dev.address == activeAddr &&
                        _state.value.status == ConnectionStatus.CONNECTED
                )
            }
            .sortedWith(
                compareByDescending<BondedDeviceUi> { it.isConnected }
                    .thenBy { it.name.lowercase() }
            )
        _state.update { it.copy(bondedDevices = list) }
    }

    @SuppressLint("MissingPermission")
    fun connect(address: String) {
        val adapter = bluetoothAdapter ?: return
        val proxy = hidDeviceProxy
        if (!hasBluetoothConnectPermission()) {
            _state.update { it.copy(status = ConnectionStatus.PERMISSION_REQUIRED) }
            return
        }
        if (proxy == null || !_state.value.isAppRegistered) {
            initialize()
            _state.update { it.copy(lastError = "HID 服务初始化中，请稍后再试") }
            return
        }

        val target = adapter.bondedDevices.firstOrNull { it.address == address }
        if (target == null) {
            _state.update { it.copy(lastError = "未找到已配对设备，请先在系统蓝牙中配对") }
            return
        }

        // Disconnect previous host first if different
        val current = activeDevice
        if (current != null && current.address != address) {
            proxy.disconnect(current)
        }

        _state.update {
            it.copy(
                status = ConnectionStatus.CONNECTING,
                connectedDeviceName = safeDeviceName(target),
                connectedDeviceAddress = target.address,
                lastError = null
            )
        }
        val initiated = proxy.connect(target)
        if (!initiated) {
            _state.update {
                it.copy(
                    status = ConnectionStatus.DISCONNECTED,
                    lastError = "发起连接失败，请在目标设备蓝牙设置中点击本机连接"
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        val proxy = hidDeviceProxy ?: return
        val device = activeDevice ?: return
        if (!hasBluetoothConnectPermission()) return
        proxy.disconnect(device)
    }

    fun setHostOs(hostOs: HostOs) {
        _state.update { it.copy(hostOs = hostOs) }
    }

    fun setAutoReconnect(enabled: Boolean) {
        _state.update { it.copy(autoReconnect = enabled) }
        prefs.edit().putBoolean("auto_reconnect", enabled).apply()
    }

    fun clearError() {
        _state.update { it.copy(lastError = null) }
    }

    // =========================================================================
    // Mouse Operations
    // =========================================================================

    fun moveMouse(dx: Int, dy: Int, wheel: Int = 0, pan: Int = 0) {
        if (dx == 0 && dy == 0 && wheel == 0 && pan == 0) return
        val packets = HidPacketBuilder.splitMouseMovement(
            buttons = pressedMouseButtons,
            totalDx = dx,
            totalDy = dy,
            totalWheel = wheel,
            totalPan = pan
        )
        hidExecutor.execute {
            for (packet in packets) {
                sendReportInternal(HidDescriptors.MOUSE_REPORT_ID, packet)
            }
        }
    }

    fun setMouseButton(buttonMask: Int, pressed: Boolean) {
        val next = if (pressed) {
            pressedMouseButtons or buttonMask
        } else {
            pressedMouseButtons and buttonMask.inv()
        }
        if (next == pressedMouseButtons) return
        pressedMouseButtons = next
        _state.update { it.copy(activeMouseButtons = next) }
        val packet = HidPacketBuilder.buildMouseReport(next, 0, 0)
        hidExecutor.execute {
            sendReportInternal(HidDescriptors.MOUSE_REPORT_ID, packet)
        }
    }

    fun clickMouse(buttonMask: Int) {
        hidExecutor.execute {
            val downButtons = pressedMouseButtons or buttonMask
            sendReportInternal(
                HidDescriptors.MOUSE_REPORT_ID,
                HidPacketBuilder.buildMouseReport(downButtons, 0, 0)
            )
            Thread.sleep(16)
            sendReportInternal(
                HidDescriptors.MOUSE_REPORT_ID,
                HidPacketBuilder.buildMouseReport(pressedMouseButtons, 0, 0)
            )
        }
    }

    // =========================================================================
    // Keyboard Operations
    // =========================================================================

    fun toggleStickyModifier(modifierMask: Int) {
        stickyModifiers = stickyModifiers xor modifierMask
        _state.update { it.copy(activeModifiers = stickyModifiers) }
        sendCurrentKeyboardState()
    }

    fun clearStickyModifiers() {
        if (stickyModifiers == 0 && pressedKeys.isEmpty()) return
        stickyModifiers = 0
        pressedKeys.clear()
        _state.update { it.copy(activeModifiers = 0) }
        sendCurrentKeyboardState()
    }

    fun setKeyPressed(
        keyCode: Int,
        pressed: Boolean,
        extraModifiers: Int = 0,
        consumeStickyOnRelease: Boolean = false
    ) {
        hidExecutor.execute {
            if (pressed) {
                pressedKeys.add(keyCode)
            } else {
                pressedKeys.remove(keyCode)
            }
            val mods = stickyModifiers or extraModifiers
            sendReportInternal(
                HidDescriptors.KEYBOARD_REPORT_ID,
                HidPacketBuilder.buildKeyboardReport(mods, pressedKeys)
            )
            if (!pressed && consumeStickyOnRelease && stickyModifiers != 0) {
                stickyModifiers = 0
                _state.update { it.copy(activeModifiers = 0) }
                sendReportInternal(
                    HidDescriptors.KEYBOARD_REPORT_ID,
                    HidPacketBuilder.buildKeyboardReport(0, pressedKeys)
                )
            }
        }
    }

    fun sendKeyTap(keyCode: Int, extraModifiers: Int = 0, consumeStickyModifiers: Boolean = true) {
        hidExecutor.execute {
            val mods = stickyModifiers or extraModifiers
            val downKeys = (pressedKeys + keyCode).distinct()
            if (mods != 0) {
                // Two-stage modifier sequence mirrors physical keyboards for better OS compatibility
                sendReportInternal(
                    HidDescriptors.KEYBOARD_REPORT_ID,
                    HidPacketBuilder.buildKeyboardReport(mods, pressedKeys)
                )
                Thread.sleep(16)
            }
            sendReportInternal(
                HidDescriptors.KEYBOARD_REPORT_ID,
                HidPacketBuilder.buildKeyboardReport(mods, downKeys)
            )
            Thread.sleep(if (mods != 0) 28 else 16)

            if (mods != 0) {
                sendReportInternal(
                    HidDescriptors.KEYBOARD_REPORT_ID,
                    HidPacketBuilder.buildKeyboardReport(mods, pressedKeys)
                )
                Thread.sleep(14)
            }

            if (consumeStickyModifiers && stickyModifiers != 0) {
                stickyModifiers = 0
                _state.update { it.copy(activeModifiers = 0) }
            }
            sendReportInternal(
                HidDescriptors.KEYBOARD_REPORT_ID,
                HidPacketBuilder.buildKeyboardReport(stickyModifiers, pressedKeys)
            )
        }
    }

    fun sendText(text: String) {
        val strokes = AsciiToHidMapper.mapText(text)
        if (strokes.isEmpty()) return
        hidExecutor.execute {
            for (stroke in strokes) {
                sendReportInternal(
                    HidDescriptors.KEYBOARD_REPORT_ID,
                    HidPacketBuilder.buildKeyboardReport(stroke.modifiers, listOf(stroke.keyCode))
                )
                Thread.sleep(10)
                sendReportInternal(
                    HidDescriptors.KEYBOARD_REPORT_ID,
                    HidPacketBuilder.buildKeyboardReport(0, emptyList())
                )
                Thread.sleep(10)
            }
        }
    }

    private fun sendCurrentKeyboardState() {
        hidExecutor.execute {
            sendReportInternal(
                HidDescriptors.KEYBOARD_REPORT_ID,
                HidPacketBuilder.buildKeyboardReport(stickyModifiers, pressedKeys)
            )
        }
    }

    // =========================================================================
    // Consumer Control & Smart Cross-OS Shortcuts
    // =========================================================================

    fun sendConsumerTap(usage: Int, holdMs: Long = 36L) {
        hidExecutor.execute {
            sendReportInternal(
                HidDescriptors.CONSUMER_REPORT_ID,
                HidPacketBuilder.buildConsumerReport(usage)
            )
            Thread.sleep(holdMs.coerceIn(20L, 400L))
            sendReportInternal(
                HidDescriptors.CONSUMER_REPORT_ID,
                HidPacketBuilder.buildConsumerReport(0)
            )
        }
    }

    fun sendShortcut(shortcut: SystemShortcut) {
        when (val action = HidPacketBuilder.resolveShortcut(shortcut, _state.value.hostOs)) {
            is ShortcutAction.Key -> sendKeyTap(
                keyCode = action.keyCode,
                extraModifiers = action.modifiers,
                consumeStickyModifiers = false
            )
            is ShortcutAction.Consumer -> sendConsumerTap(action.usage, action.holdMs)
        }
    }

    @SuppressLint("MissingPermission")
    private fun sendReportInternal(reportId: Int, data: ByteArray) {
        val proxy = hidDeviceProxy ?: return
        val device = activeDevice ?: return
        if (!hasBluetoothConnectPermission()) return
        if (proxy.sendReport(device, reportId, data)) {
            packetsSentCounter.incrementAndGet()
        }
    }

    @SuppressLint("MissingPermission")
    fun shutdown() {
        val proxy = hidDeviceProxy
        val adapter = bluetoothAdapter
        if (proxy != null && hasBluetoothConnectPermission()) {
            activeDevice?.let { proxy.disconnect(it) }
            proxy.unregisterApp()
            adapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, proxy)
        }
        hidDeviceProxy = null
        activeDevice = null
        isProxyRequested.set(false)
        isRegisteringApp.set(false)
        _state.update {
            it.copy(
                status = ConnectionStatus.DISCONNECTED,
                isAppRegistered = false,
                connectedDeviceName = null,
                connectedDeviceAddress = null
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun safeDeviceName(device: BluetoothDevice?): String {
        if (device == null) return "未知设备"
        if (!hasBluetoothConnectPermission()) return device.address ?: "未知设备"
        return device.name?.takeIf { it.isNotBlank() } ?: device.address ?: "未知设备"
    }

    private fun guessHostOs(name: String, majorClass: Int): HostOs {
        val lower = name.lowercase()
        return when {
            lower.contains("mac") || lower.contains("imac") || lower.contains("macbook") -> HostOs.MACOS
            lower.contains("ipad") || lower.contains("iphone") -> HostOs.IPADOS
            majorClass == BluetoothClass.Device.Major.PHONE -> HostOs.ANDROID
            else -> HostOs.WINDOWS
        }
    }

    companion object {
        private const val TAG = "BleHidController"
    }
}
