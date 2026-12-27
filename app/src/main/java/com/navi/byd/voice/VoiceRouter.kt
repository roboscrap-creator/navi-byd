package com.navi.byd.voice

import android.content.Context
import com.navi.byd.byd.BydVehicleController
import com.navi.byd.navigation.ExternalAppsNavigator
import com.navi.byd.kids.KidsQuizEngine

class VoiceRouter(context: Context) {
    private val byd = BydVehicleController()
    private val nav = ExternalAppsNavigator(context)
    private val kids = KidsQuizEngine()

    fun route(rawText: String): String {
        val text = rawText.lowercase().trim()
        return when {
            text.contains("modo infantil") || text.contains("jogar") -> kids.start()
            text.contains("waze") -> nav.openWaze(text.replace("abrir", "").replace("waze", "").trim())
            text.contains("mapa") || text.contains("navegar para") -> nav.openGoogleMaps(text)
            text.contains("spotify") || text.contains("tocar ") -> nav.openSpotify(text)
            text.contains("youtube") -> nav.openYouTube(text)
            text.contains("ar condicionado") || text.contains("temperatura") -> byd.handleAcCommand(text)
            text.contains("vidro") -> byd.handleWindowCommand(text)
            text.contains("rádio") || text.contains("radio") -> byd.handleRadioCommand(text)
            else -> "Comando recebido pelo Navi: $text"
        }
    }
}
