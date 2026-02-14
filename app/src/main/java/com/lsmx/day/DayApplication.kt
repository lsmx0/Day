package com.lsmx.day

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class DayApplication : Application() {

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "day_event_reminder"
        const val NOTIFICATION_CHANNEL_NAME = "事件提醒"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "倒数日事件到期提醒"
                enableVibration(true)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
