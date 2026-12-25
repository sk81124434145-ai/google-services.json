package com.example.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import android.view.View
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal class FloatingBubbleView(context: Context) : View(context) {
    private val density = context.resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density

    var countdownText: String = "00:30"
    var progress: Float = 1f
    var lockedOutcome: String? = null
    var lockedDigit: Int? = null
    private var pulsePhase: Float = 0f

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val ringTrackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(3.5f)
        color = Color.parseColor("#1F3C6D")
    }
    private val ringActivePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(3.8f)
        strokeCap = Paint.Cap.ROUND
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4CF8FF")
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = dp(10.5f)
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = dp(14f)
    }
    private val arcRect = RectF()

    fun tickAnimation(deltaPhase: Float) {
        pulsePhase = (pulsePhase + deltaPhase) % (PI * 2.0).toFloat()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val r = (minOf(width, height) / 2f) - dp(4f)

        val accent = when (lockedOutcome) {
            "BIG" -> Color.parseColor("#00FF88")
            "SMALL" -> Color.parseColor("#B347FF")
            else -> Color.parseColor("#00D4FF")
        }

        // Subtle outer glow
        bgPaint.color = Color.argb((45 + 30 * sin(pulsePhase)).toInt().coerceIn(20, 90), Color.red(accent), Color.green(accent), Color.blue(accent))
        canvas.drawCircle(cx, cy, r + dp(3f), bgPaint)

        // Core obsidian disc
        bgPaint.color = Color.parseColor("#EE060B16")
        canvas.drawCircle(cx, cy, r, bgPaint)

        // Track ring
        val pad = dp(5f)
        arcRect.set(cx - r + pad, cy - r + pad, cx + r - pad, cy + r - pad)
        canvas.drawOval(arcRect, ringTrackPaint)

        // Countdown progress arc
        ringActivePaint.color = accent
        canvas.drawArc(arcRect, -90f, 360f * progress.coerceIn(0.05f, 1f), false, ringActivePaint)

        // Center text (shows locked digit + outcome or live timer)
        if (lockedDigit != null && lockedOutcome != null) {
            titlePaint.color = accent
            titlePaint.textSize = dp(9.5f)
            canvas.drawText(lockedOutcome!!, cx, cy - dp(5f), titlePaint)
            valuePaint.color = Color.WHITE
            valuePaint.textSize = dp(18f)
            canvas.drawText(lockedDigit.toString(), cx, cy + dp(13f), valuePaint)
        } else {
            titlePaint.color = Color.parseColor("#4CF8FF")
            titlePaint.textSize = dp(10f)
            canvas.drawText("P5.0", cx, cy - dp(4f), titlePaint)
            valuePaint.color = Color.WHITE
            valuePaint.textSize = dp(12.5f)
            canvas.drawText(countdownText, cx, cy + dp(12f), valuePaint)
        }

        // Blinking green live indicator dot
        val dotAlpha = (140 + 115 * ((sin(pulsePhase * 2f) + 1f) / 2f)).toInt().coerceIn(100, 255)
        dotPaint.color = Color.argb(dotAlpha, 0, 255, 136)
        canvas.drawCircle(cx + r * 0.62f, cy - r * 0.62f, dp(4.5f), dotPaint)
    }
}

internal class FloatingRadarScannerView(context: Context) : View(context) {
    private val density = context.resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density

    var sweepAngle: Float = 0f
    var wavePhase: Float = 0f
    var progress: Float = 0f
    var scanDigit: Int = 0
    var activeStepTitle: String = "SYNCING MATRIX..."

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val wavePath = Path()
    private val arcRect = RectF()
    private val barRect = RectF()
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4CF8FF")
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textAlign = Paint.Align.LEFT
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        // Left: Rotating dual-ring cyber radar
        val radarR = minOf(h * 0.38f, dp(36f))
        val cx = radarR + dp(10f)
        val cy = h * 0.44f

        // Dual staggered expanding sonar ping rings
        val ping1 = ((wavePhase / (PI.toFloat() * 2f)) % 1f)
        val ping2 = ((ping1 + 0.5f) % 1f)
        strokePaint.strokeWidth = dp(1.4f)
        strokePaint.color = Color.argb(((1f - ping1) * 140).toInt().coerceIn(0, 140), 0, 212, 255)
        canvas.drawCircle(cx, cy, radarR * ping1, strokePaint)
        strokePaint.color = Color.argb(((1f - ping2) * 120).toInt().coerceIn(0, 120), 0, 255, 136)
        canvas.drawCircle(cx, cy, radarR * ping2, strokePaint)

        strokePaint.strokeWidth = dp(1.2f)
        strokePaint.color = Color.parseColor("#2A4D7F")
        canvas.drawCircle(cx, cy, radarR, strokePaint)
        strokePaint.color = Color.parseColor("#5500D4FF")
        canvas.drawCircle(cx, cy, radarR * 0.66f, strokePaint)
        strokePaint.color = Color.parseColor("#4400FF88")
        canvas.drawCircle(cx, cy, radarR * 0.34f, strokePaint)

        // Outer sweeping neon arc + blip dot
        arcRect.set(cx - radarR, cy - radarR, cx + radarR, cy + radarR)
        canvas.save()
        canvas.rotate(sweepAngle, cx, cy)
        strokePaint.strokeWidth = dp(3.2f)
        strokePaint.strokeCap = Paint.Cap.ROUND
        strokePaint.shader = SweepGradient(
            cx,
            cy,
            intArrayOf(Color.TRANSPARENT, Color.parseColor("#00D4FF"), Color.parseColor("#00FF88")),
            floatArrayOf(0f, 0.55f, 1f)
        )
        canvas.drawArc(arcRect, 0f, 130f, false, strokePaint)
        strokePaint.shader = null
        fillPaint.color = Color.parseColor("#00FF88")
        canvas.drawCircle(cx + radarR - dp(6f), cy, dp(2.8f), fillPaint)
        canvas.restore()

        // Counter-rotating inner ring
        val innerR = radarR * 0.66f
        arcRect.set(cx - innerR, cy - innerR, cx + innerR, cy + innerR)
        canvas.save()
        canvas.rotate(-sweepAngle * 0.7f, cx, cy)
        strokePaint.strokeWidth = dp(2.0f)
        strokePaint.shader = SweepGradient(
            cx,
            cy,
            intArrayOf(Color.TRANSPARENT, Color.parseColor("#B347FF"), Color.parseColor("#4CF8FF")),
            floatArrayOf(0f, 0.6f, 1f)
        )
        canvas.drawArc(arcRect, 20f, 95f, false, strokePaint)
        strokePaint.shader = null
        canvas.restore()

        // Horizontal sweeping laser line over radar
        val laserFrac = (sin(wavePhase) + 1f) / 2f
        val laserY = (cy - radarR) + (radarR * 2f) * laserFrac
        strokePaint.strokeWidth = dp(1.4f)
        strokePaint.color = Color.argb(215, 0, 255, 136)
        canvas.drawLine(cx - radarR + dp(3f), laserY, cx + radarR - dp(3f), laserY, strokePaint)

        // Lock-on candidate digit + progress % in radar center
        textPaint.textSize = dp(14f)
        textPaint.color = Color.parseColor("#FFD13B")
        canvas.drawText(scanDigit.toString(), cx, cy + dp(1f), textPaint)
        textPaint.textSize = dp(9f)
        textPaint.color = Color.WHITE
        canvas.drawText("${(progress * 100).toInt()}%", cx, cy + dp(12f), textPaint)

        // Right: Oscilloscope + 10-bar spectrum equalizer with peak-hold dots
        val rightLeft = cx + radarR + dp(14f)
        val rightRight = w - dp(8f)
        val rightW = (rightRight - rightLeft).coerceAtLeast(dp(40f))

        // Wave area
        val waveTop = dp(8f)
        val waveH = dp(24f)
        val waveMid = waveTop + waveH / 2f
        wavePath.reset()
        val samples = 24
        for (i in 0..samples) {
            val t = i.toFloat() / samples.toFloat()
            val x = rightLeft + t * rightW
            val y = waveMid + sin(wavePhase * 1.4f + t * 9.5f) * (waveH * 0.42f)
            if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
        }
        strokePaint.strokeWidth = dp(2f)
        strokePaint.color = Color.parseColor("#4CF8FF")
        canvas.drawPath(wavePath, strokePaint)

        // 10-bar equalizer with peak-hold indicator dots
        val barsTop = waveTop + waveH + dp(6f)
        val barsH = dp(26f)
        val gap = dp(3f)
        val barW = ((rightW - gap * 9) / 10f).coerceAtLeast(dp(3f))
        for (i in 0 until 10) {
            val active = i == scanDigit
            val frac = if (active) 0.88f else (0.26f + 0.62f * ((sin(wavePhase + i * 0.8f) + 1f) / 2f))
            val bh = barsH * frac
            val left = rightLeft + i * (barW + gap)
            val top = barsTop + barsH - bh
            barRect.set(left, top, left + barW, barsTop + barsH)
            val barColor = when {
                active -> Color.parseColor("#FFD13B")
                i == 0 || i == 5 -> Color.parseColor("#B347FF")
                i % 2 == 1 -> Color.parseColor("#00FF88")
                else -> Color.parseColor("#FF2E55")
            }
            fillPaint.color = barColor
            canvas.drawRoundRect(barRect, dp(2f), dp(2f), fillPaint)
            // Peak-hold dot
            val dotY = (top - dp(3.5f)).coerceAtLeast(barsTop)
            fillPaint.color = if (active) Color.WHITE else barColor
            canvas.drawCircle(left + barW / 2f, dotY, dp(1.5f), fillPaint)
        }

        // Bottom live diagnostic line + progress bar with laser shimmer
        subPaint.textSize = dp(9.5f)
        subPaint.color = Color.parseColor("#4CF8FF")
        canvas.drawText(activeStepTitle, dp(10f), h - dp(12f), subPaint)

        val pbTop = h - dp(6f)
        barRect.set(dp(10f), pbTop, w - dp(10f), h - dp(2f))
        fillPaint.color = Color.parseColor("#0B162C")
        canvas.drawRoundRect(barRect, dp(3f), dp(3f), fillPaint)

        val pbFillW = ((w - dp(20f)) * progress.coerceIn(0.06f, 1f))
        barRect.set(dp(10f), pbTop, dp(10f) + pbFillW, h - dp(2f))
        fillPaint.shader = LinearGradient(
            dp(10f), pbTop, dp(10f) + pbFillW, pbTop,
            intArrayOf(Color.parseColor("#1E78FF"), Color.parseColor("#00D4FF"), Color.parseColor("#00FF88")),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(barRect, dp(3f), dp(3f), fillPaint)
        fillPaint.shader = null

        val shimmerX = dp(10f) + pbFillW * ping1
        fillPaint.color = Color.argb(190, 255, 255, 255)
        canvas.drawCircle(shimmerX, (pbTop + h - dp(2f)) / 2f, dp(2.2f), fillPaint)
    }
}

internal class FloatingMomentumBarView(context: Context) : View(context) {
    private val density = context.resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density

    var bigPercent: Int = 50
        set(value) {
            field = value.coerceIn(10, 90)
            invalidate()
        }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val rect = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val rad = h / 2f
        rect.set(0f, 0f, w, h)
        fillPaint.color = Color.parseColor("#B347FF")
        canvas.drawRoundRect(rect, rad, rad, fillPaint)

        val bigW = w * (bigPercent / 100f)
        rect.set(0f, 0f, bigW, h)
        fillPaint.shader = LinearGradient(
            0f, 0f, bigW, 0f,
            Color.parseColor("#00FF88"),
            Color.parseColor("#4CF8FF"),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(rect, rad, rad, fillPaint)
        fillPaint.shader = null
    }
}
