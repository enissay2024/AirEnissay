package com.airenissay.gesture.overlay

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.airenissay.gesture.domain.model.CursorSettings
import com.airenissay.gesture.domain.model.CursorShape

class VirtualCursorOverlay(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private var cursorView: CursorCanvasView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var isAdded = false
    private var currentSettings = CursorSettings()

    private var screenWidth = 1080
    private var screenHeight = 2400

    init {
        refreshScreenBounds()
    }

    fun refreshScreenBounds() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.currentWindowMetrics.bounds
            screenWidth = bounds.width().coerceAtLeast(1)
            screenHeight = bounds.height().coerceAtLeast(1)
        } else {
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getRealMetrics(metrics)
            screenWidth = metrics.widthPixels.coerceAtLeast(1)
            screenHeight = metrics.heightPixels.coerceAtLeast(1)
        }
    }

    fun getScreenWidth(): Int = screenWidth
    fun getScreenHeight(): Int = screenHeight

    fun updateSettings(settings: CursorSettings) {
        currentSettings = settings
        mainHandler.post {
            val view = cursorView ?: return@post
            val lp = layoutParams ?: return@post
            val sizePx = dpToPx(settings.sizeDp * 2.2f)
            lp.width = sizePx
            lp.height = sizePx
            view.updateSettings(settings)
            if (isAdded) {
                runCatching { windowManager.updateViewLayout(view, lp) }
            }
        }
    }

    fun showAtNormalized(normX: Float, normY: Float) {
        if (!Settings.canDrawOverlays(context)) return
        mainHandler.post {
            ensureAttached()
            val view = cursorView ?: return@post
            val lp = layoutParams ?: return@post
            val pxX = (normX.coerceIn(0f, 1f) * screenWidth).toInt()
            val pxY = (normY.coerceIn(0f, 1f) * screenHeight).toInt()
            lp.x = pxX - lp.width / 2
            lp.y = pxY - lp.height / 2
            view.visibility = View.VISIBLE
            if (isAdded) {
                runCatching { windowManager.updateViewLayout(view, lp) }
            }
        }
    }

    fun hide() {
        mainHandler.post {
            cursorView?.visibility = View.GONE
        }
    }

    fun triggerClickAnimation() {
        if (!currentSettings.clickAnimationEnabled) return
        mainHandler.post {
            cursorView?.playClickRipple()
        }
    }

    fun destroy() {
        mainHandler.post {
            val view = cursorView
            if (isAdded && view != null) {
                runCatching { windowManager.removeViewImmediate(view) }
            }
            isAdded = false
            cursorView = null
            layoutParams = null
        }
    }

    private fun ensureAttached() {
        if (isAdded || !Settings.canDrawOverlays(context)) return
        refreshScreenBounds()
        val sizePx = dpToPx(currentSettings.sizeDp * 2.2f)
        val lp = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = screenWidth / 2 - sizePx / 2
            y = screenHeight / 2 - sizePx / 2
        }

        val view = CursorCanvasView(context).apply {
            updateSettings(currentSettings)
            visibility = View.GONE
        }
        runCatching {
            windowManager.addView(view, lp)
            cursorView = view
            layoutParams = lp
            isAdded = true
        }
    }

    private fun dpToPx(dp: Float): Int =
        (dp * context.resources.displayMetrics.density).toInt().coerceAtLeast(32)

    private class CursorCanvasView(context: Context) : View(context) {
        private var settings = CursorSettings()
        private var rippleProgress = 0f
        private var rippleAnimator: ValueAnimator? = null

        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }
        private val ripplePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        private val path = Path()

        fun updateSettings(newSettings: CursorSettings) {
            settings = newSettings
            invalidate()
        }

        fun playClickRipple() {
            rippleAnimator?.cancel()
            rippleAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 280L
                addUpdateListener { anim ->
                    rippleProgress = anim.animatedValue as Float
                    invalidate()
                }
                start()
            }
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val baseRadius = (settings.sizeDp * resources.displayMetrics.density) / 2f
            val baseColor = settings.colorHex.toInt()
            val alphaInt = (settings.opacity.coerceIn(0.15f, 1f) * 255).toInt()

            fillPaint.color = baseColor
            fillPaint.alpha = alphaInt
            strokePaint.color = Color.WHITE
            strokePaint.alpha = alphaInt

            when (settings.shape) {
                CursorShape.CIRCLE -> {
                    canvas.drawCircle(cx, cy, baseRadius * 0.7f, fillPaint)
                    canvas.drawCircle(cx, cy, baseRadius * 0.7f, strokePaint)
                }
                CursorShape.RING -> {
                    strokePaint.color = baseColor
                    strokePaint.strokeWidth = 6f
                    strokePaint.alpha = alphaInt
                    canvas.drawCircle(cx, cy, baseRadius * 0.75f, strokePaint)
                    fillPaint.alpha = (alphaInt * 0.45f).toInt()
                    canvas.drawCircle(cx, cy, baseRadius * 0.3f, fillPaint)
                }
                CursorShape.POINTER -> {
                    path.reset()
                    path.moveTo(cx - baseRadius * 0.35f, cy - baseRadius * 0.55f)
                    path.lineTo(cx + baseRadius * 0.55f, cy + baseRadius * 0.1f)
                    path.lineTo(cx + baseRadius * 0.05f, cy + baseRadius * 0.15f)
                    path.lineTo(cx - baseRadius * 0.15f, cy + baseRadius * 0.65f)
                    path.close()
                    canvas.drawPath(path, fillPaint)
                    strokePaint.strokeWidth = 3.5f
                    canvas.drawPath(path, strokePaint)
                }
                CursorShape.CROSSHAIR -> {
                    strokePaint.color = baseColor
                    strokePaint.strokeWidth = 5f
                    val arm = baseRadius * 0.85f
                    canvas.drawLine(cx - arm, cy, cx + arm, cy, strokePaint)
                    canvas.drawLine(cx, cy - arm, cx, cy + arm, strokePaint)
                    canvas.drawCircle(cx, cy, baseRadius * 0.25f, fillPaint)
                }
                CursorShape.DIAMOND -> {
                    path.reset()
                    val r = baseRadius * 0.78f
                    path.moveTo(cx, cy - r)
                    path.lineTo(cx + r, cy)
                    path.lineTo(cx, cy + r)
                    path.lineTo(cx - r, cy)
                    path.close()
                    canvas.drawPath(path, fillPaint)
                    strokePaint.strokeWidth = 4f
                    canvas.drawPath(path, strokePaint)
                }
            }

            if (rippleProgress > 0f && rippleProgress < 1f) {
                ripplePaint.color = baseColor
                ripplePaint.alpha = ((1f - rippleProgress) * 220).toInt()
                val rippleR = baseRadius * (0.7f + rippleProgress * 0.9f)
                canvas.drawCircle(cx, cy, rippleR, ripplePaint)
            }
        }
    }
}
