package com.navi.byd.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object AppUpdater {
    private const val REPO_API = "https://api.github.com/repos/roboscrap-creator/navi-byd/releases/latest"

    fun checkLatestRelease(): Pair<String, String>? = try {
        val conn = URL(REPO_API).openConnection() as HttpURLConnection
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        val json = JSONObject(conn.inputStream.bufferedReader().readText())
        val tag = json.optString("tag_name", "")
        val assets = json.optJSONArray("assets")
        var apkUrl = ""
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                val u = a.optString("browser_download_url", "")
                if (u.endsWith(".apk")) { apkUrl = u; break }
            }
        }
        if (apkUrl.isNotEmpty()) tag to apkUrl else null
    } catch (_: Exception) {
        null
    }

    fun downloadAndInstall(context: Context, apkUrl: String): Boolean = try {
        val outFile = File(context.cacheDir, "navi_update.apk")
        if (outFile.exists()) outFile.delete()

        val conn = URL(apkUrl).openConnection() as HttpURLConnection
        conn.instanceFollowRedirects = true
        conn.connectTimeout = 15000
        conn.readTimeout = 60000
        conn.inputStream.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        }

        val uri: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        } else {
            Uri.fromFile(outFile)
        }

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (_: Exception) {}
        false
    }

    fun check(context: Context) {
        Thread {
            val latest = checkLatestRelease() ?: return@Thread
            val (tag, apkUrl) = latest
            val currentVersion = try {
                val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                pInfo.versionName ?: ""
            } catch (_: Exception) {
                ""
            }
            val cleanTag = tag.removePrefix("v").trim()
            if (cleanTag.isNotEmpty() && cleanTag != currentVersion) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    try {
                        android.app.AlertDialog.Builder(context)
                            .setTitle("Atualização disponível ($tag)")
                            .setMessage("Uma nova versão do Navi BYD está disponível. Deseja baixar e instalar agora?")
                            .setPositiveButton("Atualizar") { _, _ ->
                                Thread { downloadAndInstall(context, apkUrl) }.start()
                            }
                            .setNegativeButton("Depois", null)
                            .show()
                    } catch (_: Exception) {}
                }
            }
        }.start()
    }
}
