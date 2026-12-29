package com.navi.byd.voice

import android.content.Context
import com.navi.byd.byd.AdbShellHelper
import com.navi.byd.byd.BydReflectionController
import com.navi.byd.byd.BydVehicleController
import com.navi.byd.kids.KidsQuizEngine
import com.navi.byd.navigation.ExternalAppsNavigator
import com.navi.byd.tools.NaviTools

class VoiceRouter(context: Context) {
    val byd = BydVehicleController(context)
    val reflection = BydReflectionController(context)
    val nav = ExternalAppsNavigator(context)
    private val kids = KidsQuizEngine()

    fun route(rawText: String): String {
        val text = rawText.lowercase().trim()
        return when {
            // Utilidades (Clima, Moedas, Notícias, Fechar App)
            text.contains("clima") || text.contains("tempo hoje") || text.contains("temperatura fora") ->
                NaviTools.getWeather()
            text.contains("cotação") || text.contains("cotacao") || text.contains("dólar") ||
                text.contains("dolar") || text.contains("euro") || text.contains("bitcoin") ->
                NaviTools.getCurrency(text)
            text.contains("notícia") || text.contains("noticia") ->
                NaviTools.getLocalNews()
            text.startsWith("fechar ") && !text.contains("auto vision") &&
                !text.contains("câmera") && !text.contains("camera") &&
                !text.contains("porta-malas") && !text.contains("teto") &&
                !text.contains("vidro") && !text.contains("janela") ->
                NaviTools.closeApp(text)

            // Modo Kids
            text.contains("modo infantil") || text.contains("jogar") -> kids.start()

            // Auto Vision
            text.contains("abrir auto vision") || text.contains("abrir câmera") || text.contains("abrir camera") -> {
                if (reflection.openAutoVision()) "Abrindo Auto Vision." else "Não foi possível abrir o Auto Vision."
            }
            text.contains("fechar auto vision") || text.contains("fechar câmera") || text.contains("fechar camera") -> {
                if (reflection.closeAutoVision()) "Fechando Auto Vision." else "Comando enviado."
            }

            // Multi-telas
            text.contains("no painel") || text.contains("no cluster") -> {
                val pkg = if (text.contains("waze")) "com.waze" else "com.google.android.apps.maps"
                if (reflection.openOnCluster(pkg)) "Abrindo no painel de instrumentos." else "Falha ao abrir no cluster."
            }
            text.contains("tela do passageiro") -> {
                val pkg = if (text.contains("youtube")) "com.google.android.youtube" else "com.spotify.music"
                if (reflection.openOnPassengerScreen(pkg)) "Abrindo na tela do passageiro." else "Falha ao abrir na tela do passageiro."
            }

            // Telemetria BYD
            text.contains("pneu") || text.contains("pressão") -> reflection.getTyreInfo()
            text.contains("bateria") || text.contains("carga") -> reflection.getEnergyInfo()
            text.contains("qualidade do ar") || text.contains("pm2.5") -> reflection.getPm25Info()

            // Mídia via Shell
            text.contains("pausar") || text.contains("pause") -> {
                AdbShellHelper.dispatchMediaPause(); "Mídia pausada."
            }
            text.contains("continuar") || text.contains("despausar") -> {
                AdbShellHelper.dispatchMediaPlay(); "Retomando mídia."
            }
            text.contains("próxima") || text.contains("proxima") -> {
                AdbShellHelper.dispatchMediaNext(); "Próxima faixa."
            }
            text.contains("anterior") -> {
                AdbShellHelper.dispatchMediaPrev(); "Faixa anterior."
            }

            // Apps externos
            text.contains("waze") -> nav.openWaze(text.replace("abrir", "").replace("waze", "").trim())
            text.contains("mapa") || text.contains("navegar para") -> nav.openGoogleMaps(text)
            text.contains("spotify") || text.contains("tocar ") -> nav.openSpotify(text)
            text.contains("youtube") -> nav.openYouTube(text)

            // Hardware do carro
            text.contains("porta-malas") || text.contains("porta malas") -> {
                if (reflection.openTrunk()) "Porta-malas acionado via API nativa BYD."
                else byd.executeOption("trunk", if (text.contains("fechar")) "close" else "open").message
            }
            text.contains("girar tela") || text.contains("rotação") -> {
                if (reflection.togglePadRotation()) "Rotação da tela acionada."
                else byd.executeOption("screen.rotation", if (text.contains("vertical")) "vertical" else "horizontal").message
            }
            text.contains("teto solar") -> {
                val open = !text.contains("fechar")
                if (reflection.setSunroof(open)) "Teto solar acionado via API nativa BYD."
                else byd.executeOption("sunroof", if (open) "open" else "close").message
            }
            text.contains("ar condicionado") || text.contains("temperatura") || text.contains("desembaç") -> {
                val t = Regex("(\\d{2})").find(text)?.groupValues?.getOrNull(1)?.toIntOrNull()
                if (t != null && reflection.setAcTemp(t)) "Temperatura ajustada para ${t}°C."
                else if (text.contains("desligar") && reflection.setAcPower(false)) "Ar-condicionado desligado."
                else if (text.contains("ligar") && reflection.setAcPower(true)) "Ar-condicionado ligado."
                else byd.handleAcCommand(text)
            }
            text.contains("volume") -> {
                val v = Regex("(\\d{1,2})").find(text)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 15
                byd.executeRange("audio.volume", v).message
            }
            text.contains("vidro") || text.contains("janela") -> byd.handleWindowCommand(text)
            text.contains("rádio") || text.contains("radio") || text.contains("mudo") ->
                byd.handleRadioCommand(text)
            else -> "Comando recebido pelo Navi: $text"
        }
    }
}
