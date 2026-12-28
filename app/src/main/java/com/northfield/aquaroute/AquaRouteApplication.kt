package com.northfield.aquaroute

import android.app.Application
import com.northfield.aquaroute.notification.StopNotificationManager

class AquaRouteApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        StopNotificationManager.ensureChannel(this)
    }
}
