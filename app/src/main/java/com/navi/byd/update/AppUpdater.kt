package com.navi.byd.update

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

object AppUpdater {
    private const val REPO = "roboscrap-creator/navi-byd"
    private const val PREFS = "navi_updater"
    private const val KEY_LAST_TAG = "last_seen_tag"

    fun check(activity: Activity) {
        thread {
            try {
                val url = URL("https://api.github.com/repos/$REPO/releases/latest")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "NaviBYD")
                    connectTimeout = 6000
                    readTimeout = 6000
                }
                if (conn.responseCode != 200) return@thread
                val body = conn.inputStream.bufferedReader().readText()
                val json = JSONObject(body)
                val tag = json.optString("tag_name", "")
                val publishedAt = json.optString("published_at", "")
                val versionKey = "$tag|$publishedAt"

                val prefs = activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE)
                val saved = prefs.getString(KEY_LAST_TAG, "")

                // Na primeira vez, apenas registra a versão atual
                if (saved.isNullOrBlank()) {
                    prefs.edit().putString(KEY_LAST_TAG, versionKey).apply()
                    return@thread
                }

                if (versionKey == saved) return@thread

                val assets = json.optJSONArray("assets") ?: return@thread
                var apkUrl = ""
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name", "")
                    if (name.endsWith(".apk")) {
                        apkUrl = asset.optString("browser_download_url", "")
                        break
                    }
                }
                if (apkUrl.isBlank()) return@thread

                activity.runOnUiThread {
                    if (activity.isFinishing || activity.isDestroyed) return@runOnUiThread
                    AlertDialog.Builder(activity)
                        .setTitle("Atualização disponível")
                        .setMessage("Uma nova versão do Navi BYD foi lançada ($tag).\n\nDeseja baixar e instalar agora?")
                        .setPositiveButton("Baixar agora") { _, _ ->
                            prefs.edit().putString(KEY_LAST_TAG, versionKey).apply()
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            activity.startActivity(intent)
                        }
                        .setNegativeButton("Depois", null)
                        .show()
                }
            } catch (_: Exception) {
                // Sem internet ou offline no carro: ignora silenciosamente
            }
        }
    }
}
