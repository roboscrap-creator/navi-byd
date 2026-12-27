package com.navi.byd.ui

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.navi.byd.kids.KidsQuizEngine
import java.util.Locale

class KidsActivity : Activity(), TextToSpeech.OnInitListener {
    private val engine = KidsQuizEngine()
    private var tts: TextToSpeech? = null
    private lateinit var display: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(28, 28, 28, 28)
        }

        val header = TextView(this).apply {
            text = "🌈  MODO INFANTIL"
            textSize = 24f
            setTextColor(Color.parseColor("#FDE047"))
            setPadding(0, 0, 0, 12)
        }

        display = TextView(this).apply {
            text = engine.start()
            textSize = 18f
            setTextColor(Color.WHITE)
            setPadding(24, 24, 24, 24)
            background = cardBg("#1E3A8A", "#60A5FA")
        }

        val quizRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 16, 0, 16)
        }

        quizRow.addView(actionBtn("Ver Resposta", "#16A34A", "#4ADE80") {
            val ans = engine.currentAnswer()
            display.text = ans
            speak(ans)
        })
        quizRow.addView(actionBtn("Próxima Pergunta", "#9333EA", "#C084FC") {
            val q = engine.nextQuestion()
            display.text = q
            speak(q)
        })

        val storiesTitle = TextView(this).apply {
            text = "📖  Histórias Infantis (toque para ouvir)"
            textSize = 16f
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(0, 16, 0, 8)
        }

        val storiesGrid = GridLayout(this).apply { columnCount = 2 }
        engine.stories.forEach { st ->
            storiesGrid.addView(gridBtn(st.title, "#0F766E", "#2DD4BF") {
                display.text = "${st.title}\n\n${st.text}"
                speak("${st.title}. ${st.text}")
            })
        }

        val videosTitle = TextView(this).apply {
            text = "🎵  Musiquinhas e Vídeos (até 5–6 anos)"
            textSize = 16f
            setTextColor(Color.parseColor("#F472B6"))
            setPadding(0, 20, 0, 8)
        }

        val videosGrid = GridLayout(this).apply { columnCount = 2 }
        engine.videos.forEach { v ->
            videosGrid.addView(gridBtn("▶  ${v.title}", "#BE185D", "#F472B6") {
                openYouTubeSearch(v.query)
            })
        }

        val backBtn = Button(this).apply {
            text = "Voltar ao Navi"
            textSize = 15f
            setTextColor(Color.WHITE)
            background = cardBg("#334155", "#64748B")
            setPadding(16, 18, 16, 18)
            setOnClickListener { finish() }
        }

        root.addView(header)
        root.addView(display)
        root.addView(quizRow)
        root.addView(storiesTitle)
        root.addView(storiesGrid)
        root.addView(videosTitle)
        root.addView(videosGrid)
        root.addView(backBtn)

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun openYouTubeSearch(query: String) {
        val url = "https://www.youtube.com/results?search_query=" + Uri.encode(query)
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            display.text = "YouTube não encontrado neste dispositivo."
        }
    }

    private fun actionBtn(label: String, fill: String, stroke: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        textSize = 14f
        setTextColor(Color.WHITE)
        background = cardBg(fill, stroke)
        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            setMargins(6, 0, 6, 0)
        }
        setPadding(12, 18, 12, 18)
        setOnClickListener { onClick() }
    }

    private fun gridBtn(label: String, fill: String, stroke: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        textSize = 13f
        setTextColor(Color.WHITE)
        background = cardBg(fill, stroke)
        gravity = Gravity.CENTER
        layoutParams = GridLayout.LayoutParams().apply {
            width = 0
            columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            setMargins(6, 6, 6, 6)
        }
        setPadding(12, 20, 12, 20)
        setOnClickListener { onClick() }
    }

    private fun cardBg(fill: String, stroke: String) = GradientDrawable().apply {
        cornerRadius = 18f
        setColor(Color.parseColor(fill))
        setStroke(2, Color.parseColor(stroke))
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("pt", "BR")
            speak(engine.currentQuestion())
        }
    }

    private fun speak(msg: String) {
        tts?.speak(msg, TextToSpeech.QUEUE_FLUSH, null, "kids_tts")
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}
