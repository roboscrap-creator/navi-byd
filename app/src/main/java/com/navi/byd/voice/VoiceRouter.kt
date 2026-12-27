package com.navi.byd.voice

import android.content.Context
import com.navi.byd.byd.BydVehicleController
import com.navi.byd.kids.KidsQuizEngine
import com.navi.byd.navigation.ExternalAppsNavigator

class VoiceRouter(context: Context) {
    val byd = BydVehicleController(context)
    val nav = ExternalAppsNavigator(context)
    private val kids = KidsQuizEngine()

    fun route(rawText: String): String {
        val text = rawText.lowercase().trim()
        return when {
            text.contains("modo infantil") || text.contains("jogar") -> kids.start()
            text.contains("waze") -> nav.openWaze(text.replace("abrir", "").replace("waze", "").trim())
            text.contains("mapa") || text.contains("navegar para") -> nav.openGoogleMaps(text)
            text.contains("spotify") || text.contains("tocar ") -> nav.openSpotify(text)
            text.contains("youtube") -> nav.openYouTube(text)
            text.contains("porta-malas") || text.contains("porta malas") -> {
                val act = if (text.contains("fechar")) "close" else "open"
                byd.executeOption("trunk", act).message
            }
            text.contains("girar tela") || text.contains("rotação") -> {
                val act = if (text.contains("vertical")) "vertical" else "horizontal"
                byd.executeOption("screen.rotation", act).message
            }
            text.contains("teto solar") -> {
                val act = if (text.contains("fechar")) "close" else "open"
                byd.executeOption("sunroof", act).message
            }
            text.contains("volume") -> {
                val v = Regex("(\\d{1,2})").find(text)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 15
                byd.executeRange("audio.volume", v).message
            }
            text.contains("ar condicionado") || text.contains("temperatura") || text.contains("desembaç") ->
                byd.handleAcCommand(text)
            text.contains("vidro") || text.contains("janela") -> byd.handleWindowCommand(text)
            text.contains("rádio") || text.contains("radio") || text.contains("mudo") ->
                byd.handleRadioCommand(text)
            else -> "Comando recebido pelo Navi: $text"
        }
    }
}
