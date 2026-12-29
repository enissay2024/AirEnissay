package com.airenissay.gesture.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.graphics.Path
import android.media.AudioManager
import android.os.Build
import android.view.KeyEvent
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import com.airenissay.gesture.domain.model.AndroidAction
import java.lang.ref.WeakReference

class AirEnissayAccessibilityService : AccessibilityService() {

    private var activeDragStroke: GestureDescription.StrokeDescription? = null
    private var lastDragX = 0f
    private var lastDragY = 0f

    override fun onServiceConnected() {
        super.onServiceConnected()
        instanceRef = WeakReference(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // No UI inspection needed; actions are dispatched on demand.
    }

    override fun onInterrupt() {
        activeDragStroke = null
    }

    override fun onDestroy() {
        activeDragStroke = null
        if (instanceRef?.get() === this) {
            instanceRef = null
        }
        super.onDestroy()
    }

    fun executeAction(
        action: AndroidAction,
        normX: Float,
        normY: Float,
        targetPackageName: String? = null
    ): Boolean {
        val (px, py) = normalizedToScreenPx(normX, normY)
        return when (action) {
            AndroidAction.LEFT_CLICK -> dispatchTap(px, py, 60L)
            AndroidAction.RIGHT_CLICK -> dispatchRightClickFallback(px, py)
            AndroidAction.DOUBLE_CLICK -> dispatchDoubleTap(px, py)
            AndroidAction.LONG_PRESS -> dispatchTap(px, py, 650L)
            AndroidAction.DRAG_AND_DROP -> dispatchTap(px, py, 650L)
            AndroidAction.SCROLL_UP -> dispatchSwipe(direction = ScrollDir.UP)
            AndroidAction.SCROLL_DOWN -> dispatchSwipe(direction = ScrollDir.DOWN)
            AndroidAction.SCROLL_LEFT -> dispatchSwipe(direction = ScrollDir.LEFT)
            AndroidAction.SCROLL_RIGHT -> dispatchSwipe(direction = ScrollDir.RIGHT)
            AndroidAction.BACK -> performGlobalAction(GLOBAL_ACTION_BACK)
            AndroidAction.HOME -> performGlobalAction(GLOBAL_ACTION_HOME)
            AndroidAction.RECENTS -> performGlobalAction(GLOBAL_ACTION_RECENTS)
            AndroidAction.VOLUME_UP -> adjustVolume(AudioManager.ADJUST_RAISE)
            AndroidAction.VOLUME_DOWN -> adjustVolume(AudioManager.ADJUST_LOWER)
            AndroidAction.MEDIA_PLAY_PAUSE -> sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            AndroidAction.MEDIA_NEXT -> sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
            AndroidAction.MEDIA_PREVIOUS -> sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            AndroidAction.LAUNCH_APP -> launchInstalledApp(targetPackageName)
            AndroidAction.PAUSE_CONTROL, AndroidAction.NONE -> true
        }
    }

    fun startDrag(normX: Float, normY: Float) {
        val (px, py) = normalizedToScreenPx(normX, normY)
        lastDragX = px
        lastDragY = py
        val path = Path().apply { moveTo(px, py) }
        val stroke = GestureDescription.StrokeDescription(path, 0L, 100L, true)
        activeDragStroke = stroke
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, null, null)
    }

    fun continueDrag(normX: Float, normY: Float) {
        val prev = activeDragStroke ?: return
        val (px, py) = normalizedToScreenPx(normX, normY)
        val path = Path().apply {
            moveTo(lastDragX, lastDragY)
            lineTo(px, py)
        }
        lastDragX = px
        lastDragY = py
        val next = prev.continueStroke(path, 0L, 60L, true)
        activeDragStroke = next
        val gesture = GestureDescription.Builder().addStroke(next).build()
        dispatchGesture(gesture, null, null)
    }

    fun endDrag(normX: Float, normY: Float) {
        val prev = activeDragStroke ?: return
        val (px, py) = normalizedToScreenPx(normX, normY)
        val path = Path().apply {
            moveTo(lastDragX, lastDragY)
            lineTo(px, py)
        }
        activeDragStroke = null
        val endStroke = prev.continueStroke(path, 0L, 50L, false)
        val gesture = GestureDescription.Builder().addStroke(endStroke).build()
        dispatchGesture(gesture, null, null)
    }

    private fun dispatchTap(x: Float, y: Float, durationMs: Long): Boolean {
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0L, durationMs)
        return dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }

    private fun dispatchRightClickFallback(x: Float, y: Float): Boolean {
        // Android AccessibilityService dispatches touch gestures; context-click maps to long press on touch UIs.
        return dispatchTap(x, y, 600L)
    }

    private fun dispatchDoubleTap(x: Float, y: Float): Boolean {
        val path1 = Path().apply { moveTo(x, y) }
        val path2 = Path().apply { moveTo(x, y) }
        val s1 = GestureDescription.StrokeDescription(path1, 0L, 50L)
        val s2 = GestureDescription.StrokeDescription(path2, 110L, 50L)
        return dispatchGesture(
            GestureDescription.Builder().addStroke(s1).addStroke(s2).build(),
            null,
            null
        )
    }

    private enum class ScrollDir { UP, DOWN, LEFT, RIGHT }

    private fun dispatchSwipe(direction: ScrollDir): Boolean {
        val (w, h) = screenDimensions()
        val cx = w / 2f
        val cy = h / 2f
        val path = Path().apply {
            when (direction) {
                ScrollDir.UP -> {
                    moveTo(cx, h * 0.65f)
                    lineTo(cx, h * 0.30f)
                }
                ScrollDir.DOWN -> {
                    moveTo(cx, h * 0.35f)
                    lineTo(cx, h * 0.70f)
                }
                ScrollDir.LEFT -> {
                    moveTo(w * 0.75f, cy)
                    lineTo(w * 0.25f, cy)
                }
                ScrollDir.RIGHT -> {
                    moveTo(w * 0.25f, cy)
                    lineTo(w * 0.75f, cy)
                }
            }
        }
        val stroke = GestureDescription.StrokeDescription(path, 0L, 260L)
        return dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }

    private fun adjustVolume(direction: Int): Boolean {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            direction,
            AudioManager.FLAG_SHOW_UI
        )
        return true
    }

    private fun sendMediaKey(keyCode: Int): Boolean {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        return true
    }

    private fun launchInstalledApp(packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return false
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName) ?: return false
        launchIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(launchIntent)
        return true
    }

    private fun normalizedToScreenPx(normX: Float, normY: Float): Pair<Float, Float> {
        val (w, h) = screenDimensions()
        val px = (normX.coerceIn(0.01f, 0.99f) * w)
        val py = (normY.coerceIn(0.01f, 0.99f) * h)
        return px to py
    }

    private fun screenDimensions(): Pair<Float, Float> {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val b = wm.currentWindowMetrics.bounds
            b.width().toFloat() to b.height().toFloat()
        } else {
            val m = android.util.DisplayMetrics()
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(m)
            m.widthPixels.toFloat() to m.heightPixels.toFloat()
        }
    }

    companion object {
        @Volatile
        private var instanceRef: WeakReference<AirEnissayAccessibilityService>? = null

        fun getInstance(): AirEnissayAccessibilityService? = instanceRef?.get()
    }
}
