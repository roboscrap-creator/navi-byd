package com.navi.byd.service

import android.app.*
import android.content.Intent
import com.navi.byd.service.AudioDuckHelper
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.util.Log
import com.navi.byd.voice.VoiceRouter
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService
import java.io.File
import java.util.Locale

class WakeWordService : Service(), RecognitionListener, TextToSpeech.OnInitListener {
    private val duckHelper by lazy { AudioDuckHelper(this) }
    companion object {
        const val ACTION_LISTEN_NOW = "com.navi.byd.ACTION_LISTEN_NOW"
        const val ACTION_SPEAK = "com.navi.byd.ACTION_SPEAK"
        const val EXTRA_TEXT = "extra_text"
        const val CHANNEL_ID = "navi_voice_channel"
    }

    private lateinit var router: VoiceRouter
    private var model: Model? = null
    private var speech: SpeechService? = null
    private var tts: TextToSpeech? = null
    private var listenOnce = false

    override fun onCreate() {
        super.onCreate()
        router = VoiceRouter(this)
        tts = TextToSpeech(this, this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(NotificationChannel(CHANNEL_ID, "Navi Voz", NotificationManager.IMPORTANCE_LOW))
            startForeground(1, Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("Navi BYD ativo")
                .setContentText("Vosk PT offline pronto").build())
        }
        val dir = File(filesDir, "model-pt")
        if (dir.exists()) Thread {
            try {
                model = Model(AssetModelCopier.copyIfNeeded(this, "model-pt").absolutePath)
                speech = SpeechService(Recognizer(model, 16000f), 16000f).apply { startListening(this@WakeWordService) }
            } catch (e: Exception) { Log.e("NaviBYD", "Vosk erro", e) }
        }.start()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_LISTEN_NOW) { listenOnce = true; speak("Estou ouvindo.") }
        if (intent?.action == ACTION_SPEAK) intent.getStringExtra(EXTRA_TEXT)?.let { speak(it) }
        return START_STICKY
    }

    override fun onResult(h: String?) {
        val t = try { JSONObject(h ?: "").optString("text", "").lowercase() } catch (_: Exception) { "" }
        if (t.isBlank()) return
        if (listenOnce || t.contains("navi")) {
            listenOnce = false
            speak(router.route(t.replace("navi", "").trim().ifBlank { t }))
        }
    }

    override fun onFinalResult(h: String?) = onResult(h)
    override fun onPartialResult(h: String?) {}
    override fun onError(e: Exception?) { Log.e("NaviBYD", "Vosk erro", e) }
    override fun onTimeout() {}
    override fun onInit(s: Int) { if (s == TextToSpeech.SUCCESS) tts?.language = Locale("pt", "BR") }
    private fun speak(m: String) { duckHelper.duck(); tts?.speak(m, TextToSpeech.QUEUE_FLUSH, null, "navi_tts") }
    override fun onDestroy() { speech?.stop(); speech?.shutdown(); model?.close(); tts?.shutdown(); super.onDestroy() }
    override fun onBind(i: Intent?): IBinder? = null
}
