package com.airenissay.gesture.domain.model

enum class CursorShape {
    CIRCLE,
    RING,
    POINTER,
    CROSSHAIR,
    DIAMOND
}

data class CursorSettings(
    val sizeDp: Float = 28f,
    val colorHex: Long = 0xFFC77DFF,
    val shape: CursorShape = CursorShape.RING,
    val opacity: Float = 0.9f,
    val sensitivity: Float = 1.4f,
    val speed: Float = 1.2f,
    val smoothing: Float = 0.65f,
    val clickAnimationEnabled: Boolean = true
)

data class CalibrationSettings(
    val minX: Float = 0.15f,
    val maxX: Float = 0.85f,
    val minY: Float = 0.15f,
    val maxY: Float = 0.85f,
    val mirrorHorizontal: Boolean = true,
    val deadZone: Float = 0.008f
)

enum class ResolutionPreset(val width: Int, val height: Int) {
    LOW(320, 240),
    BALANCED(640, 480),
    HIGH(1280, 720)
}

data class CameraSettings(
    val selectedHand: HandSide = HandSide.RIGHT,
    val targetFps: Int = 24,
    val resolutionPreset: ResolutionPreset = ResolutionPreset.BALANCED,
    val autoPauseOnHandLost: Boolean = true,
    val detectionConfidence: Float = 0.6f
)

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    ARABIC("ar")
}

enum class ControlStatus {
    STOPPED,
    STARTING,
    CAMERA_READY,
    WAITING_FOR_HAND,
    HAND_DETECTED,
    ACTIVE,
    PAUSED,
    PERMISSION_REQUIRED,
    ERROR
}

data class TrackingRuntimeState(
    val controlStatus: ControlStatus = ControlStatus.STOPPED,
    val isServiceRunning: Boolean = false,
    val isHandDetected: Boolean = false,
    val isCursorVisible: Boolean = false,
    val isPausedByGesture: Boolean = false,
    val isDragging: Boolean = false,
    val cursorXNormalized: Float = 0.5f,
    val cursorYNormalized: Float = 0.5f,
    val lastDetectedGesture: GestureTriggerType? = null,
    val lastExecutedAction: AndroidAction? = null,
    val errorMessageKey: String? = null,
    val activeFps: Int = 0
)

data class AppShortcut(
    val id: String,
    val label: String,
    val packageName: String,
    val appName: String
)

data class PermissionStatusState(
    val cameraGranted: Boolean = false,
    val overlayGranted: Boolean = false,
    val accessibilityEnabled: Boolean = false,
    val notificationsGranted: Boolean = true
) {
    val allRequiredGranted: Boolean
        get() = cameraGranted && overlayGranted && accessibilityEnabled
}
