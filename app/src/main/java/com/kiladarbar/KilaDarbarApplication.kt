package com.kiladarbar

import android.app.Application
import com.kiladarbar.notifications.NotificationChannels
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class KilaDarbarApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Idempotent — registers notification channels/groups so system
        // settings are populated the first time the app launches.
        NotificationChannels.register(this)
    }
}
