package com.navi.byd.byd

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

object ShizukuBridge {
    const val REQ_CODE = 1001

    fun isAvailable(): Boolean = try {
        Shizuku.pingBinder()
    } catch (_: Throwable) {
        false
    }

    fun hasPermission(): Boolean = try {
        if (!isAvailable()) false
        else if (Shizuku.isPreV11()) false
        else Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (_: Throwable) {
        false
    }

    fun requestPermission() {
        try {
            if (isAvailable() && !hasPermission()) {
                Shizuku.requestPermission(REQ_CODE)
            }
        } catch (_: Throwable) {
        }
    }

    /**
     * Executa um comando shell com privilégio de shell/ADB via Shizuku.
     * Ex.: sendBroadcast, service call, am broadcast, settings put, etc.
     */
    fun exec(command: String): Pair<Boolean, String> {
        if (!hasPermission()) return false to "Shizuku sem permissão ou inativo"
        return try {
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            ).apply { isAccessible = true }
            val process = method.invoke(null, arrayOf("sh", "-c", command), null, null) as Process
            val out = BufferedReader(InputStreamReader(process.inputStream)).readText()
            val err = BufferedReader(InputStreamReader(process.errorStream)).readText()
            val code = process.waitFor()
            (code == 0) to (out.ifBlank { err }).trim()
        } catch (e: Throwable) {
            false to (e.message ?: "Erro ao executar via Shizuku")
        }
    }
}
