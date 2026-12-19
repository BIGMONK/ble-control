package com.blecontrol.hid

import android.app.Application
import com.blecontrol.hid.hid.HidController

class BleControlApp : Application() {
    val hidController: HidController by lazy {
        HidController(applicationContext)
    }
}
