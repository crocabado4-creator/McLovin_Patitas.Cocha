package com.patitascocha

import android.app.Application
import com.patitascocha.notifications.NotificationHelper

class PatitasCochaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
    }
}
