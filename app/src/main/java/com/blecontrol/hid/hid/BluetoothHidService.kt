package com.blecontrol.hid.hid

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.blecontrol.hid.BleControlApp
import com.blecontrol.hid.MainActivity
import com.blecontrol.hid.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class BluetoothHidService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val hidController: HidController
        get() = (application as BleControlApp).hidController

    private val bluetoothReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    val state = intent.getIntExtra(
                        BluetoothAdapter.EXTRA_STATE,
                        BluetoothAdapter.ERROR
                    )
                    if (state == BluetoothAdapter.STATE_ON) {
                        hidController.initialize()
                    } else if (state == BluetoothAdapter.STATE_OFF) {
                        hidController.shutdown()
                        hidController.initialize()
                    }
                }
                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> {
                    hidController.refreshBondedDevices()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        registerReceiver(
            bluetoothReceiver,
            IntentFilter().apply {
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
                addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
            }
        )

        val initialNotification = buildNotification(hidController.state.value)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                initialNotification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
            )
        } else {
            startForeground(NOTIFICATION_ID, initialNotification)
        }

        scope.launch {
            hidController.state.collectLatest { state ->
                val manager = getSystemService(NotificationManager::class.java)
                manager.notify(NOTIFICATION_ID, buildNotification(state))
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_DISCONNECT -> hidController.disconnect()
            ACTION_PPT_PREV -> hidController.sendKeyTap(HidKeyCodes.KEY_PAGE_UP)
            ACTION_PPT_NEXT -> hidController.sendKeyTap(HidKeyCodes.KEY_PAGE_DOWN)
            ACTION_STOP_SERVICE -> {
                hidController.shutdown()
                stopSelf()
            }
            else -> hidController.initialize()
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        runCatching { unregisterReceiver(bluetoothReceiver) }
        hidController.shutdown()
        scope.cancel()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_desc)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(state: HidConnectionState): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isConnected = state.status == ConnectionStatus.CONNECTED &&
            !state.connectedDeviceName.isNullOrBlank()
        val title = if (isConnected) {
            getString(R.string.notification_title_connected, state.connectedDeviceName)
        } else {
            getString(R.string.notification_title_ready)
        }
        val text = if (isConnected) {
            getString(R.string.notification_text_connected)
        } else {
            getString(R.string.notification_text_ready)
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)

        if (isConnected) {
            val prevIntent = PendingIntent.getService(
                this,
                2,
                Intent(this, BluetoothHidService::class.java).apply {
                    action = ACTION_PPT_PREV
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val nextIntent = PendingIntent.getService(
                this,
                3,
                Intent(this, BluetoothHidService::class.java).apply {
                    action = ACTION_PPT_NEXT
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val disconnectIntent = PendingIntent.getService(
                this,
                1,
                Intent(this, BluetoothHidService::class.java).apply {
                    action = ACTION_DISCONNECT
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "上一页", prevIntent)
            builder.addAction(0, "下一页", nextIntent)
            builder.addAction(
                0,
                getString(R.string.action_disconnect),
                disconnectIntent
            )
        }
        return builder.build()
    }

    companion object {
        private const val CHANNEL_ID = "ble_control_hid_channel"
        private const val NOTIFICATION_ID = 1001
        const val ACTION_START = "com.blecontrol.hid.action.START"
        const val ACTION_DISCONNECT = "com.blecontrol.hid.action.DISCONNECT"
        const val ACTION_PPT_PREV = "com.blecontrol.hid.action.PPT_PREV"
        const val ACTION_PPT_NEXT = "com.blecontrol.hid.action.PPT_NEXT"
        const val ACTION_STOP_SERVICE = "com.blecontrol.hid.action.STOP"

        fun start(context: Context) {
            val intent = Intent(context, BluetoothHidService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
