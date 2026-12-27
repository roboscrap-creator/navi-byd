package com.navi.byd.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log

class WakeWordService : Service() {

    companion object {
        const val ACTION_LISTEN_NOW = "com.navi.byd.ACTION_LISTEN_NOW"
        const val CHANNEL_ID = "navi_voice_channel"
    }

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(CHANNEL_ID, "Navi Voz", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
            startForeground(
                1,
                Notification.Builder(this, CHANNEL_ID)
                    .setContentTitle("Navi BYD ativo")
                    .setContentText("Aguardando comando de voz ou botão do volante")
                    .build()
            )
        }
        Log.i("NaviBYD", "WakeWordService iniciado (pronto para Vosk PT).")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_LISTEN_NOW) {
            Log.i("NaviBYD", "Escuta imediata acionada pelo volante ou UI.")
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
