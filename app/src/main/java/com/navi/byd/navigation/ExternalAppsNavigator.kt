package com.navi.byd.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore

class ExternalAppsNavigator(private val context: Context) {
    fun openWaze(destination: String): String {
        val uri = if (destination.isBlank()) "https://waze.com/ul"
        else "https://waze.com/ul?q=${Uri.encode(destination)}&navigate=yes"
        return launchIntent(Intent(Intent.ACTION_VIEW, Uri.parse(uri)).setPackage("com.waze"), "Waze")
            ?: openGoogleMaps(destination)
    }

    fun openGoogleMaps(query: String): String {
        val uri = "google.navigation:q=${Uri.encode(query)}"
        return launchIntent(Intent(Intent.ACTION_VIEW, Uri.parse(uri)), "Google Maps")
            ?: "Nenhum app de mapas encontrado."
    }

    fun openSpotify(query: String): String {
        val intent = Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH).apply {
            setPackage("com.spotify.music")
            putExtra(MediaStore.EXTRA_MEDIA_FOCUS, "vnd.android.cursor.item/*")
            putExtra("query", query)
        }
        return launchIntent(intent, "Spotify") ?: "Spotify não instalado."
    }

    fun openYouTube(query: String): String {
        val intent = Intent(Intent.ACTION_SEARCH).apply {
            setPackage("com.google.android.youtube")
            putExtra("query", query)
        }
        return launchIntent(intent, "YouTube") ?: "YouTube não instalado."
    }

    private fun launchIntent(intent: Intent, label: String): String? {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
            "Abrindo $label..."
        } else null
    }
}
