package com.navi.byd

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService

class WakeWordService : Service(), RecognitionListener {

    private var model: Model? = null
    private var speech: SpeechService? = null
    private lateinit var controller: BydVehicleController

    override fun onCreate() {
        super.onCreate()
        controller = BydVehicleController(this)
        startForegroundServiceNotification()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w("NaviBYD", "Permissão RECORD_AUDIO ainda não concedida.")
            stopSelf()
            return
        }

        Thread {
            try {
                val modelDir = AssetModelCopier.copyIfNeeded(this, "model-pt")
                Log.i("NaviBYD", "Carregando modelo Vosk de: ${modelDir.absolutePath}")
                model = Model(modelDir.absolutePath)
                val recognizer = Recognizer(model, 16000f)
                speech = SpeechService(recognizer, 16000f).apply {
                    startListening(this@WakeWordService)
                }
                Log.i("NaviBYD", "Vosk iniciado e escutando com sucesso.")
            } catch (e: Exception) {
                Log.e("NaviBYD", "Erro ao iniciar Vosk", e)
            }
        }.start()
    }

    private fun startForegroundServiceNotification() {
        val channelId = "navi_byd_voice"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Navi BYD Assistente de Voz",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Navi BYD")
            .setContentText("Escutando comandos de voz offline...")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .build()
        startForeground(101, notification)
    }

    override fun onResult(hypothesis: String?) {
        val text = extractText(hypothesis)
        if (text.isNotBlank()) {
            Log.i("NaviBYD", "Reconhecido: $text")
            controller.handleVoiceCommand(text)
        }
    }

    override fun onFinalResult(hypothesis: String?) {
        val text = extractText(hypothesis)
        if (text.isNotBlank()) {
            Log.i("NaviBYD", "Final: $text")
            controller.handleVoiceCommand(text)
        }
    }

    override fun onPartialResult(hypothesis: String?) {}

    override fun onError(e: Exception?) {
        Log.e("NaviBYD", "Erro no SpeechService", e)
    }

    override fun onTimeout() {
        Log.w("NaviBYD", "Timeout no SpeechService")
    }

    private fun extractText(jsonStr: String?): String {
        if (jsonStr.isNullOrBlank()) return ""
        return try {
            JSONObject(jsonStr).optString("text", "").trim().lowercase()
        } catch (e: Exception) {
            ""
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            speech?.stop()
            speech?.shutdown()
            model?.close()
        } catch (e: Exception) {
            Log.e("NaviBYD", "Erro ao encerrar Vosk", e)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
