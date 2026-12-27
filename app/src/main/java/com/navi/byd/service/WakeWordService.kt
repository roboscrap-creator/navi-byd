package com.navi.byd.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder

class WakeWordService : Service() {
    override fun onCreate() {
        super.onCreate()
        val channelId = "navi_voice_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(channelId, "Navi Voz", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
            startForeground(1, Notification.Builder(this, channelId).setContentTitle("Navi ativo").build())
        }
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
