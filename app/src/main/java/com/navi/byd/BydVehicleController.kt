package com.navi.byd

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.util.Log
import android.view.KeyEvent
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader
import java.lang.reflect.Method

class BydVehicleController(private val context: Context) {

    companion object {
        private const val TAG = "NaviBYD_Controller"

        private const val CLS_AC = "android.hardware.bydauto.ac.BYDAutoAcDevice"
        private const val CLS_BODYWORK = "android.hardware.bydauto.bodywork.BYDAutoBodyworkDevice"
        private const val CLS_SETTING = "android.hardware.bydauto.setting.BYDAutoSettingDevice"
        private const val CLS_AUDIO = "android.hardware.bydauto.audio.BYDAutoAudioDevice"
        private const val CLS_LIGHT = "android.hardware.bydauto.light.BYDAutoLightDevice"
    }

    fun handleVoiceCommand(rawText: String) {
        val text = rawText.lowercase().trim()
        Log.i(TAG, "Processando comando: $text")

        when {
            text.contains("ar") && (text.contains("ligar") || text.contains("liga")) -> setAcPower(true)
            text.contains("ar") && (text.contains("desligar") || text.contains("desliga")) -> setAcPower(false)
            text.contains("girar tela") || text.contains("rodar tela") -> togglePadRotation()
            text.contains("porta malas") && text.contains("abrir") -> openTrunk()
            text.contains("teto") && text.contains("abrir") -> controlSunroof(true)
            text.contains("teto") && text.contains("fechar") -> controlSunroof(false)
            text.contains("fechar") && (text.contains("camera") || text.contains("câmera") || text.contains("auto vision")) ->
                closeAutoVision()
            text.contains("waze") || text.startsWith("navegar para ") || text.startsWith("ir para ") -> {
                val dest = text.replace("navegar para ", "")
                    .replace("ir para ", "")
                    .replace("no waze", "")
                    .replace("waze", "")
                    .trim()
                navigateTo(dest)
            }
            text.contains("aumentar volume") || text.contains("volume mais") -> adjustVolume(2)
            text.contains("diminuir volume") || text.contains("volume menos") -> adjustVolume(-2)
            text.contains("pausar") || text.contains("pause") -> mediaControl(KeyEvent.KEYCODE_MEDIA_PAUSE)
            text.contains("continuar") || text.contains("play") -> mediaControl(KeyEvent.KEYCODE_MEDIA_PLAY)
            text.contains("proxima") || text.contains("próxima") -> mediaControl(KeyEvent.KEYCODE_MEDIA_NEXT)
            text.contains("anterior") -> mediaControl(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            text.contains("abrir spotify") -> openApp("com.spotify.music")
            text.contains("abrir youtube") -> openApp("com.google.android.youtube")
            text.contains("abrir waze") -> openApp("com.waze")
            else -> Log.d(TAG, "Nenhum comando mapeado para: $text")
        }
    }

    fun navigateTo(destination: String): Boolean {
        return try {
            val uri = if (destination.isBlank()) {
                Uri.parse("https://waze.com/ul")
            } else {
                Uri.parse("https://waze.com/ul?q=${Uri.encode(destination)}&navigate=yes")
            }
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao abrir navegação", e)
            false
        }
    }

    fun openApp(packageName: String): Boolean {
        return try {
            val launch = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launch)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao abrir app $packageName", e)
            false
        }
    }

    fun closeApp(packageName: String): Boolean = runShellFallback("am force-stop $packageName")

    fun closeAutoVision(): Boolean = runShellFallback("input keyevent 4")

    fun mediaControl(keyCode: Int): Boolean {
        return try {
            val audioMgr = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            audioMgr.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            audioMgr.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
            true
        } catch (e: Exception) {
            Log.e(TAG, "Erro no mediaControl", e)
            false
        }
    }

    fun setAcPower(on: Boolean): Boolean {
        val value = if (on) 1 else 0
        return invokeNamedMethod(CLS_AC, "setAcStartState", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(value))
            || invokeGenericSet(CLS_AC, 0x04000000, 0x04000001, value)
    }

    fun setAcTemperature(tempCelsius: Int): Boolean =
        invokeNamedMethod(CLS_AC, "setAcTemperature", arrayOf(Int::class.javaPrimitiveType!!, Int::class.javaPrimitiveType!!), arrayOf(0, tempCelsius))

    fun togglePadRotation(): Boolean =
        invokeNamedMethod(CLS_SETTING, "setPadRotation", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(1))
            || runShellFallback("service call byd_setting 1 i32 1")

    fun openTrunk(): Boolean =
        invokeNamedMethod(CLS_SETTING, "setTrunkState", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(1))
            || invokeGenericSet(CLS_BODYWORK, 0x02000000, 0x02000010, 1)

    fun controlSunroof(open: Boolean): Boolean =
        invokeNamedMethod(CLS_BODYWORK, "setSunroofState", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(if (open) 1 else 2))

    fun setAmbientLightColor(colorIndex: Int): Boolean =
        invokeNamedMethod(CLS_LIGHT, "setIALColor", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(colorIndex))

    fun adjustVolume(delta: Int): Boolean {
        return try {
            val audioMgr = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val dir = if (delta >= 0) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
            audioMgr.adjustStreamVolume(AudioManager.STREAM_MUSIC, dir, AudioManager.FLAG_SHOW_UI)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao ajustar volume", e)
            false
        }
    }

    private fun getDeviceInstance(className: String): Any? {
        return try {
            val clazz = Class.forName(className)
            val getInstance: Method = clazz.getMethod("getInstance", Context::class.java)
            getInstance.invoke(null, context.applicationContext)
        } catch (e: Exception) {
            Log.w(TAG, "Reflexão falhou para $className: ${e.message}")
            null
        }
    }

    private fun invokeNamedMethod(
        className: String,
        methodName: String,
        paramTypes: Array<Class<*>>,
        args: Array<Any>
    ): Boolean {
        return try {
            val instance = getDeviceInstance(className) ?: return false
            val method = instance.javaClass.getMethod(methodName, *paramTypes)
            val res = method.invoke(instance, *args)
            Log.i(TAG, "OK $className.$methodName -> $res")
            true
        } catch (e: Exception) {
            Log.w(TAG, "Falha em $className.$methodName: ${e.message}")
            false
        }
    }

    private fun invokeGenericSet(className: String, deviceType: Int, featureId: Int, value: Int): Boolean {
        return try {
            val instance = getDeviceInstance(className) ?: return false
            val method = instance.javaClass.getMethod(
                "set",
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType
            )
            val res = method.invoke(instance, deviceType, featureId, value)
            Log.i(TAG, "OK $className.set($deviceType, $featureId, $value) -> $res")
            true
        } catch (e: Exception) {
            Log.w(TAG, "Falha em $className.set: ${e.message}")
            false
        }
    }

    private fun runShellFallback(command: String): Boolean {
        return try {
            if (!Shizuku.pingBinder()) {
                Log.w(TAG, "Shizuku não está ativo para fallback.")
                return false
            }
            val newProcessMethod = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            newProcessMethod.isAccessible = true
            val process = newProcessMethod.invoke(null, arrayOf("sh", "-c", command), null, null) as Process
            val out = BufferedReader(InputStreamReader(process.inputStream)).readText()
            process.waitFor()
            Log.i(TAG, "Shizuku exec '$command' -> $out")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Erro no fallback Shizuku", e)
            false
        }
    }
}
