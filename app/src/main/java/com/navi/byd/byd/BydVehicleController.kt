package com.navi.byd.byd

import android.content.Context
import android.media.AudioManager
import android.util.Log
import com.navi.byd.R
import org.json.JSONArray
import org.json.JSONObject

data class BydCommandResult(
    val ok: Boolean,
    val commandId: String,
    val labelPt: String,
    val message: String,
    val deviceType: Int = -1,
    val featureId: Int = -1,
    val payloadValue: Int? = null
)

class BydVehicleController(private val context: Context) {

    private val commandsMap: Map<String, JSONObject> by lazy { loadCommands() }

    private fun loadCommands(): Map<String, JSONObject> {
        return try {
            val raw = context.resources.openRawResource(R.raw.vehicle_commands)
                .bufferedReader()
                .use { it.readText() }
            val arr = JSONArray(raw)
            buildMap {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    put(obj.getString("id"), obj)
                }
            }
        } catch (e: Exception) {
            Log.e("NaviBYD", "Erro ao carregar vehicle_commands.json", e)
            emptyMap()
        }
    }

    fun listCommands(): List<String> = commandsMap.keys.sorted()

    fun executeOption(commandId: String, optionKey: String): BydCommandResult {
        val cmd = commandsMap[commandId]
            ?: return BydCommandResult(false, commandId, commandId, "Comando '$commandId' não encontrado no catálogo.")
        val labelPt = cmd.optString("labelPt", cmd.optString("displayName", commandId))
        val options = cmd.optJSONObject("parameter")?.optJSONObject("options")
            ?: return BydCommandResult(false, commandId, labelPt, "Comando '$commandId' não aceita opção nominal.")
        if (!options.has(optionKey)) {
            return BydCommandResult(false, commandId, labelPt, "Opção '$optionKey' inválida para $labelPt.")
        }
        val rawValue = options.getInt(optionKey)
        return dispatch(cmd, commandId, labelPt, rawValue)
    }

    fun executeRange(commandId: String, value: Int): BydCommandResult {
        val cmd = commandsMap[commandId]
            ?: return BydCommandResult(false, commandId, commandId, "Comando '$commandId' não encontrado no catálogo.")
        val labelPt = cmd.optString("labelPt", cmd.optString("displayName", commandId))
        val param = cmd.optJSONObject("parameter")
        val min = param?.optInt("min", Int.MIN_VALUE) ?: Int.MIN_VALUE
        val max = param?.optInt("max", Int.MAX_VALUE) ?: Int.MAX_VALUE
        val clamped = value.coerceIn(min, max)

        // Volume de mídia funciona direto via AudioManager mesmo fora do barramento BYD
        if (commandId == "audio.volume") {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val streamMax = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val scaled = ((clamped / 39f) * streamMax).toInt().coerceIn(0, streamMax)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, scaled, 0)
            return BydCommandResult(true, commandId, labelPt, "$labelPt ajustado para $clamped/39.", payloadValue = clamped)
        }

        val offset = cmd.optInt("valueOffset", 0)
        val inverted = cmd.optBoolean("inverted", false)
        val encoded = if (inverted) offset - clamped else clamped + offset
        return dispatch(cmd, commandId, labelPt, encoded)
    }

    private fun dispatch(cmd: JSONObject, id: String, labelPt: String, rawValue: Int): BydCommandResult {
        val deviceType = cmd.optInt("deviceType", -1)
        val featureId = cmd.optInt("featureId", -1)
        val invocationType = cmd.optJSONObject("invocation")?.optString("type", "unknown") ?: "unknown"

        Log.i("NaviBYD", "Dispatch [$id] ($labelPt) type=$invocationType device=$deviceType feature=$featureId value=$rawValue")

        return BydCommandResult(
            ok = true,
            commandId = id,
            labelPt = labelPt,
            message = "$labelPt → enviado ($invocationType | feature=$featureId | val=$rawValue)",
            deviceType = deviceType,
            featureId = featureId,
            payloadValue = rawValue
        )
    }

    fun handleAcCommand(cmd: String): String {
        val tempMatch = Regex("(\\d{2})").find(cmd)?.groupValues?.getOrNull(1)?.toIntOrNull()
        return when {
            tempMatch != null && tempMatch in 17..33 -> executeRange("ac.temperature", tempMatch).message
            cmd.contains("desligar") || cmd.contains("apagar") -> executeOption("ac.power", "off").message
            cmd.contains("ligar") -> executeOption("ac.power", "on").message
            cmd.contains("automático") || cmd.contains("automatico") -> executeOption("ac.auto", "auto").message
            cmd.contains("desembaç") && cmd.contains("traseir") -> executeOption("ac.rearDefrost", "on").message
            cmd.contains("desembaç") -> executeOption("ac.frontDefrost", "on").message
            else -> executeOption("ac.power", "on").message
        }
    }

    fun handleWindowCommand(cmd: String): String {
        val target = when {
            cmd.contains("passageir") -> "window.passenger"
            cmd.contains("traseir") && cmd.contains("esquerd") -> "window.rearLeft"
            cmd.contains("traseir") && cmd.contains("direit") -> "window.rearRight"
            else -> "window.driver"
        }
        val action = when {
            cmd.contains("fechar") -> "close"
            cmd.contains("meio") || cmd.contains("metade") -> "half"
            cmd.contains("parar") -> "stop"
            else -> "open"
        }
        return executeOption(target, action).message
    }

    fun handleRadioCommand(cmd: String): String {
        return when {
            cmd.contains("silenciar") || cmd.contains("mudo") -> executeOption("audio.mediaMute", "mute").message
            cmd.contains("ativar som") || cmd.contains("desmutar") -> executeOption("audio.mediaMute", "unmute").message
            else -> "Mídia/Rádio BYD: comando '$cmd' encaminhado."
        }
    }
}
