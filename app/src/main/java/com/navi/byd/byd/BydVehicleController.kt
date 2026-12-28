package com.navi.byd.byd

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.IBinder
import android.os.Parcel
import android.util.Log
import com.navi.byd.R
import org.json.JSONArray
import org.json.JSONObject

data class BydCommandResult(
    val ok: Boolean, val commandId: String, val labelPt: String,
    val message: String, val deviceType: Int = -1, val featureId: Int = -1, val payloadValue: Int? = null
)

class BydVehicleController(private val context: Context) {
    private val map: Map<String, JSONObject> by lazy {
        try {
            val arr = JSONArray(context.resources.openRawResource(R.raw.vehicle_commands).bufferedReader().use { it.readText() })
            buildMap { for (i in 0 until arr.length()) { val o = arr.getJSONObject(i); put(o.getString("id"), o) } }
        } catch (e: Exception) { Log.e("NaviBYD", "Erro JSON", e); emptyMap() }
    }

    fun listCommands(): List<String> = map.keys.sorted()

    fun executeOption(id: String, opt: String): BydCommandResult {
        val c = map[id] ?: return BydCommandResult(false, id, id, "Comando '$id' não encontrado.")
        val label = c.optString("labelPt", id)
        val opts = c.optJSONObject("parameter")?.optJSONObject("options")
            ?: return BydCommandResult(false, id, label, "Sem opções nominais.")
        if (!opts.has(opt)) return BydCommandResult(false, id, label, "Opção '$opt' inválida.")
        return dispatch(c, id, label, opts.getInt(opt))
    }

    fun executeRange(id: String, v: Int): BydCommandResult {
        val c = map[id] ?: return BydCommandResult(false, id, id, "Comando '$id' não encontrado.")
        val label = c.optString("labelPt", id)
        val p = c.optJSONObject("parameter")
        val clamped = v.coerceIn(p?.optInt("min", Int.MIN_VALUE) ?: Int.MIN_VALUE, p?.optInt("max", Int.MAX_VALUE) ?: Int.MAX_VALUE)
        if (id == "audio.volume") {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, ((clamped / 39f) * max).toInt().coerceIn(0, max), 0)
            return BydCommandResult(true, id, label, "$label ajustado para $clamped/39.", payloadValue = clamped)
        }
        val off = c.optInt("valueOffset", 0)
        val encoded = if (c.optBoolean("inverted", false)) off - clamped else clamped + off
        return dispatch(c, id, label, encoded)
    }

    private fun dispatch(c: JSONObject, id: String, label: String, valRaw: Int): BydCommandResult {
        val dev = c.optInt("deviceType", -1)
        val feat = c.optInt("featureId", -1)
        val inv = c.optJSONObject("invocation")
        val sent = if (inv?.optString("type") == "binderCommand") sendBinder(inv, valRaw) else sendByd(dev, feat, valRaw)
        val modo = if (sent) "hardware BYD" else "modo seguro/simulação"
        return BydCommandResult(true, id, label, "$label → $modo (feature=$feat, val=$valRaw)", dev, feat, valRaw)
    }

    private fun sendBinder(inv: JSONObject, v: Int): Boolean {
        return try {
            val sm = Class.forName("android.os.ServiceManager")
            val b = sm.getMethod("getService", String::class.java).invoke(null, inv.optString("serviceName")) as? IBinder ?: return false
            val d = Parcel.obtain(); val r = Parcel.obtain()
            try {
                d.writeInterfaceToken(inv.optString("interfaceDescriptor"))
                d.writeInt(inv.optInt("commandCode", 0)); d.writeInt(v)
                b.transact(inv.optInt("transactionCode", 1), d, r, 0); r.readException(); true
            } finally {
                d.recycle(); r.recycle()
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun sendByd(dev: Int, feat: Int, v: Int): Boolean {
        return try {
            val sm = Class.forName("android.os.ServiceManager")
            if (sm.getMethod("getService", String::class.java).invoke(null, "autoservice") == null) return false
            // Tenta broadcast privilegiado via Shizuku caso ativo
            if (ShizukuBridge.hasPermission()) {
                val cmd = "am broadcast -a com.navi.byd.ACTION_BYD_FEATURE_SET --ei deviceType $dev --ei featureId $feat --ei value $v"
                val (ok, _) = ShizukuBridge.exec(cmd)
                if (ok) return true
            }
            context.sendBroadcast(Intent("com.navi.byd.ACTION_BYD_FEATURE_SET").apply {
                putExtra("deviceType", dev); putExtra("featureId", feat); putExtra("value", v)
            })
            true
        } catch (_: Exception) {
            false
        }
    }

    fun handleAcCommand(cmd: String): String {
        val t = Regex("(\\d{2})").find(cmd)?.groupValues?.getOrNull(1)?.toIntOrNull()
        return when {
            t != null && t in 17..33 -> executeRange("ac.temperature", t).message
            cmd.contains("desligar") || cmd.contains("apagar") -> executeOption("ac.power", "off").message
            cmd.contains("automátic") || cmd.contains("automatic") -> executeOption("ac.auto", "auto").message
            cmd.contains("desembaç") && cmd.contains("traseir") -> executeOption("ac.rearDefrost", "on").message
            cmd.contains("desembaç") -> executeOption("ac.frontDefrost", "on").message
            else -> executeOption("ac.power", "on").message
        }
    }

    fun handleWindowCommand(cmd: String): String {
        val w = when {
            cmd.contains("passageir") -> "window.passenger"
            cmd.contains("traseir") && cmd.contains("esquerd") -> "window.rearLeft"
            cmd.contains("traseir") && cmd.contains("direit") -> "window.rearRight"
            else -> "window.driver"
        }
        val a = when {
            cmd.contains("fechar") -> "close"
            cmd.contains("meio") || cmd.contains("metade") -> "half"
            cmd.contains("parar") -> "stop"
            else -> "open"
        }
        return executeOption(w, a).message
    }

    fun handleRadioCommand(cmd: String): String = when {
        cmd.contains("silenciar") || cmd.contains("mudo") -> executeOption("audio.mediaMute", "mute").message
        cmd.contains("ativar som") || cmd.contains("desmutar") -> executeOption("audio.mediaMute", "unmute").message
        else -> "Mídia/Rádio BYD: '$cmd' encaminhado."
    }

    fun runBydDiagnostics(): String {
        if (!ShizukuBridge.hasPermission()) {
            return "ERRO: Shizuku sem permissao ou inativo. Abra o Shizuku e autorize o Navi."
        }
        val (_, services) = ShizukuBridge.exec("dumpsys autoservice | head -n 40")
        val (_, pkgs) = ShizukuBridge.exec("dumpsys package com.byd.carsettings | grep -iE 'action|receiver|service' | head -n 30")
        val (_, prop) = ShizukuBridge.exec("getprop | grep -iE 'byd|dilink|version' | head -n 20")
        val report = buildString {
            appendLine("=== DIAGNOSTICO SONG PLUS (DiLink) ===")
            appendLine("[SHIZUKU] Ativo e Autorizado: SIM")
            appendLine("\n--- SERVICOS NATIVOS ---")
            appendLine(services.ifBlank { "(nenhum encontrado)" })
            appendLine("\n--- PACOTES BYD ---")
            appendLine(pkgs.ifBlank { "(nenhum encontrado)" })
            appendLine("\n--- PROPRIEDADES ---")
            appendLine(prop.ifBlank { "(nenhuma)" })
        }
        try {
            java.io.File("/sdcard/Download/diagnostico_byd.txt").writeText(report)
        } catch (_: Exception) {}
        return report
    }

}
