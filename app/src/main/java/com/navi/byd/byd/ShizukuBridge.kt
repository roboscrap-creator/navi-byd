package com.navi.byd.byd

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

object ShizukuBridge {
    const val REQ_CODE = 1001
    private const val SHIZUKU_PKG = "moe.shizuku.privileged.api"
    private const val SHIZUKU_RELEASE_URL = "https://github.com/RikkaApps/Shizuku/releases/latest"

    fun isInstalled(context: Context): Boolean = try {
        context.packageManager.getPackageInfo(SHIZUKU_PKG, 0)
        true
    } catch (_: Exception) {
        false
    }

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

    fun openShizukuApp(context: Context) {
        val intent = context.packageManager.getLaunchIntentForPackage(SHIZUKU_PKG)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } else {
            openDownloadPage(context)
        }
    }

    fun openDownloadPage(context: Context) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(SHIZUKU_RELEASE_URL)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    /**
     * Exibe um diálogo guiado na abertura do app caso o Shizuku:
     * 1) Não esteja instalado -> oferece botão para baixar.
     * 2) Esteja instalado mas parado -> oferece botão para abrir e iniciar.
     * 3) Esteja rodando mas sem permissão -> dispara o pedido de permissão.
     */
    fun checkAndGuide(context: Context) {
        when {
            !isInstalled(context) -> {
                AlertDialog.Builder(context)
                    .setTitle("Liberar comandos do carro")
                    .setMessage("Para controlar ar-condicionado, vidros, teto solar e outros recursos do BYD, o Navi precisa do assistente Shizuku.\n\nDeseja baixar e instalar agora?")
                    .setPositiveButton("Baixar Shizuku") { _, _ -> openDownloadPage(context) }
                    .setNegativeButton("Agora não", null)
                    .show()
            }
            !isAvailable() -> {
                AlertDialog.Builder(context)
                    .setTitle("Ativar Shizuku")
                    .setMessage("O Shizuku já está instalado, mas ainda não foi iniciado.\n\nAbra o Shizuku e ative o serviço (via Depuração Wi-Fi/USB) para liberar os comandos do veículo.")
                    .setPositiveButton("Abrir Shizuku") { _, _ -> openShizukuApp(context) }
                    .setNegativeButton("Depois", null)
                    .show()
            }
            !hasPermission() -> {
                requestPermission()
            }
        }
    }

    /**
     * Executa um comando shell com privilégio de shell/ADB via Shizuku.
     */
    fun exec(command: String): Pair<Boolean, String> {
        if (!hasPermission()) return false to "Shizuku sem permissão ou inativo"
        return try {
            val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
            val out = BufferedReader(InputStreamReader(process.inputStream)).readText()
            val err = BufferedReader(InputStreamReader(process.errorStream)).readText()
            val code = process.waitFor()
            (code == 0) to (out.ifBlank { err }).trim()
        } catch (e: Throwable) {
            false to (e.message ?: "Erro ao executar via Shizuku")
        }
    }
}
