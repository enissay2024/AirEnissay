package com.airenissay.gesture.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.airenissay.gesture.AirEnissayApp
import com.airenissay.gesture.MainActivity
import com.airenissay.gesture.R
import com.airenissay.gesture.accessibility.AirEnissayAccessibilityService
import com.airenissay.gesture.camera.CameraHandTracker
import com.airenissay.gesture.camera.HandLandmarkerHelper
import com.airenissay.gesture.core.PermissionHelper
import com.airenissay.gesture.domain.gesture.GestureEvent
import com.airenissay.gesture.domain.gesture.GestureRecognitionEngine
import com.airenissay.gesture.domain.model.AndroidAction
import com.airenissay.gesture.domain.model.CalibrationSettings
import com.airenissay.gesture.domain.model.CameraSettings
import com.airenissay.gesture.domain.model.ControlStatus
import com.airenissay.gesture.domain.model.CursorSettings
import com.airenissay.gesture.domain.model.GestureRule
import com.airenissay.gesture.domain.model.TrackedHand
import com.airenissay.gesture.overlay.VirtualCursorOverlay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AirEnissayForegroundService : LifecycleService() {

    private lateinit var cursorOverlay: VirtualCursorOverlay
    private lateinit var handLandmarkerHelper: HandLandmarkerHelper
    private lateinit var cameraTracker: CameraHandTracker
    private val gestureEngine = GestureRecognitionEngine()

    @Volatile
    private var currentRules: List<GestureRule> = emptyList()

    @Volatile
    private var currentCursorSettings = CursorSettings()

    @Volatile
    private var currentCalibration = CalibrationSettings()

    @Volatile
    private var currentCameraSettings = CameraSettings()

    @Volatile
    private var isPausedByGesture = false

    private var frameCounter = 0
    private var fpsWindowStartMs = 0L

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        cursorOverlay = VirtualCursorOverlay(this)

        handLandmarkerHelper = HandLandmarkerHelper(
            context = this,
            onResult = ::handleHandResult,
            onError = { err ->
                repository().updateRuntimeState {
                    it.copy(controlStatus = ControlStatus.ERROR, errorMessageKey = err)
                }
            }
        )

        cameraTracker = CameraHandTracker(
            context = this,
            handLandmarkerHelper = handLandmarkerHelper,
            onCameraReady = {
                repository().updateRuntimeState {
                    it.copy(controlStatus = ControlStatus.WAITING_FOR_HAND, errorMessageKey = null)
                }
            },
            onCameraError = { err ->
                repository().updateRuntimeState {
                    it.copy(controlStatus = ControlStatus.ERROR, errorMessageKey = err)
                }
            }
        )

        observeSettings()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        if (intent?.action == ACTION_STOP) {
            stopTrackingAndSelf()
            return START_NOT_STICKY
        }

        val perms = PermissionHelper.getPermissionStatus(this)
        if (!perms.cameraGranted || !perms.overlayGranted) {
            repository().updateRuntimeState {
                it.copy(
                    controlStatus = ControlStatus.PERMISSION_REQUIRED,
                    isServiceRunning = false,
                    isCursorVisible = false
                )
            }
            stopSelf()
            return START_NOT_STICKY
        }

        startForegroundWithType()
        repository().updateRuntimeState {
            it.copy(
                controlStatus = ControlStatus.STARTING,
                isServiceRunning = true,
                isPausedByGesture = false,
                errorMessageKey = null
            )
        }

        val initialized = handLandmarkerHelper.initialize(
            confidence = currentCameraSettings.detectionConfidence,
            handSide = currentCameraSettings.selectedHand
        )
        if (!initialized) {
            stopTrackingAndSelf()
            return START_NOT_STICKY
        }

        cameraTracker.start(this, currentCameraSettings)
        return START_STICKY
    }

    private fun observeSettings() {
        val repo = repository()
        lifecycleScope.launch(Dispatchers.Default) {
            repo.activeProfileRules.collectLatest { rules ->
                currentRules = rules
            }
        }
        lifecycleScope.launch(Dispatchers.Default) {
            repo.cursorSettings.collectLatest { settings ->
                currentCursorSettings = settings
                cursorOverlay.updateSettings(settings)
            }
        }
        lifecycleScope.launch(Dispatchers.Default) {
            repo.calibrationSettings.collectLatest { cal ->
                currentCalibration = cal
            }
        }
        lifecycleScope.launch(Dispatchers.Default) {
            repo.cameraSettings.collectLatest { cam ->
                currentCameraSettings = cam
                cameraTracker.updateSettings(cam)
            }
        }
    }

    private fun handleHandResult(hand: TrackedHand?) {
        if (hand == null || !hand.isValid) {
            cursorOverlay.hide()
            if (currentCameraSettings.autoPauseOnHandLost) {
                gestureEngine.reset()
            }
            repository().updateRuntimeState {
                it.copy(
                    isHandDetected = false,
                    isCursorVisible = false,
                    controlStatus = if (it.isServiceRunning) ControlStatus.WAITING_FOR_HAND else ControlStatus.STOPPED
                )
            }
            return
        }

        val now = android.os.SystemClock.uptimeMillis()
        if (fpsWindowStartMs == 0L) fpsWindowStartMs = now
        frameCounter++
        var computedFps = repository().runtimeState.value.activeFps
        if (now - fpsWindowStartMs >= 1000L) {
            computedFps = frameCounter
            frameCounter = 0
            fpsWindowStartMs = now
        }

        val output = gestureEngine.processHand(
            hand = hand,
            rules = currentRules,
            cursorSettings = currentCursorSettings,
            calibration = currentCalibration
        )

        if (!isPausedByGesture) {
            cursorOverlay.showAtNormalized(output.cursorX, output.cursorY)
        } else {
            cursorOverlay.hide()
        }

        val accessibility = AirEnissayAccessibilityService.getInstance()
        var lastAction = repository().runtimeState.value.lastExecutedAction

        for (event in output.events) {
            when (event) {
                is GestureEvent.ActionTriggered -> {
                    if (event.action == AndroidAction.PAUSE_CONTROL) {
                        isPausedByGesture = !isPausedByGesture
                        lastAction = AndroidAction.PAUSE_CONTROL
                    } else if (!isPausedByGesture) {
                        lastAction = event.action
                        cursorOverlay.triggerClickAnimation()
                        accessibility?.executeAction(
                            action = event.action,
                            normX = event.cursorX,
                            normY = event.cursorY,
                            targetPackageName = event.rule.targetPackageName
                        )
                    }
                }
                is GestureEvent.DragStarted -> {
                    if (!isPausedByGesture) {
                        cursorOverlay.triggerClickAnimation()
                        accessibility?.startDrag(event.x, event.y)
                    }
                }
                is GestureEvent.DragMoved -> {
                    if (!isPausedByGesture) {
                        accessibility?.continueDrag(event.x, event.y)
                    }
                }
                is GestureEvent.DragEnded -> {
                    if (!isPausedByGesture) {
                        accessibility?.endDrag(event.x, event.y)
                    }
                }
            }
        }

        repository().updateRuntimeState {
            it.copy(
                isHandDetected = true,
                isCursorVisible = !isPausedByGesture,
                isPausedByGesture = isPausedByGesture,
                controlStatus = if (isPausedByGesture) ControlStatus.PAUSED else ControlStatus.ACTIVE,
                cursorXNormalized = output.cursorX,
                cursorYNormalized = output.cursorY,
                lastDetectedGesture = output.detectedTrigger ?: it.lastDetectedGesture,
                lastExecutedAction = lastAction,
                activeFps = computedFps
            )
        }
    }

    private fun stopTrackingAndSelf() {
        cameraTracker.stop()
        handLandmarkerHelper.clear()
        cursorOverlay.destroy()
        gestureEngine.reset()
        repository().updateRuntimeState {
            it.copy(
                controlStatus = ControlStatus.STOPPED,
                isServiceRunning = false,
                isHandDetected = false,
                isCursorVisible = false,
                isPausedByGesture = false,
                activeFps = 0
            )
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        cameraTracker.stop()
        handLandmarkerHelper.clear()
        cursorOverlay.destroy()
        repository().updateRuntimeState {
            it.copy(
                controlStatus = ControlStatus.STOPPED,
                isServiceRunning = false,
                isHandDetected = false,
                isCursorVisible = false
            )
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent): IBinder? {
        return super.onBind(intent)
    }

    private fun startForegroundWithType() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, AirEnissayForegroundService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.notification_running))
            .setSmallIcon(R.drawable.ic_air_enissay_logo)
            .setOngoing(true)
            .setContentIntent(openAppIntent)
            .addAction(0, getString(R.string.action_stop), stopIntent)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun repository() = (application as AirEnissayApp).container.repository

    companion object {
        const val CHANNEL_ID = "air_enissay_tracking_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "com.airenissay.gesture.ACTION_START"
        const val ACTION_STOP = "com.airenissay.gesture.ACTION_STOP"

        fun start(context: Context) {
            val intent = Intent(context, AirEnissayForegroundService::class.java).setAction(ACTION_START)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, AirEnissayForegroundService::class.java).setAction(ACTION_STOP)
            context.startService(intent)
        }
    }
}
