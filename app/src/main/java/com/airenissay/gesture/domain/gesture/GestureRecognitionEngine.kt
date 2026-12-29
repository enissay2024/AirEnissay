package com.airenissay.gesture.domain.gesture

import com.airenissay.gesture.domain.model.AndroidAction
import com.airenissay.gesture.domain.model.CalibrationSettings
import com.airenissay.gesture.domain.model.CursorSettings
import com.airenissay.gesture.domain.model.FingerType
import com.airenissay.gesture.domain.model.GestureRule
import com.airenissay.gesture.domain.model.GestureTriggerType
import com.airenissay.gesture.domain.model.HandLandmarkPoint
import com.airenissay.gesture.domain.model.MovementDirection
import com.airenissay.gesture.domain.model.TrackedHand
import kotlin.math.abs
import kotlin.math.hypot

sealed interface GestureEvent {
    data class ActionTriggered(
        val rule: GestureRule,
        val action: AndroidAction,
        val cursorX: Float,
        val cursorY: Float
    ) : GestureEvent

    data class DragStarted(val x: Float, val y: Float) : GestureEvent
    data class DragMoved(val x: Float, val y: Float) : GestureEvent
    data class DragEnded(val x: Float, val y: Float) : GestureEvent
}

data class EngineFrameOutput(
    val cursorX: Float,
    val cursorY: Float,
    val extendedFingers: Set<FingerType>,
    val detectedTrigger: GestureTriggerType?,
    val events: List<GestureEvent>
)

class GestureRecognitionEngine {

    private var smoothedX = 0.5f
    private var smoothedY = 0.5f
    private var hasCursorInitialized = false

    private var wasIndexPinching = false
    private var indexPinchStartMs = 0L
    private var lastIndexPinchReleaseMs = 0L
    private var pendingSinglePinchReleaseMs = 0L
    private var isDraggingActive = false
    private var pinchHoldFired = false

    private var activePosture: GestureTriggerType? = null
    private var postureStartMs = 0L
    private val lastRuleTriggerMs = mutableMapOf<String, Long>()

    private data class PositionSample(val x: Float, val y: Float, val timestampMs: Long)
    private val positionHistory = ArrayDeque<PositionSample>()

    private data class TriggerHistoryItem(val trigger: GestureTriggerType, val timestampMs: Long)
    private val triggerHistory = ArrayDeque<TriggerHistoryItem>()

    fun reset() {
        hasCursorInitialized = false
        wasIndexPinching = false
        indexPinchStartMs = 0L
        lastIndexPinchReleaseMs = 0L
        pendingSinglePinchReleaseMs = 0L
        isDraggingActive = false
        pinchHoldFired = false
        activePosture = null
        postureStartMs = 0L
        positionHistory.clear()
        triggerHistory.clear()
    }

    fun processHand(
        hand: TrackedHand,
        rules: List<GestureRule>,
        cursorSettings: CursorSettings,
        calibration: CalibrationSettings
    ): EngineFrameOutput {
        if (!hand.isValid) {
            return EngineFrameOutput(smoothedX, smoothedY, emptySet(), null, emptyList())
        }

        val now = hand.timestampMs
        val landmarks = hand.landmarks
        val events = mutableListOf<GestureEvent>()

        // Use middle MCP (9) for stable cursor tracking unaffected by index-thumb pinch
        val anchor = landmarks[9]
        val (mappedX, mappedY) = mapToScreenNormalized(
            rawX = anchor.x,
            rawY = anchor.y,
            cursorSettings = cursorSettings,
            calibration = calibration
        )

        if (!hasCursorInitialized) {
            smoothedX = mappedX
            smoothedY = mappedY
            hasCursorInitialized = true
        } else {
            val dx = mappedX - smoothedX
            val dy = mappedY - smoothedY
            if (hypot(dx.toDouble(), dy.toDouble()) > calibration.deadZone) {
                val alpha = (1f - cursorSettings.smoothing).coerceIn(0.08f, 0.95f)
                smoothedX = (smoothedX + alpha * dx).coerceIn(0f, 1f)
                smoothedY = (smoothedY + alpha * dy).coerceIn(0f, 1f)
            }
        }

        val palmScale = distance(landmarks[0], landmarks[9]).coerceAtLeast(0.04f)
        val thumbTip = landmarks[4]
        val indexTip = landmarks[8]
        val middleTip = landmarks[12]
        val ringTip = landmarks[16]
        val pinkyTip = landmarks[20]

        val extendedFingers = detectExtendedFingers(landmarks, palmScale)
        val isClosedFist = extendedFingers.isEmpty()

        val enabledRules = rules.filter { it.isEnabled }
        val indexPinchDist = distance(thumbTip, indexTip) / palmScale
        val middlePinchDist = distance(thumbTip, middleTip) / palmScale
        val ringPinchDist = distance(thumbTip, ringTip) / palmScale
        val pinkyPinchDist = distance(thumbTip, pinkyTip) / palmScale

        val pinchThreshold = 0.38f
        val isIndexPinching = !isClosedFist && indexPinchDist < pinchThreshold
        val isMiddlePinching = !isClosedFist && middlePinchDist < pinchThreshold && !isIndexPinching
        val isRingPinching = !isClosedFist && ringPinchDist < pinchThreshold && !isIndexPinching
        val isPinkyPinching = !isClosedFist && pinkyPinchDist < pinchThreshold && !isIndexPinching

        val movementDirection = detectMovementDirection(anchor.x, anchor.y, now, calibration.mirrorHorizontal)

        var detectedTrigger: GestureTriggerType? = null

        // 1. Handle Thumb + Index Pinch, Double Pinch, Pinch & Hold, Drag
        val doublePinchRule = enabledRules.firstOrNull { it.triggerType == GestureTriggerType.DOUBLE_PINCH }
        val pinchHoldRule = enabledRules.firstOrNull { it.triggerType == GestureTriggerType.PINCH_AND_HOLD }
        val singlePinchRule = enabledRules.firstOrNull { it.triggerType == GestureTriggerType.PINCH_THUMB_INDEX }

        if (isIndexPinching) {
            detectedTrigger = GestureTriggerType.PINCH_THUMB_INDEX
            if (!wasIndexPinching) {
                indexPinchStartMs = now
                pinchHoldFired = false
                if (pendingSinglePinchReleaseMs > 0L && (now - pendingSinglePinchReleaseMs) <= 420L) {
                    // Second pinch started quickly -> double pinch!
                    pendingSinglePinchReleaseMs = 0L
                    if (doublePinchRule != null && canFire(doublePinchRule, now)) {
                        events += fireRule(doublePinchRule, now)
                        recordTrigger(GestureTriggerType.DOUBLE_PINCH, now, enabledRules, events)
                    }
                    pinchHoldFired = true // prevent single/hold from also firing
                }
            } else {
                val heldMs = now - indexPinchStartMs
                val holdThreshold = pinchHoldRule?.activationDurationMs ?: 420L
                if (!pinchHoldFired && heldMs >= holdThreshold) {
                    pinchHoldFired = true
                    if (pinchHoldRule != null && canFire(pinchHoldRule, now)) {
                        if (pinchHoldRule.action == AndroidAction.DRAG_AND_DROP) {
                            isDraggingActive = true
                            events += GestureEvent.DragStarted(smoothedX, smoothedY)
                        } else {
                            events += fireRule(pinchHoldRule, now)
                        }
                        detectedTrigger = GestureTriggerType.PINCH_AND_HOLD
                        recordTrigger(GestureTriggerType.PINCH_AND_HOLD, now, enabledRules, events)
                    }
                } else if (isDraggingActive) {
                    events += GestureEvent.DragMoved(smoothedX, smoothedY)
                    detectedTrigger = GestureTriggerType.PINCH_AND_HOLD
                }
            }
        } else {
            if (wasIndexPinching) {
                if (isDraggingActive) {
                    isDraggingActive = false
                    events += GestureEvent.DragEnded(smoothedX, smoothedY)
                } else if (!pinchHoldFired) {
                    if (doublePinchRule != null) {
                        pendingSinglePinchReleaseMs = now
                    } else if (singlePinchRule != null && canFire(singlePinchRule, now)) {
                        events += fireRule(singlePinchRule, now)
                        recordTrigger(GestureTriggerType.PINCH_THUMB_INDEX, now, enabledRules, events)
                    }
                }
                lastIndexPinchReleaseMs = now
            } else if (pendingSinglePinchReleaseMs > 0L && (now - pendingSinglePinchReleaseMs) > 420L) {
                pendingSinglePinchReleaseMs = 0L
                if (singlePinchRule != null && canFire(singlePinchRule, now)) {
                    events += fireRule(singlePinchRule, now)
                    recordTrigger(GestureTriggerType.PINCH_THUMB_INDEX, now, enabledRules, events)
                }
            }
        }
        wasIndexPinching = isIndexPinching

        // 2. Other pinches
        if (isMiddlePinching) {
            detectedTrigger = GestureTriggerType.PINCH_THUMB_MIDDLE
            evaluateInstantTrigger(GestureTriggerType.PINCH_THUMB_MIDDLE, enabledRules, now, events)
        } else if (isRingPinching) {
            detectedTrigger = GestureTriggerType.PINCH_THUMB_RING
            evaluateInstantTrigger(GestureTriggerType.PINCH_THUMB_RING, enabledRules, now, events)
        } else if (isPinkyPinching) {
            detectedTrigger = GestureTriggerType.PINCH_THUMB_PINKY
            evaluateInstantTrigger(GestureTriggerType.PINCH_THUMB_PINKY, enabledRules, now, events)
        }

        // 3. Directional swipe triggers
        val swipeTrigger = when (movementDirection) {
            MovementDirection.UP -> GestureTriggerType.SWIPE_UP
            MovementDirection.DOWN -> GestureTriggerType.SWIPE_DOWN
            MovementDirection.LEFT -> GestureTriggerType.SWIPE_LEFT
            MovementDirection.RIGHT -> GestureTriggerType.SWIPE_RIGHT
            MovementDirection.NONE -> null
        }
        if (swipeTrigger != null && !isIndexPinching && !isDraggingActive) {
            detectedTrigger = swipeTrigger
            evaluateDirectionalTrigger(swipeTrigger, movementDirection, enabledRules, now, events)
        }

        // 4. Static hand postures & custom finger combinations
        val postureTrigger = classifyPosture(extendedFingers, landmarks)
        if (postureTrigger != null && !isIndexPinching && !isMiddlePinching) {
            if (detectedTrigger == null) detectedTrigger = postureTrigger
            if (activePosture != postureTrigger) {
                activePosture = postureTrigger
                postureStartMs = now
            } else {
                val heldMs = now - postureStartMs
                enabledRules.filter {
                    it.triggerType == postureTrigger &&
                        (it.movementDirection == MovementDirection.NONE || it.movementDirection == movementDirection) &&
                        heldMs >= it.activationDurationMs &&
                        canFire(it, now)
                }.forEach { rule ->
                    events += fireRule(rule, now)
                    recordTrigger(postureTrigger, now, enabledRules, events)
                }
            }
        } else {
            activePosture = null
        }

        // 5. Custom finger combinations
        enabledRules.filter {
            it.triggerType == GestureTriggerType.CUSTOM_COMBINATION &&
                it.fingerCombination == extendedFingers &&
                (it.movementDirection == MovementDirection.NONE || it.movementDirection == movementDirection) &&
                canFire(it, now)
        }.forEach { rule ->
            events += fireRule(rule, now)
        }

        return EngineFrameOutput(
            cursorX = smoothedX,
            cursorY = smoothedY,
            extendedFingers = extendedFingers,
            detectedTrigger = detectedTrigger,
            events = events
        )
    }

    private fun evaluateInstantTrigger(
        trigger: GestureTriggerType,
        rules: List<GestureRule>,
        now: Long,
        events: MutableList<GestureEvent>
    ) {
        val matching = rules.filter { it.triggerType == trigger && canFire(it, now) }
        matching.forEach { rule ->
            events += fireRule(rule, now)
        }
        if (matching.isNotEmpty()) {
            recordTrigger(trigger, now, rules, events)
        }
    }

    private fun evaluateDirectionalTrigger(
        trigger: GestureTriggerType,
        direction: MovementDirection,
        rules: List<GestureRule>,
        now: Long,
        events: MutableList<GestureEvent>
    ) {
        val matching = rules.filter {
            (it.triggerType == trigger || it.movementDirection == direction) &&
                it.triggerType != GestureTriggerType.CUSTOM_COMBINATION &&
                canFire(it, now)
        }
        matching.forEach { rule ->
            events += fireRule(rule, now)
        }
        if (matching.isNotEmpty()) {
            recordTrigger(trigger, now, rules, events)
        }
    }

    private fun recordTrigger(
        trigger: GestureTriggerType,
        now: Long,
        rules: List<GestureRule>,
        events: MutableList<GestureEvent>
    ) {
        triggerHistory.addLast(TriggerHistoryItem(trigger, now))
        while (triggerHistory.isNotEmpty() && now - triggerHistory.first().timestampMs > 2500L) {
            triggerHistory.removeFirst()
        }

        val seqRules = rules.filter { it.triggerType == GestureTriggerType.SEQUENCE && it.sequenceSteps.isNotEmpty() }
        for (rule in seqRules) {
            val steps = rule.sequenceSteps
            if (triggerHistory.size >= steps.size) {
                val recent = triggerHistory.takeLast(steps.size).map { it.trigger }
                if (recent == steps && canFire(rule, now)) {
                    events += fireRule(rule, now)
                    triggerHistory.clear()
                    break
                }
            }
        }
    }

    private fun canFire(rule: GestureRule, now: Long): Boolean {
        val last = lastRuleTriggerMs[rule.id] ?: return true
        return (now - last) >= rule.cooldownMs
    }

    private fun fireRule(rule: GestureRule, now: Long): GestureEvent.ActionTriggered {
        lastRuleTriggerMs[rule.id] = now
        return GestureEvent.ActionTriggered(
            rule = rule,
            action = rule.action,
            cursorX = smoothedX,
            cursorY = smoothedY
        )
    }

    private fun mapToScreenNormalized(
        rawX: Float,
        rawY: Float,
        cursorSettings: CursorSettings,
        calibration: CalibrationSettings
    ): Pair<Float, Float> {
        val effectiveX = if (calibration.mirrorHorizontal) 1f - rawX else rawX
        val spanX = (calibration.maxX - calibration.minX).coerceAtLeast(0.1f)
        val spanY = (calibration.maxY - calibration.minY).coerceAtLeast(0.1f)

        val calX = ((effectiveX - calibration.minX) / spanX).coerceIn(0f, 1f)
        val calY = ((rawY - calibration.minY) / spanY).coerceIn(0f, 1f)

        val gain = (cursorSettings.sensitivity * cursorSettings.speed).coerceIn(0.4f, 3.0f)
        val outX = (0.5f + (calX - 0.5f) * gain).coerceIn(0f, 1f)
        val outY = (0.5f + (calY - 0.5f) * gain).coerceIn(0f, 1f)
        return outX to outY
    }

    private fun detectExtendedFingers(
        landmarks: List<HandLandmarkPoint>,
        palmScale: Float
    ): Set<FingerType> {
        val result = mutableSetOf<FingerType>()
        val wrist = landmarks[0]

        // Thumb: tip (4) farther from pinky MCP (17) than IP (3) is
        val thumbExtended = distance(landmarks[4], landmarks[17]) > distance(landmarks[3], landmarks[17]) + 0.12f * palmScale
        if (thumbExtended) result += FingerType.THUMB

        // Other 4 fingers: tip farther from wrist than PIP joint
        if (distance(landmarks[8], wrist) > distance(landmarks[6], wrist) + 0.08f * palmScale) {
            result += FingerType.INDEX
        }
        if (distance(landmarks[12], wrist) > distance(landmarks[10], wrist) + 0.08f * palmScale) {
            result += FingerType.MIDDLE
        }
        if (distance(landmarks[16], wrist) > distance(landmarks[14], wrist) + 0.08f * palmScale) {
            result += FingerType.RING
        }
        if (distance(landmarks[20], wrist) > distance(landmarks[18], wrist) + 0.08f * palmScale) {
            result += FingerType.PINKY
        }

        return result
    }

    private fun classifyPosture(
        extended: Set<FingerType>,
        landmarks: List<HandLandmarkPoint>
    ): GestureTriggerType? {
        return when {
            extended.size == 5 -> GestureTriggerType.OPEN_PALM
            extended.isEmpty() -> GestureTriggerType.CLOSED_FIST
            extended == setOf(FingerType.THUMB) && landmarks[4].y < landmarks[2].y -> GestureTriggerType.THUMB_UP
            extended == setOf(FingerType.INDEX, FingerType.MIDDLE) -> GestureTriggerType.PEACE_SIGN
            extended == setOf(FingerType.INDEX) -> GestureTriggerType.POINTING
            else -> null
        }
    }

    private fun detectMovementDirection(
        rawX: Float,
        rawY: Float,
        now: Long,
        mirrorHorizontal: Boolean
    ): MovementDirection {
        val x = if (mirrorHorizontal) 1f - rawX else rawX
        positionHistory.addLast(PositionSample(x, rawY, now))
        while (positionHistory.isNotEmpty() && now - positionHistory.first().timestampMs > 180L) {
            positionHistory.removeFirst()
        }
        if (positionHistory.size < 3) return MovementDirection.NONE

        val first = positionHistory.first()
        val last = positionHistory.last()
        val dt = (last.timestampMs - first.timestampMs).coerceAtLeast(1L)
        if (dt < 60L) return MovementDirection.NONE

        val dx = last.x - first.x
        val dy = last.y - first.y
        val threshold = 0.11f

        return when {
            abs(dx) > abs(dy) && abs(dx) > threshold -> {
                positionHistory.clear()
                if (dx > 0) MovementDirection.RIGHT else MovementDirection.LEFT
            }
            abs(dy) > abs(dx) && abs(dy) > threshold -> {
                positionHistory.clear()
                if (dy > 0) MovementDirection.DOWN else MovementDirection.UP
            }
            else -> MovementDirection.NONE
        }
    }

    private fun distance(a: HandLandmarkPoint, b: HandLandmarkPoint): Float {
        return hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble()).toFloat()
    }
}
