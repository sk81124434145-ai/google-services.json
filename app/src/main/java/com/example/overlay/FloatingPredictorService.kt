package com.example.overlay

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R
import com.example.data.TimerInterval
import com.example.ui.components.DemoPeriodClock
import com.example.ui.components.LockedPeriodPrediction
import com.example.ui.components.PredictionLockStore
import kotlin.math.abs

class FloatingPredictorService : Service() {

    private lateinit var windowManager: WindowManager
    private var rootView: FrameLayout? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var bubbleView: FloatingBubbleView? = null
    private var panelView: LinearLayout? = null

    // Dynamic panel widgets
    private val intervalTabs = mutableMapOf<TimerInterval, TextView>()
    private lateinit var periodIdText: TextView
    private lateinit var countdownText: TextView
    private lateinit var standbyContainer: LinearLayout
    private lateinit var standbyTitle: TextView
    private lateinit var analyzerView: FloatingRadarScannerView
    private lateinit var resultContainer: LinearLayout
    private lateinit var resultDigitBadge: TextView
    private lateinit var resultOutcomeText: TextView
    private lateinit var resultColorText: TextView
    private lateinit var resultMetricsText: TextView
    private lateinit var momentumBigText: TextView
    private lateinit var momentumSmallText: TextView
    private lateinit var momentumBar: FloatingMomentumBarView
    private lateinit var lockBannerText: TextView
    private lateinit var predictButton: TextView

    private var selectedInterval: TimerInterval = TimerInterval.SEC_30
    private var isExpanded: Boolean = true
    private var analyzingPeriodId: String? = null
    private var analyzeStartMillis: Long = 0L
    private val analyzeDurationMs = 1950L
    private var scanTickCounter = 0

    private val mainHandler = Handler(Looper.getMainLooper())
    private val tickRunnable = object : Runnable {
        override fun run() {
            updateLiveHud()
            mainHandler.postDelayed(this, 60L)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        if (!OverlayController.hasOverlayPermission(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        val notif = buildForegroundNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceCompat.startForeground(
                this,
                NOTIF_ID,
                notif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIF_ID, notif)
        }

        val wantExpanded = intent?.getBooleanExtra(EXTRA_START_EXPANDED, true) ?: true
        if (rootView == null) {
            isExpanded = wantExpanded
            buildAndAttachOverlay()
            mainHandler.post(tickRunnable)
        } else if (intent?.hasExtra(EXTRA_START_EXPANDED) == true) {
            setExpandedState(wantExpanded)
        }

        OverlayController.setRunning(true)
        return START_STICKY
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(tickRunnable)
        rootView?.let { view ->
            try {
                windowManager.removeView(view)
            } catch (_: Exception) {
                // Ignore if already detached
            }
        }
        rootView = null
        OverlayController.setRunning(false)
        super.onDestroy()
    }

    private fun dp(v: Float): Int = (v * resources.displayMetrics.density).toInt()
    private fun dpf(v: Float): Float = v * resources.displayMetrics.density

    private fun roundedBg(
        fillColor: String,
        strokeColor: String? = null,
        strokeWidthDp: Float = 1.2f,
        radiusDp: Float = 16f
    ): GradientDrawable = GradientDrawable().apply {
        setColor(Color.parseColor(fillColor))
        cornerRadius = dpf(radiusDp)
        if (strokeColor != null) {
            setStroke(dp(strokeWidthDp), Color.parseColor(strokeColor))
        }
    }

    private fun buildAndAttachOverlay() {
        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(18f)
            y = dp(120f)
        }
        layoutParams = params

        val container = FrameLayout(this)

        // Collapsed circular bubble
        val bubble = FloatingBubbleView(this).apply {
            layoutParams = FrameLayout.LayoutParams(dp(68f), dp(68f))
            visibility = if (isExpanded) View.GONE else View.VISIBLE
        }
        attachDragListener(bubble, tapToExpand = true)
        bubbleView = bubble
        container.addView(bubble)

        // Expanded compact analyzer HUD panel
        val panel = buildExpandedPanel().apply {
            visibility = if (isExpanded) View.VISIBLE else View.GONE
        }
        panelView = panel
        container.addView(panel)

        rootView = container
        windowManager.addView(container, params)
        updateLiveHud()
    }

    private fun buildExpandedPanel(): LinearLayout {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(dp(278f), FrameLayout.LayoutParams.WRAP_CONTENT)
            background = roundedBg(
                fillColor = "#F0050A14",
                strokeColor = "#00D4FF",
                strokeWidthDp = 1.6f,
                radiusDp = 18f
            )
            setPadding(dp(12f), dp(10f), dp(12f), dp(12f))
        }

        // Drag Handle Header Row
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setPadding(0, 0, 0, dp(8f))
        }

        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        titleCol.addView(TextView(this).apply {
            text = "PREDICTOR 5.0 HUD"
            textSize = 12f
            setTextColor(Color.parseColor("#4CF8FF"))
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        })
        titleCol.addView(TextView(this).apply {
            text = "● LIVE FLOATING OVERLAY"
            textSize = 8.5f
            setTextColor(Color.parseColor("#00FF88"))
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        })
        header.addView(titleCol)

        val openAppBtn = TextView(this).apply {
            text = "APP"
            textSize = 9.5f
            setTextColor(Color.parseColor("#4CF8FF"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = roundedBg("#1E00D4FF", "#6600D4FF", 1f, 8f)
            setPadding(dp(9f), dp(5f), dp(9f), dp(5f))
            setOnClickListener {
                val launch = Intent(this@FloatingPredictorService, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                startActivity(launch)
            }
        }
        header.addView(openAppBtn)

        val minBtn = TextView(this).apply {
            text = "—"
            textSize = 13f
            setTextColor(Color.parseColor("#EAF6FF"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(10f), dp(2f), dp(8f), dp(2f))
            setOnClickListener { setExpandedState(false) }
        }
        header.addView(minBtn)

        val closeBtn = TextView(this).apply {
            text = "✕"
            textSize = 12.5f
            setTextColor(Color.parseColor("#FF476F"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(6f), dp(2f), dp(4f), dp(2f))
            setOnClickListener { stopSelf() }
        }
        header.addView(closeBtn)

        attachDragListener(header, tapToExpand = false)
        panel.addView(header)

        // Interval Selector Row (30S / 1 MIN / 2 MIN)
        val tabRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8f) }
        }
        TimerInterval.entries.forEachIndexed { idx, interval ->
            val tab = TextView(this).apply {
                text = when (interval) {
                    TimerInterval.SEC_30 -> "30S"
                    TimerInterval.MIN_1 -> "1 MIN"
                    TimerInterval.MIN_2 -> "2 MIN"
                }
                textSize = 10.5f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setPadding(dp(6f), dp(6f), dp(6f), dp(6f))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (idx < TimerInterval.entries.lastIndex) marginEnd = dp(6f)
                }
                setOnClickListener {
                    if (selectedInterval != interval) {
                        selectedInterval = interval
                        analyzingPeriodId = null
                        updateIntervalTabsUi()
                        updateLiveHud()
                    }
                }
            }
            intervalTabs[interval] = tab
            tabRow.addView(tab)
        }
        panel.addView(tabRow)
        updateIntervalTabsUi()

        // Period ID + Countdown Strip
        val clockStrip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg("#DD091224", "#661F3C6D", 1f, 10f)
            setPadding(dp(10f), dp(7f), dp(10f), dp(7f))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8f) }
        }

        val periodCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        periodCol.addView(TextView(this).apply {
            text = "LIVE PERIOD"
            textSize = 8f
            setTextColor(Color.parseColor("#6E8EB0"))
            typeface = Typeface.DEFAULT_BOLD
        })
        periodIdText = TextView(this).apply {
            text = "--------"
            textSize = 12f
            setTextColor(Color.parseColor("#EAF6FF"))
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        periodCol.addView(periodIdText)
        clockStrip.addView(periodCol)

        countdownText = TextView(this).apply {
            text = "00:30"
            textSize = 15f
            setTextColor(Color.parseColor("#4CF8FF"))
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            background = roundedBg("#2400D4FF", "#AA00D4FF", 1f, 8f)
            setPadding(dp(10f), dp(3f), dp(10f), dp(3f))
        }
        clockStrip.addView(countdownText)
        panel.addView(clockStrip)

        // Stage Card (Standby / Analyzing / Locked Result)
        val stageFrame = FrameLayout(this).apply {
            background = roundedBg("#F2040812", "#881F3C6D", 1.2f, 14f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(9f) }
            minimumHeight = dp(112f)
        }

        // 1. Standby view
        standbyContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(10f), dp(18f), dp(10f), dp(18f))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        }
        standbyTitle = TextView(this).apply {
            text = "READY TO ANALYZE"
            textSize = 12f
            setTextColor(Color.parseColor("#4CF8FF"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        standbyContainer.addView(standbyTitle)
        standbyContainer.addView(TextView(this).apply {
            text = "Tap PREDICT below to scan & lock this round"
            textSize = 9.5f
            setTextColor(Color.parseColor("#98B8D9"))
            gravity = Gravity.CENTER
            setPadding(0, dp(4f), 0, 0)
        })
        stageFrame.addView(standbyContainer)

        // 2. Animated Radar/Spectrum Analyzer view
        analyzerView = FloatingRadarScannerView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                dp(116f)
            )
            visibility = View.GONE
        }
        stageFrame.addView(analyzerView)

        // 3. Locked Prediction Result view
        resultContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10f), dp(10f), dp(10f), dp(10f))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
            visibility = View.GONE
        }
        val topResRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(7f) }
        }
        resultDigitBadge = TextView(this).apply {
            text = "0"
            textSize = 24f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(dp(52f), dp(52f)).apply { marginEnd = dp(12f) }
            background = roundedBg("#2600FF88", "#00FF88", 2f, 26f)
        }
        topResRow.addView(resultDigitBadge)

        val resTextCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        resultOutcomeText = TextView(this).apply {
            text = "BIG"
            textSize = 20f
            setTextColor(Color.parseColor("#00FF88"))
            typeface = Typeface.DEFAULT_BOLD
        }
        resTextCol.addView(resultOutcomeText)
        resultColorText = TextView(this).apply {
            text = "GREEN"
            textSize = 10f
            setTextColor(Color.parseColor("#EAF6FF"))
            typeface = Typeface.DEFAULT_BOLD
        }
        resTextCol.addView(resultColorText)
        resultMetricsText = TextView(this).apply {
            text = "TREND 92% • WAVE 90% • CONF 91%"
            textSize = 8.5f
            setTextColor(Color.parseColor("#98B8D9"))
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setPadding(0, dp(2f), 0, 0)
        }
        resTextCol.addView(resultMetricsText)
        topResRow.addView(resTextCol)
        resultContainer.addView(topResRow)

        val momRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(3f) }
        }
        momentumBigText = TextView(this).apply {
            text = "BIG 50%"
            textSize = 8.5f
            setTextColor(Color.parseColor("#00FF88"))
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        momentumSmallText = TextView(this).apply {
            text = "SMALL 50%"
            textSize = 8.5f
            setTextColor(Color.parseColor("#B347FF"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        momRow.addView(momentumBigText)
        momRow.addView(momentumSmallText)
        resultContainer.addView(momRow)

        momentumBar = FloatingMomentumBarView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(6f)
            ).apply { bottomMargin = dp(7f) }
        }
        resultContainer.addView(momentumBar)

        lockBannerText = TextView(this).apply {
            text = "LOCKED • NEXT IN 00:30"
            textSize = 8.5f
            setTextColor(Color.parseColor("#FFB800"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = roundedBg("#24FFB800", "#88FFB800", 1f, 7f)
            setPadding(dp(6f), dp(4f), dp(6f), dp(4f))
        }
        resultContainer.addView(lockBannerText)
        stageFrame.addView(resultContainer)

        panel.addView(stageFrame)

        // Period-Locked Action Button
        predictButton = TextView(this).apply {
            text = "⚡ PREDICT SIGNAL"
            textSize = 12.5f
            setTextColor(Color.parseColor("#04070F"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = roundedBg("#00FF88", "#4CF8FF", 1.2f, 12f)
            setPadding(dp(12f), dp(11f), dp(12f), dp(11f))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener { onPredictTapped() }
        }
        panel.addView(predictButton)

        // Tiny compliance note
        panel.addView(TextView(this).apply {
            text = "Simulated engine • 1 locked signal per Period ID"
            textSize = 8f
            setTextColor(Color.parseColor("#5C7CA1"))
            gravity = Gravity.CENTER
            setPadding(0, dp(6f), 0, 0)
        })

        return panel
    }

    private fun onPredictTapped() {
        val state = DemoPeriodClock.compute(selectedInterval)
        val scopeKey = "OVERLAY:${selectedInterval.name}"
        val alreadyLocked = PredictionLockStore.get(scopeKey, state.currentPeriodId)
        if (alreadyLocked != null || analyzingPeriodId == state.currentPeriodId) {
            return
        }
        analyzingPeriodId = state.currentPeriodId
        analyzeStartMillis = System.currentTimeMillis()
        updateLiveHud()
    }

    private fun updateIntervalTabsUi() {
        intervalTabs.forEach { (interval, tv) ->
            val active = interval == selectedInterval
            tv.background = if (active) {
                roundedBg("#3300D4FF", "#4CF8FF", 1.1f, 8f)
            } else {
                roundedBg("#CC0B1426", "#441F3C6D", 0.8f, 8f)
            }
            tv.setTextColor(Color.parseColor(if (active) "#4CF8FF" else "#98B8D9"))
        }
    }

    private fun updateLiveHud() {
        val periodState = DemoPeriodClock.compute(selectedInterval)
        val scopeKey = "OVERLAY:${selectedInterval.name}"
        val periodId = periodState.currentPeriodId

        // Cancel stale analysis if timer rolled over mid-scan
        if (analyzingPeriodId != null && analyzingPeriodId != periodId) {
            analyzingPeriodId = null
        }

        val locked = PredictionLockStore.get(scopeKey, periodId)
        val isAnalyzing = analyzingPeriodId == periodId && locked == null

        // Update collapsed floating bubble
        bubbleView?.let { b ->
            b.countdownText = periodState.formattedCountdown
            b.progress = periodState.progress
            b.lockedOutcome = locked?.outcome
            b.lockedDigit = locked?.digit
            b.tickAnimation(0.14f)
        }

        if (!isExpanded) return

        periodIdText.text = periodId
        countdownText.text = periodState.formattedCountdown

        if (isAnalyzing) {
            val elapsed = System.currentTimeMillis() - analyzeStartMillis
            val progress = (elapsed.toFloat() / analyzeDurationMs.toFloat()).coerceIn(0f, 1f)
            if (elapsed >= analyzeDurationMs) {
                val created = PredictionLockStore.getOrCreate(scopeKey, periodId, selectedInterval)
                analyzingPeriodId = null
                renderLockedState(created, periodState.formattedCountdown)
            } else {
                standbyContainer.visibility = View.GONE
                resultContainer.visibility = View.GONE
                analyzerView.visibility = View.VISIBLE

                scanTickCounter++
                analyzerView.progress = progress
                analyzerView.sweepAngle = (analyzerView.sweepAngle + 14f) % 360f
                analyzerView.wavePhase = (analyzerView.wavePhase + 0.34f) % (Math.PI * 2.0).toFloat()
                if (scanTickCounter % 2 == 0) {
                    analyzerView.scanDigit = (scanTickCounter * 3 + abs(periodId.hashCode())) % 10
                }
                analyzerView.activeStepTitle = when {
                    progress < 0.22f -> "STEP 1/5 • SYNCING UTC PERIOD SEED"
                    progress < 0.44f -> "STEP 2/5 • SCANNING 0–9 SPECTRUM"
                    progress < 0.66f -> "STEP 3/5 • COLOR HARMONIC PULSE"
                    progress < 0.86f -> "STEP 4/5 • BIG / SMALL MOMENTUM"
                    else -> "STEP 5/5 • LOCKING ROUND SIGNAL..."
                }
                analyzerView.invalidate()

                predictButton.text = "ANALYZING... ${(progress * 100).toInt()}%"
                predictButton.isEnabled = false
                predictButton.background = roundedBg("#2600D4FF", "#6600D4FF", 1f, 12f)
                predictButton.setTextColor(Color.parseColor("#4CF8FF"))
            }
        } else if (locked != null) {
            renderLockedState(locked, periodState.formattedCountdown)
        } else {
            analyzerView.visibility = View.GONE
            resultContainer.visibility = View.GONE
            standbyContainer.visibility = View.VISIBLE
            standbyTitle.text = "ROUND #${periodId.takeLast(4)} READY"

            predictButton.text = "⚡ PREDICT SIGNAL"
            predictButton.isEnabled = true
            predictButton.background = roundedBg("#00FF88", "#4CF8FF", 1.2f, 12f)
            predictButton.setTextColor(Color.parseColor("#04070F"))
        }
    }

    private fun renderLockedState(locked: LockedPeriodPrediction, formattedCountdown: String) {
        standbyContainer.visibility = View.GONE
        analyzerView.visibility = View.GONE
        resultContainer.visibility = View.VISIBLE

        val outcomeHex = if (locked.outcome == "BIG") "#00FF88" else "#B347FF"
        val digitColorHex = when (locked.digit) {
            0, 5 -> "#B347FF"
            1, 3, 7, 9 -> "#00FF88"
            else -> "#FF2E55"
        }

        resultDigitBadge.text = locked.digit.toString()
        resultDigitBadge.background = roundedBg("#26${digitColorHex.removePrefix("#")}", digitColorHex, 2f, 26f)
        resultOutcomeText.text = locked.outcome
        resultOutcomeText.setTextColor(Color.parseColor(outcomeHex))
        resultColorText.text = locked.colorLabel
        resultMetricsText.text = "TREND ${locked.trendIndex}% • WAVE ${locked.waveSync}% • CONF ${locked.confidenceScore}%"
        momentumBigText.text = "BIG ${locked.bigBiasPercent}%"
        momentumSmallText.text = "SMALL ${locked.smallBiasPercent}%"
        momentumBar.bigPercent = locked.bigBiasPercent
        lockBannerText.text = "LOCKED #${locked.periodId.takeLast(4)} • NEXT IN $formattedCountdown"

        predictButton.text = "LOCKED ($formattedCountdown)"
        predictButton.isEnabled = false
        predictButton.background = roundedBg("#1E13223F", "#88FFB800", 1f, 12f)
        predictButton.setTextColor(Color.parseColor("#FFB800"))
    }

    private fun setExpandedState(expanded: Boolean) {
        isExpanded = expanded
        bubbleView?.visibility = if (expanded) View.GONE else View.VISIBLE
        panelView?.visibility = if (expanded) View.VISIBLE else View.GONE
        rootView?.let { v ->
            layoutParams?.let { lp ->
                val screenW = resources.displayMetrics.widthPixels
                val viewW = if (expanded) dp(278f) else dp(68f)
                lp.x = lp.x.coerceIn(dp(6f), (screenW - viewW - dp(6f)).coerceAtLeast(dp(6f)))
                try {
                    windowManager.updateViewLayout(v, lp)
                } catch (_: Exception) {
                    // Ignore if detached
                }
            }
        }
        updateLiveHud()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachDragListener(target: View, tapToExpand: Boolean) {
        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var moved = false

        target.setOnTouchListener { _, event ->
            val lp = layoutParams ?: return@setOnTouchListener false
            val root = rootView ?: return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = lp.x
                    initialY = lp.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    moved = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (abs(dx) > touchSlop || abs(dy) > touchSlop) {
                        moved = true
                    }
                    val screenW = resources.displayMetrics.widthPixels
                    val screenH = resources.displayMetrics.heightPixels
                    val currentW = if (isExpanded) dp(278f) else dp(68f)
                    val maxX = (screenW - currentW).coerceAtLeast(0)
                    val maxY = (screenH - dp(90f)).coerceAtLeast(0)
                    lp.x = (initialX + dx).coerceIn(0, maxX)
                    lp.y = (initialY + dy).coerceIn(dp(24f), maxY)
                    try {
                        windowManager.updateViewLayout(root, lp)
                    } catch (_: Exception) {
                    }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (!moved && tapToExpand) {
                        setExpandedState(true)
                    } else if (!isExpanded) {
                        // Snap collapsed bubble smoothly to nearest edge
                        val screenW = resources.displayMetrics.widthPixels
                        val bubbleSize = dp(68f)
                        lp.x = if (lp.x + bubbleSize / 2 < screenW / 2) dp(8f) else (screenW - bubbleSize - dp(8f))
                        try {
                            windowManager.updateViewLayout(root, lp)
                        } catch (_: Exception) {
                        }
                    }
                    true
                }

                else -> false
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.overlay_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.overlay_channel_desc)
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildForegroundNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val openPending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, FloatingPredictorService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.overlay_notif_title))
            .setContentText(getString(R.string.overlay_notif_text))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openPending)
            .addAction(0, getString(R.string.overlay_action_stop), stopPending)
            .build()
    }

    companion object {
        const val ACTION_SHOW = "com.example.overlay.SHOW"
        const val ACTION_STOP = "com.example.overlay.STOP"
        const val EXTRA_START_EXPANDED = "extra_start_expanded"
        private const val CHANNEL_ID = "predictor_floating_hud_channel"
        private const val NOTIF_ID = 5009
    }
}
