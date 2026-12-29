package com.navi.byd.ui

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import com.navi.byd.byd.AdbShellHelper
import android.app.AlertDialog
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.navi.byd.byd.ShizukuBridge
import android.view.Gravity
import android.widget.EditText
import android.widget.GridLayout
import com.navi.byd.service.WakeWordService
import com.navi.byd.voice.VoiceRouter

class MainActivity : Activity() {

    private lateinit var router: VoiceRouter
    private lateinit var statusView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Thread { AdbShellHelper.enableWheelKeyService(); AdbShellHelper.allowNotificationListener() }.start()
        router = VoiceRouter(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0B0F19"))
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(this).apply {
            text = "NAVI  •  BYD DiLink"
            textSize = 26f
            setTextColor(Color.parseColor("#38BDF8"))
        }

        val subtitle = TextView(this).apply {
            text = "Comandos carregados: ${router.byd.listCommands().size} ações reais do veículo"
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 4, 0, 20)
        }

        statusView = TextView(this).apply {
            text = "Pronto. Toque em um atalho ou digite/fale um comando."
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(24, 20, 24, 20)
            background = cardBg("#1E293B", "#334155")
        }

        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 20, 0, 20)
        }

        val cmdInput = EditText(this).apply {
            hint = "Ex: ligar ar condicionado 21"
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            background = cardBg("#111827", "#334155")
            setPadding(20, 16, 20, 16)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val sendBtn = Button(this).apply {
            text = "Executar"
            setTextColor(Color.WHITE)
            background = cardBg("#0284C7", "#38BDF8")
            setPadding(24, 16, 24, 16)
            setOnClickListener {
                val txt = cmdInput.text.toString()
                if (txt.isNotBlank()) {
                    statusView.text = router.route(txt)
                    cmdInput.text.clear()
                }
            }
        }

        val micBtn = Button(this).apply {
            text = "🎤  ATIVAR ESCUTA NA CENTRAL"
            textSize = 16f
            setTextColor(Color.WHITE)
            background = cardBg("#0F766E", "#2DD4BF")
            setPadding(24, 22, 24, 22)
            setOnClickListener {
                val svc = Intent(this@MainActivity, WakeWordService::class.java).apply {
                    action = WakeWordService.ACTION_LISTEN_NOW
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(svc)
                else startService(svc)
                statusView.text = "Serviço de escuta contínua ativado."
            }
        }

        val grid = GridLayout(this).apply {
            columnCount = 2
            setPadding(0, 20, 0, 0)
        }

        val shortcuts = listOf(
            "Waze" to { router.nav.openWaze("") },
            "Google Maps" to { router.nav.openGoogleMaps("") },
            "Spotify" to { router.nav.openSpotify("") },
            "YouTube" to { router.nav.openYouTube("") },
            "Ligar Ar (21°C)" to { router.route("ar condicionado 21") },
            "Desligar Ar" to { router.route("desligar ar condicionado") },
            "Abrir Porta-malas" to { router.route("abrir porta-malas") },
            "Girar Tela (H)" to { router.route("girar tela horizontal") },
            "Abrir Teto Solar" to { router.route("abrir teto solar") },
            "Modo Infantil" to { startActivity(Intent(this@MainActivity, KidsActivity::class.java)); "Abrindo Modo Infantil..." }
        )

        shortcuts.forEach { (label, action) ->
            val b = Button(this).apply {
                text = label
                textSize = 14f
                setTextColor(Color.WHITE)
                background = cardBg("#1E293B", "#475569")
                gravity = Gravity.CENTER
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(8, 8, 8, 8)
                }
                setPadding(16, 22, 16, 22)
                setOnClickListener { statusView.text = action() }
            }
            grid.addView(b)
        }

        inputRow.addView(cmdInput)
        inputRow.addView(sendBtn)
        root.addView(title)
        root.addView(subtitle)
        root.addView(statusView)
        root.addView(inputRow)
        root.addView(micBtn)
        root.addView(grid)

        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
        ShizukuBridge.checkAndGuide(this)
        com.navi.byd.update.AppUpdater.check(this)

        try {
            val rootView = findViewById<android.view.ViewGroup>(android.R.id.content)
            val btnDiag = Button(this).apply {
                text = "🔍 Diagnosticar BYD (Song Plus)"
                setOnClickListener {
                    val res = com.navi.byd.byd.BydVehicleController(this@MainActivity).runBydDiagnostics()
                    val tv = TextView(this@MainActivity).apply {
                        text = res
                        setPadding(32, 24, 32, 24)
                        textSize = 13f
                    }
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Diagnóstico DiLink")
                        .setView(ScrollView(this@MainActivity).apply { addView(tv) })
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
            val lp = android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = android.view.Gravity.BOTTOM or android.view.Gravity.END
                setMargins(24, 24, 24, 24)
            }
            rootView.addView(btnDiag, lp)
        } catch (_: Exception) {}

    }

    private fun cardBg(fillHex: String, strokeHex: String) = GradientDrawable().apply {
        cornerRadius = 18f
        setColor(Color.parseColor(fillHex))
        setStroke(2, Color.parseColor(strokeHex))
    }
}
