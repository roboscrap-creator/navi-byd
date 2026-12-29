package com.navi.byd.byd

import android.util.Log
import dadb.Dadb

object AdbShellHelper {
    private const val TAG = "NaviBYD_AdbShell"

    fun exec(command: String): Pair<Boolean, String> {
        try {
            Dadb.create("127.0.0.1", 5555).use { dadb ->
                val res = dadb.shell(command)
                val out = (res.output + "\n" + res.errorOutput).trim()
                Log.i(TAG, "[dadb] '$command' -> exit=${res.exitCode}")
                return (res.exitCode == 0) to out
            }
        } catch (e: Exception) {
            Log.w(TAG, "[dadb] indisponível (${e.message}), tentando fallback...")
        }

        if (ShizukuBridge.hasPermission()) {
            val res = ShizukuBridge.exec(command)
            if (res.first) return res
        }

        return try {
            val p = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
            val out = p.inputStream.bufferedReader().readText().trim()
            val err = p.errorStream.bufferedReader().readText().trim()
            val code = p.waitFor()
            (code == 0) to out.ifBlank { err }
        } catch (e: Exception) {
            false to (e.message ?: "Erro ao executar comando shell")
        }
    }

    fun enableWheelKeyService(): Boolean {
        val svc = "com.navi.byd/com.navi.byd.service.WheelKeyService"
        return exec("settings put secure enabled_accessibility_services $svc").first
    }

    fun allowNotificationListener(): Boolean {
        val listener = "com.navi.byd/com.navi.byd.service.MediaAccessService"
        return exec("cmd notification allow_listener $listener").first
    }

    fun dispatchMediaPause(): Boolean = exec("cmd media_session dispatch pause").first
    fun dispatchMediaPlay(): Boolean = exec("cmd media_session dispatch play").first
    fun dispatchMediaNext(): Boolean = exec("cmd media_session dispatch next").first
    fun dispatchMediaPrev(): Boolean = exec("cmd media_session dispatch previous").first
}
