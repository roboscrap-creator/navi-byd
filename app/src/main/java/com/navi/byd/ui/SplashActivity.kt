package com.navi.byd.ui

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class SplashActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = FrameLayout(this).apply { setBackgroundColor(Color.parseColor("#060913")) }
        root.addView(OrbitalRingView(this))

        val center = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            alpha = 0f; scaleX = 0.86f; scaleY = 0.86f
        }
        center.addView(TextView(this).apply {
            text = "NAVI"; textSize = 54f; letterSpacing = 0.28f
            typeface = Typeface.create("sans-serif-light", Typeface.BOLD)
            setTextColor(Color.WHITE); gravity = Gravity.CENTER
            setShadowLayer(28f, 0f, 0f, Color.parseColor("#38BDF8"))
        })
        center.addView(TextView(this).apply {
            text = "BYD  •  INTELLIGENT COCKPIT"; textSize = 13f; letterSpacing = 0.22f
            setTextColor(Color.parseColor("#7DD3FC")); gravity = Gravity.CENTER
            setPadding(0, 14, 0, 0)
        })
        root.addView(center)
        setContentView(root)

        AnimatorSet().apply {
            interpolator = AccelerateDecelerateInterpolator()
            playTogether(
                ObjectAnimator.ofFloat(center, View.ALPHA, 0f, 1f).setDuration(900),
                ObjectAnimator.ofFloat(center, View.SCALE_X, 0.86f, 1f).setDuration(950),
                ObjectAnimator.ofFloat(center, View.SCALE_Y, 0.86f, 1f).setDuration(950)
            )
            start()
        }

        handler.postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 2100)
    }

    override fun onDestroy() { handler.removeCallbacksAndMessages(null); super.onDestroy() }

    private class OrbitalRingView(c: Context) : View(c) {
        private var angle = 0f; private var pulse = 0f
        private val rect = RectF()
        private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 10f; strokeCap = Paint.Cap.ROUND }
        private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1A38BDF8") }

        init {
            ValueAnimator.ofFloat(0f, 360f).apply {
                duration = 2600; repeatCount = ValueAnimator.INFINITE
                addUpdateListener { angle = it.animatedValue as Float; invalidate() }; start()
            }
            ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 1200; repeatMode = ValueAnimator.REVERSE; repeatCount = ValueAnimator.INFINITE
                addUpdateListener { pulse = it.animatedValue as Float }; start()
            }
        }

        override fun onDraw(canvas: Canvas) {
            val cx = width / 2f; val cy = height / 2f
            val r = (minOf(width, height) * 0.24f).coerceAtLeast(150f)
            canvas.drawCircle(cx, cy, r * (0.95f + 0.14f * pulse), glow)
            ring.shader = SweepGradient(cx, cy, intArrayOf(
                Color.parseColor("#38BDF8"), Color.parseColor("#818CF8"),
                Color.parseColor("#2DD4BF"), Color.parseColor("#F472B6"), Color.parseColor("#38BDF8")
            ), null)
            rect.set(cx - r, cy - r, cx + r, cy + r)
            canvas.save(); canvas.rotate(angle, cx, cy); canvas.drawOval(rect, ring); canvas.restore()
        }
    }
}
