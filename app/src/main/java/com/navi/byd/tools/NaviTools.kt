package com.navi.byd.tools

import com.navi.byd.byd.AdbShellHelper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object NaviTools {

    private fun httpGet(urlStr: String, timeoutMs: Int = 8000): String? = try {
        val conn = URL(urlStr).openConnection() as HttpURLConnection
        conn.requestMethod = "GET"
        conn.connectTimeout = timeoutMs
        conn.readTimeout = timeoutMs
        conn.setRequestProperty("User-Agent", "NaviBYD/1.0")
        conn.inputStream.bufferedReader().readText()
    } catch (_: Exception) {
        null
    }

    /**
     * Clima atual via Open-Meteo (padrão Uberlândia - MG, sem precisar de API Key)
     */
    fun getWeather(lat: Double = -18.9186, lon: Double = -48.2772): String {
        val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current_weather=true"
        val body = httpGet(url) ?: return "Não foi possível consultar o clima agora."
        return try {
            val cw = JSONObject(body).getJSONObject("current_weather")
            val temp = cw.getDouble("temperature")
            val wind = cw.getDouble("windspeed")
            "Temperatura atual de ${temp.toInt()} graus, com ventos de ${wind.toInt()} quilômetros por hora."
        } catch (_: Exception) {
            "Erro ao ler os dados do clima."
        }
    }

    /**
     * Cotação de moedas via AwesomeAPI (Dólar, Euro, Bitcoin em Reais)
     */
    fun getCurrency(text: String): String {
        val par = when {
            text.contains("euro") -> "EUR-BRL" to "EURBRL"
            text.contains("bitcoin") || text.contains("btc") -> "BTC-BRL" to "BTCBRL"
            else -> "USD-BRL" to "USDBRL"
        }
        val body = httpGet("https://economia.awesomeapi.com.br/last/${par.first}")
            ?: return "Não foi possível consultar a cotação agora."
        return try {
            val obj = JSONObject(body).getJSONObject(par.second)
            val nome = obj.getString("name").substringBefore("/")
            val valor = obj.getString("bid").toDoubleOrNull() ?: return "Cotação indisponível."
            "$nome está cotado a R$ ${"%.2f".format(valor).replace('.', ',')}."
        } catch (_: Exception) {
            "Erro ao ler a cotação."
        }
    }

    /**
     * Notícias locais via Google News RSS (Brasil)
     */
    fun getLocalNews(cidade: String = "Uberlândia"): String {
        val q = URLEncoder.encode(cidade, "UTF-8")
        val xml = httpGet("https://news.google.com/rss/search?q=$q&hl=pt-BR&gl=BR&ceid=BR:pt-419")
            ?: return "Não foi possível buscar notícias de $cidade."
        val titles = Regex("<item>.*?<title>(.*?)</title>", RegexOption.DOT_MATCHES_ALL)
            .findAll(xml)
            .map { it.groupValues[1].replace(Regex("<!\\[CDATA\\[(.*?)]]>"), "$1").trim() }
            .take(3)
            .toList()
        return if (titles.isEmpty()) {
            "Nenhuma notícia recente encontrada para $cidade."
        } else {
            "Principais notícias de $cidade: " + titles.joinToString(". ")
        }
    }

    /**
     * Fecha um app em execução via ADB/Shizuku (am force-stop)
     */
    fun closeApp(text: String): String {
        val pkg = when {
            text.contains("waze") -> "com.waze"
            text.contains("spotify") -> "com.spotify.music"
            text.contains("youtube") -> "com.google.android.youtube"
            text.contains("mapa") || text.contains("maps") -> "com.google.android.apps.maps"
            else -> return "Qual aplicativo você quer fechar? Por exemplo: Waze, Spotify ou YouTube."
        }
        val ok = AdbShellHelper.exec("am force-stop $pkg").first
        return if (ok) "Aplicativo fechado." else "Não foi possível fechar o aplicativo."
    }
}
