package com.jotam.mispasos

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager

class MisPasosApp : Application() {

    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_TRACKING,
            getString(R.string.notif_channel),
            NotificationManager.IMPORTANCE_LOW
        )
        channel.setShowBadge(false)
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_TRACKING = "tracking"
    }
}
