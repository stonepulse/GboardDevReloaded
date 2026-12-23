package com.gboarddev.service

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.gboarddev.R
import com.gboarddev.data.model.PendingFlagAction
import java.io.File
import java.util.ArrayDeque
import kotlin.math.PI
import kotlin.math.sin

/**
 * Informative M3 Expressive TYPE_ACCESSIBILITY_OVERLAY progress & verification curtain.
 * - Custom sinusoidal WavyLinearProgressView (forward wave on write, REVERSE wave on verify/countdown)
 * - 3-step stage indicator pills (Write -> Restart -> Verify)
 * - Recent operations log (last 5 actions)
 * - Live verification summary with explicit confirmation & manual Done button
 */
class ApplyingOverlayController(private val context: Context) {

    private val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var rootView: View? = null
    private var titleView: TextView? = null
    private var counterView: TextView? = null
    private var stageViews: List<TextView> = emptyList()
    private var wavyBar: WavyLinearProgressView? = null
    private var flagPillView: TextView? = null
    private var logHeaderView: TextView? = null
    private var logContainerView: TextView? = null
    private var statusView: TextView? = null
    private var detailsView: TextView? = null
    private var actionButtonView: TextView? = null

    private var accentColor: Int = Color.BLUE
    private var doneAccentColor: Int = 0xFF188038.toInt()
    private var warningAccentColor: Int = 0xFFE37400.toInt()
    private var trackColor: Int = Color.LTGRAY
    private var pillBgColor: Int = Color.LTGRAY
    private var textPrimaryColor: Int = Color.BLACK
    private var textSecondaryColor: Int = Color.DKGRAY
    private var isDarkMode: Boolean = false

    private val recentLogs = ArrayDeque<String>(5)

    private val pixelTypeface: Typeface by lazy {
        runCatching {
            val flex = File("/product/fonts/GoogleSansFlex-Regular.ttf")
            if (flex.exists()) Typeface.createFromFile(flex) else Typeface.SANS_SERIF
        }.getOrDefault(Typeface.SANS_SERIF)
    }

    fun show(total: Int, firstAction: PendingFlagAction, onCancel: () -> Unit) {
        mainHandler.post {
            runCatching {
                removeViewInternal()
                recentLogs.clear()
                val view = buildOverlayView(onCancel)
                rootView = view

                val params = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.CENTER
                }
                wm.addView(view, params)
                updateStages(activeStage = 0, allDone = false, isWarning = false)
                bindAction(completed = 0, total = total, action = firstAction)
                wavyBar?.setReverseWave(false)

                view.alpha = 0f
                view.animate().alpha(1f).setDuration(140L).start()
                (view as? FrameLayout)?.getChildAt(0)?.let { card ->
                    card.scaleX = 0.94f
                    card.scaleY = 0.94f
                    card.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(220L)
                        .setInterpolator(OvershootInterpolator(1.15f))
                        .start()
                }
            }
        }
    }

    fun recordCompletedAndAdvance(
        completedAction: PendingFlagAction,
        completed: Int,
        total: Int,
        nextAction: PendingFlagAction
    ) {
        mainHandler.post {
            if (rootView == null) return@post
            runCatching {
                pushLogLine(completedAction)
                updateStages(activeStage = 0, allDone = false, isWarning = false)
                wavyBar?.setReverseWave(false)
                bindAction(completed = completed, total = total, action = nextAction)
            }
        }
    }

    fun recordLastCompleted(completedAction: PendingFlagAction, total: Int) {
        mainHandler.post {
            if (rootView == null) return@post
            runCatching {
                pushLogLine(completedAction)
                counterView?.text = context.getString(R.string.overlay_step_counter, total, total)
                wavyBar?.setProgress(0.84f, animated = true)
            }
        }
    }

    fun showRestarting() {
        mainHandler.post {
            if (rootView == null) return@post
            runCatching {
                updateStages(activeStage = 1, allDone = false, isWarning = false)
                wavyBar?.setReverseWave(true)
                wavyBar?.setProgress(0.91f, animated = true)
                statusView?.setTextColor(textSecondaryColor)
                statusView?.text = context.getString(R.string.overlay_status_restarting)
                actionButtonView?.visibility = View.GONE
            }
        }
    }

    fun showVerifying() {
        mainHandler.post {
            if (rootView == null) return@post
            runCatching {
                updateStages(activeStage = 2, allDone = false, isWarning = false)
                wavyBar?.setReverseWave(true)
                wavyBar?.setProgress(0.97f, animated = true)
                statusView?.setTextColor(accentColor)
                statusView?.text = context.getString(R.string.overlay_status_verifying)
                actionButtonView?.visibility = View.GONE
            }
        }
    }

    fun showVerifiedResult(
        summaryText: String,
        detailLines: List<String>,
        allVerified: Boolean,
        onDismiss: () -> Unit
    ) {
        mainHandler.post {
            if (rootView == null) return@post
            runCatching {
                val resultColor = if (allVerified) doneAccentColor else warningAccentColor
                updateStages(activeStage = 3, allDone = true, isWarning = !allVerified)
                wavyBar?.setColors(active = resultColor, track = trackColor)
                wavyBar?.setReverseWave(true)

                counterView?.setTextColor(resultColor)
                counterView?.text = if (allVerified) "✓" else "!"
                flagPillView?.visibility = View.GONE
                statusView?.setTextColor(resultColor)
                statusView?.typeface = Typeface.create(pixelTypeface, Typeface.BOLD)
                statusView?.text = summaryText

                if (detailLines.isNotEmpty()) {
                    detailsView?.visibility = View.VISIBLE
                    detailsView?.text = detailLines.joinToString("\n")
                } else {
                    detailsView?.visibility = View.GONE
                }

                actionButtonView?.apply {
                    visibility = View.VISIBLE
                    text = context.getString(R.string.overlay_done_btn)
                    setTextColor(if (isDarkMode) 0xFF0E1410.toInt() else Color.WHITE)
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = dp(22).toFloat()
                        setColor(resultColor)
                    }
                    setOnClickListener { onDismiss() }
                }

                // Reverse wavy countdown bar (2.6s when all verified, 3.6s when partial warning)
                val countdownMs = if (allVerified) 2600L else 3600L
                wavyBar?.startReverseDrainCountdown(durationMs = countdownMs) {
                    onDismiss()
                }
            }
        }
    }

    fun hide() {
        mainHandler.post {
            removeViewInternal()
        }
    }

    private fun removeViewInternal() {
        wavyBar?.cancelAnimations()
        rootView?.let { v ->
            runCatching { wm.removeView(v) }
        }
        rootView = null
        titleView = null
        counterView = null
        stageViews = emptyList()
        wavyBar = null
        flagPillView = null
        logHeaderView = null
        logContainerView = null
        statusView = null
        detailsView = null
        actionButtonView = null
    }

    private fun pushLogLine(action: PendingFlagAction) {
        val line = when {
            action.isClearAllOverrides -> "✓ Clear all overrides"
            action.isClearOverride -> "✓ ${action.flagId} → CLEAR"
            else -> "✓ ${action.flagId} → ${action.newValue.orEmpty()}"
        }
        if (recentLogs.size >= 5) recentLogs.removeFirst()
        recentLogs.addLast(line)
        logHeaderView?.visibility = View.VISIBLE
        logContainerView?.visibility = View.VISIBLE
        logContainerView?.text = recentLogs.joinToString("\n")
    }

    private fun updateStages(activeStage: Int, allDone: Boolean, isWarning: Boolean) {
        val doneColor = if (isWarning) warningAccentColor else doneAccentColor
        stageViews.forEachIndexed { idx, tv ->
            val completed = allDone || idx < activeStage
            val active = !allDone && idx == activeStage
            val bg = when {
                completed -> ColorUtils.setAlphaComponent(doneColor, if (isDarkMode) 56 else 36)
                active -> ColorUtils.setAlphaComponent(accentColor, if (isDarkMode) 68 else 42)
                else -> pillBgColor
            }
            val fg = when {
                completed -> doneColor
                active -> accentColor
                else -> textSecondaryColor
            }
            tv.setTextColor(fg)
            tv.typeface = Typeface.create(pixelTypeface, if (active || completed) Typeface.BOLD else Typeface.NORMAL)
            tv.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(14).toFloat()
                setColor(bg)
            }
        }
    }

    private fun bindAction(completed: Int, total: Int, action: PendingFlagAction) {
        val safeTotal = total.coerceAtLeast(1)
        val stepIndex = (completed + 1).coerceAtMost(safeTotal)
        counterView?.setTextColor(accentColor)
        counterView?.text = context.getString(R.string.overlay_step_counter, stepIndex, safeTotal)
        val frac = (completed.toFloat() / safeTotal * 0.80f).coerceIn(0.06f, 0.82f)
        wavyBar?.setProgress(frac, animated = true)

        flagPillView?.visibility = View.VISIBLE
        statusView?.setTextColor(textSecondaryColor)
        statusView?.typeface = pixelTypeface
        if (action.isClearAllOverrides) {
            flagPillView?.text = context.getString(R.string.clear_all_action_label)
            statusView?.text = context.getString(R.string.overlay_status_clearing_all)
        } else if (action.isClearOverride) {
            flagPillView?.text = "${action.flagId} → CLEAR"
            statusView?.text = context.getString(R.string.overlay_status_clearing)
        } else {
            flagPillView?.text = "${action.flagId} → ${action.newValue.orEmpty()}"
            statusView?.text = context.getString(R.string.overlay_status_writing)
        }
    }

    private fun buildOverlayView(onCancel: () -> Unit): View {
        isDarkMode = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

        val backdropBase = sysColor(
            if (isDarkMode) android.R.color.system_neutral1_900 else android.R.color.system_neutral1_50,
            if (isDarkMode) 0xFF111318.toInt() else 0xFFF8F9FA.toInt()
        )
        val backdropColor = ColorUtils.setAlphaComponent(backdropBase, 0xFF)
        val cardBg = sysColor(
            if (isDarkMode) android.R.color.system_neutral1_800 else android.R.color.system_neutral1_0,
            if (isDarkMode) 0xFF1D2026.toInt() else Color.WHITE
        )
        accentColor = sysColor(
            if (isDarkMode) android.R.color.system_accent1_200 else android.R.color.system_accent1_600,
            if (isDarkMode) 0xFFA8C7FA.toInt() else 0xFF0B57D0.toInt()
        )
        doneAccentColor = if (isDarkMode) 0xFF81C995.toInt() else 0xFF188038.toInt()
        warningAccentColor = if (isDarkMode) 0xFFFDD663.toInt() else 0xFFC56B00.toInt()
        val strokeColor = ColorUtils.setAlphaComponent(accentColor, if (isDarkMode) 96 else 72)

        textPrimaryColor = sysColor(
            if (isDarkMode) android.R.color.system_neutral1_50 else android.R.color.system_neutral1_900,
            if (isDarkMode) 0xFFE8EAED.toInt() else 0xFF1F1F1F.toInt()
        )
        textSecondaryColor = sysColor(
            if (isDarkMode) android.R.color.system_neutral2_200 else android.R.color.system_neutral2_600,
            if (isDarkMode) 0xFFBDC1C6.toInt() else 0xFF5F6368.toInt()
        )
        pillBgColor = sysColor(
            if (isDarkMode) android.R.color.system_neutral1_700 else android.R.color.system_neutral1_100,
            if (isDarkMode) 0xFF292D36.toInt() else 0xFFEFF2F7.toInt()
        )
        trackColor = ColorUtils.setAlphaComponent(accentColor, if (isDarkMode) 52 else 40)

        val backdrop = FrameLayout(context).apply {
            setBackgroundColor(backdropColor)
            isClickable = true
            isFocusable = false
        }

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(22), dp(22), dp(20))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(32).toFloat()
                setColor(cardBg)
                setStroke(dpF(1.4f).toInt().coerceAtLeast(1), strokeColor)
            }
            elevation = dp(12).toFloat()
        }

        val title = TextView(context).apply {
            text = context.getString(R.string.overlay_title_applying)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            setTextColor(textPrimaryColor)
            typeface = Typeface.create(pixelTypeface, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        titleView = title
        card.addView(title, matchWrap())

        val counter = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setTextColor(accentColor)
            typeface = Typeface.create(pixelTypeface, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        counterView = counter
        card.addView(counter, matchWrap(top = dp(4)))

        // 3-step stage indicator row
        val stagesRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val stageLabels = listOf(
            R.string.overlay_stage_write,
            R.string.overlay_stage_restart,
            R.string.overlay_stage_verify
        )
        stageViews = stageLabels.mapIndexed { idx, resId ->
            TextView(context).apply {
                text = "${idx + 1}. ${context.getString(resId)}"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                setPadding(dp(8), dp(6), dp(8), dp(6))
            }.also { tv ->
                stagesRow.addView(
                    tv,
                    LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                        marginStart = if (idx == 0) 0 else dp(4)
                        marginEnd = if (idx == stageLabels.lastIndex) 0 else dp(4)
                    }
                )
            }
        }
        card.addView(stagesRow, matchWrap(top = dp(12)))

        // Custom M3 Expressive Wavy Linear Progress Bar (supports reverse wavy flow & countdown drain)
        val bar = WavyLinearProgressView(context).apply {
            setColors(active = accentColor, track = trackColor)
        }
        wavyBar = bar
        card.addView(
            bar,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(22)).apply {
                topMargin = dp(14)
                bottomMargin = dp(12)
            }
        )

        val flagPill = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setTextColor(textPrimaryColor)
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
            maxLines = 3
            ellipsize = TextUtils.TruncateAt.END
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(16).toFloat()
                setColor(pillBgColor)
            }
        }
        flagPillView = flagPill
        card.addView(flagPill, matchWrap())

        val status = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            setTextColor(textSecondaryColor)
            typeface = pixelTypeface
            gravity = Gravity.CENTER
        }
        statusView = status
        card.addView(status, matchWrap(top = dp(10)))

        val details = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
            setTextColor(textSecondaryColor)
            typeface = Typeface.MONOSPACE
            gravity = Gravity.START
            visibility = View.GONE
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(14).toFloat()
                setColor(pillBgColor)
            }
        }
        detailsView = details
        card.addView(details, matchWrap(top = dp(8)))

        val logHeader = TextView(context).apply {
            text = context.getString(R.string.overlay_log_header)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setTextColor(textSecondaryColor)
            typeface = Typeface.create(pixelTypeface, Typeface.BOLD)
            visibility = View.GONE
        }
        logHeaderView = logHeader
        card.addView(logHeader, matchWrap(top = dp(12)))

        val logBox = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setTextColor(textPrimaryColor)
            typeface = Typeface.MONOSPACE
            setLineSpacing(0f, 1.2f)
            visibility = View.GONE
            maxLines = 6
            ellipsize = TextUtils.TruncateAt.END
            setPadding(dp(12), dp(9), dp(12), dp(9))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(14).toFloat()
                setColor(pillBgColor)
            }
        }
        logContainerView = logBox
        card.addView(logBox, matchWrap(top = dp(5)))

        val actionBtn = TextView(context).apply {
            text = context.getString(R.string.overlay_cancel_btn)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            setTextColor(accentColor)
            typeface = Typeface.create(pixelTypeface, Typeface.BOLD)
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = false
            setPadding(dp(26), dp(10), dp(26), dp(10))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(20).toFloat()
                setColor(ColorUtils.setAlphaComponent(accentColor, if (isDarkMode) 38 else 26))
            }
            setOnClickListener { onCancel() }
        }
        actionButtonView = actionBtn
        card.addView(
            actionBtn,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(16)
            }
        )

        val maxCardWidth = dp(384)
        val screenWidth = context.resources.displayMetrics.widthPixels
        val cardWidth = (screenWidth - dp(24)).coerceAtMost(maxCardWidth)

        backdrop.addView(
            card,
            FrameLayout.LayoutParams(
                cardWidth,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        )
        return backdrop
    }

    /**
     * Lightweight M3 Expressive wavy linear progress bar supporting forward wave motion
     * during writes and REVERSE wavy flow + drain countdown during verification/closing.
     */
    private class WavyLinearProgressView(context: Context) : View(context) {
        private val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        private val wavePath = Path()

        private var progressFraction = 0.08f
        private var phaseRad = 0f
        private var reverseWave = false
        private val wavelengthPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 22f, resources.displayMetrics)
        private val amplitudePx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3.2f, resources.displayMetrics)
        private val strokePx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 4.6f, resources.displayMetrics)

        private var phaseAnimator: ValueAnimator? = null
        private var progressAnimator: ValueAnimator? = null

        init {
            activePaint.strokeWidth = strokePx
            trackPaint.strokeWidth = strokePx
            startPhaseAnimator()
        }

        private fun startPhaseAnimator() {
            phaseAnimator?.cancel()
            phaseAnimator = ValueAnimator.ofFloat(0f, (2f * PI).toFloat()).apply {
                duration = 900L
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener { anim ->
                    val raw = anim.animatedValue as Float
                    phaseRad = if (reverseWave) raw else -raw
                    invalidate()
                }
                start()
            }
        }

        fun setColors(active: Int, track: Int) {
            activePaint.color = active
            trackPaint.color = track
            invalidate()
        }

        fun setReverseWave(reverse: Boolean) {
            reverseWave = reverse
            invalidate()
        }

        fun setProgress(fraction: Float, animated: Boolean = true) {
            val target = fraction.coerceIn(0f, 1f)
            progressAnimator?.cancel()
            if (!animated) {
                progressFraction = target
                invalidate()
                return
            }
            progressAnimator = ValueAnimator.ofFloat(progressFraction, target).apply {
                duration = 260L
                interpolator = DecelerateInterpolator()
                addUpdateListener {
                    progressFraction = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        }

        fun startReverseDrainCountdown(durationMs: Long, onFinished: () -> Unit) {
            reverseWave = true
            progressAnimator?.cancel()
            progressFraction = 1f
            progressAnimator = ValueAnimator.ofFloat(1f, 0f).apply {
                duration = durationMs
                interpolator = LinearInterpolator()
                addUpdateListener {
                    progressFraction = it.animatedValue as Float
                    invalidate()
                }
                addListener(object : AnimatorListenerAdapter() {
                    private var cancelled = false
                    override fun onAnimationCancel(animation: Animator) {
                        cancelled = true
                    }
                    override fun onAnimationEnd(animation: Animator) {
                        if (!cancelled) onFinished()
                    }
                })
                start()
            }
        }

        fun cancelAnimations() {
            phaseAnimator?.cancel()
            progressAnimator?.cancel()
        }

        override fun onDetachedFromWindow() {
            cancelAnimations()
            super.onDetachedFromWindow()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val pad = strokePx
            val startX = pad
            val endX = (width - pad).coerceAtLeast(startX + 1f)
            val cy = height / 2f
            val activeEnd = startX + (endX - startX) * progressFraction

            // Draw remaining straight track
            val trackStart = (activeEnd + strokePx * 1.4f).coerceAtMost(endX)
            if (progressFraction < 0.99f && trackStart < endX) {
                canvas.drawLine(trackStart, cy, endX, cy, trackPaint)
            }

            // Draw M3 Expressive sinusoidal wavy active segment
            if (activeEnd > startX + 2f) {
                wavePath.reset()
                val step = 3f
                var x = startX
                val k = (2f * PI / wavelengthPx).toFloat()
                while (x <= activeEnd) {
                    val y = cy + sin(x * k + phaseRad) * amplitudePx
                    if (x == startX) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                    x += step
                }
                val endY = cy + sin(activeEnd * k + phaseRad) * amplitudePx
                wavePath.lineTo(activeEnd, endY)
                canvas.drawPath(wavePath, activePaint)
            }
        }
    }

    private fun sysColor(resId: Int, fallback: Int): Int =
        runCatching { ContextCompat.getColor(context, resId) }.getOrDefault(fallback)

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), context.resources.displayMetrics).toInt()

    private fun dpF(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.resources.displayMetrics)

    private fun matchWrap(top: Int = 0): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = top
        }
}
