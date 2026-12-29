package com.airenissay.gesture.domain.model

enum class HandSide {
    RIGHT,
    LEFT
}

data class HandLandmarkPoint(
    val x: Float,
    val y: Float,
    val z: Float = 0f
)

data class TrackedHand(
    val landmarks: List<HandLandmarkPoint>,
    val handSide: HandSide,
    val confidence: Float,
    val timestampMs: Long
) {
    val isValid: Boolean get() = landmarks.size == 21
}

enum class FingerType {
    THUMB,
    INDEX,
    MIDDLE,
    RING,
    PINKY
}

enum class MovementDirection {
    NONE,
    UP,
    DOWN,
    LEFT,
    RIGHT
}

enum class GestureTriggerType {
    PINCH_THUMB_INDEX,
    PINCH_THUMB_MIDDLE,
    PINCH_THUMB_RING,
    PINCH_THUMB_PINKY,
    DOUBLE_PINCH,
    PINCH_AND_HOLD,
    OPEN_PALM,
    CLOSED_FIST,
    THUMB_UP,
    PEACE_SIGN,
    POINTING,
    SWIPE_UP,
    SWIPE_DOWN,
    SWIPE_LEFT,
    SWIPE_RIGHT,
    CUSTOM_COMBINATION,
    SEQUENCE
}
