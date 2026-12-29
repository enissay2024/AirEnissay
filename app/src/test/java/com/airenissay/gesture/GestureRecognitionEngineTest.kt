package com.airenissay.gesture

import com.airenissay.gesture.data.local.db.DefaultSeedData
import com.airenissay.gesture.domain.gesture.GestureEvent
import com.airenissay.gesture.domain.gesture.GestureRecognitionEngine
import com.airenissay.gesture.domain.model.AndroidAction
import com.airenissay.gesture.domain.model.CalibrationSettings
import com.airenissay.gesture.domain.model.CursorSettings
import com.airenissay.gesture.domain.model.HandLandmarkPoint
import com.airenissay.gesture.domain.model.HandSide
import com.airenissay.gesture.domain.model.TrackedHand
import org.junit.Assert.assertTrue
import org.junit.Test

class GestureRecognitionEngineTest {

    private val generalRules = DefaultSeedData.defaultRules()
        .filter { it.profileId == "profile_general" }

    private fun baseOpenHandLandmarks(
        centerX: Float = 0.5f,
        centerY: Float = 0.5f
    ): MutableList<HandLandmarkPoint> {
        val pts = MutableList(21) { HandLandmarkPoint(centerX, centerY) }
        pts[0] = HandLandmarkPoint(centerX, centerY + 0.18f) // wrist
        pts[2] = HandLandmarkPoint(centerX - 0.06f, centerY + 0.08f)
        pts[3] = HandLandmarkPoint(centerX - 0.10f, centerY + 0.04f)
        pts[4] = HandLandmarkPoint(centerX - 0.14f, centerY) // thumb tip
        pts[5] = HandLandmarkPoint(centerX - 0.05f, centerY)
        pts[6] = HandLandmarkPoint(centerX - 0.05f, centerY - 0.08f)
        pts[8] = HandLandmarkPoint(centerX - 0.05f, centerY - 0.16f) // index tip
        pts[9] = HandLandmarkPoint(centerX, centerY) // middle MCP
        pts[10] = HandLandmarkPoint(centerX, centerY - 0.09f)
        pts[12] = HandLandmarkPoint(centerX, centerY - 0.18f) // middle tip
        pts[13] = HandLandmarkPoint(centerX + 0.05f, centerY)
        pts[14] = HandLandmarkPoint(centerX + 0.05f, centerY - 0.08f)
        pts[16] = HandLandmarkPoint(centerX + 0.05f, centerY - 0.16f) // ring tip
        pts[17] = HandLandmarkPoint(centerX + 0.09f, centerY + 0.02f)
        pts[18] = HandLandmarkPoint(centerX + 0.09f, centerY - 0.06f)
        pts[20] = HandLandmarkPoint(centerX + 0.09f, centerY - 0.13f) // pinky tip
        return pts
    }

    @Test
    fun thumbIndexPinch_triggersLeftClick() {
        val engine = GestureRecognitionEngine()
        val pinchPts = baseOpenHandLandmarks().apply {
            this[4] = HandLandmarkPoint(0.45f, 0.40f)
            this[8] = HandLandmarkPoint(0.46f, 0.40f)
        }
        // Start pinch
        engine.processHand(
            TrackedHand(pinchPts, HandSide.RIGHT, 0.9f, 100L),
            generalRules, CursorSettings(), CalibrationSettings()
        )
        // Release pinch
        val openPts = baseOpenHandLandmarks()
        engine.processHand(
            TrackedHand(openPts, HandSide.RIGHT, 0.9f, 180L),
            generalRules, CursorSettings(), CalibrationSettings()
        )
        // Wait past double-pinch window (420ms)
        val out = engine.processHand(
            TrackedHand(openPts, HandSide.RIGHT, 0.9f, 650L),
            generalRules, CursorSettings(), CalibrationSettings()
        )
        assertTrue(
            out.events.any { it is GestureEvent.ActionTriggered && it.action == AndroidAction.LEFT_CLICK }
        )
    }

    @Test
    fun doublePinch_triggersDoubleClick() {
        val engine = GestureRecognitionEngine()
        val pinchPts = baseOpenHandLandmarks().apply {
            this[4] = HandLandmarkPoint(0.45f, 0.40f)
            this[8] = HandLandmarkPoint(0.46f, 0.40f)
        }
        val openPts = baseOpenHandLandmarks()

        engine.processHand(TrackedHand(pinchPts, HandSide.RIGHT, 0.9f, 100L), generalRules, CursorSettings(), CalibrationSettings())
        engine.processHand(TrackedHand(openPts, HandSide.RIGHT, 0.9f, 160L), generalRules, CursorSettings(), CalibrationSettings())
        val out = engine.processHand(TrackedHand(pinchPts, HandSide.RIGHT, 0.9f, 280L), generalRules, CursorSettings(), CalibrationSettings())

        assertTrue(
            out.events.any { it is GestureEvent.ActionTriggered && it.action == AndroidAction.DOUBLE_CLICK }
        )
    }

    @Test
    fun pinchAndHold_triggersDragLifecycle() {
        val engine = GestureRecognitionEngine()
        val pinchPts = baseOpenHandLandmarks().apply {
            this[4] = HandLandmarkPoint(0.45f, 0.40f)
            this[8] = HandLandmarkPoint(0.46f, 0.40f)
        }
        val openPts = baseOpenHandLandmarks()

        engine.processHand(TrackedHand(pinchPts, HandSide.RIGHT, 0.9f, 100L), generalRules, CursorSettings(), CalibrationSettings())
        val startOut = engine.processHand(TrackedHand(pinchPts, HandSide.RIGHT, 0.9f, 600L), generalRules, CursorSettings(), CalibrationSettings())
        val moveOut = engine.processHand(TrackedHand(pinchPts, HandSide.RIGHT, 0.9f, 680L), generalRules, CursorSettings(), CalibrationSettings())
        val endOut = engine.processHand(TrackedHand(openPts, HandSide.RIGHT, 0.9f, 750L), generalRules, CursorSettings(), CalibrationSettings())

        assertTrue(startOut.events.any { it is GestureEvent.DragStarted })
        assertTrue(moveOut.events.any { it is GestureEvent.DragMoved })
        assertTrue(endOut.events.any { it is GestureEvent.DragEnded })
    }

    @Test
    fun closedFist_triggersPauseControl() {
        val engine = GestureRecognitionEngine()
        val fistPts = MutableList(21) { HandLandmarkPoint(0.5f, 0.5f) }.apply {
            this[0] = HandLandmarkPoint(0.5f, 0.7f)
            this[9] = HandLandmarkPoint(0.5f, 0.5f)
            this[17] = HandLandmarkPoint(0.56f, 0.52f)
            // Keep all finger tips closer to wrist than PIPs
            this[3] = HandLandmarkPoint(0.48f, 0.55f)
            this[4] = HandLandmarkPoint(0.52f, 0.55f)
            this[6] = HandLandmarkPoint(0.46f, 0.46f)
            this[8] = HandLandmarkPoint(0.46f, 0.56f)
            this[10] = HandLandmarkPoint(0.50f, 0.45f)
            this[12] = HandLandmarkPoint(0.50f, 0.56f)
            this[14] = HandLandmarkPoint(0.54f, 0.46f)
            this[16] = HandLandmarkPoint(0.54f, 0.56f)
            this[18] = HandLandmarkPoint(0.58f, 0.48f)
            this[20] = HandLandmarkPoint(0.58f, 0.57f)
        }

        engine.processHand(TrackedHand(fistPts, HandSide.RIGHT, 0.9f, 100L), generalRules, CursorSettings(), CalibrationSettings())
        val out = engine.processHand(TrackedHand(fistPts, HandSide.RIGHT, 0.9f, 650L), generalRules, CursorSettings(), CalibrationSettings())

        assertTrue(
            out.events.any { it is GestureEvent.ActionTriggered && it.action == AndroidAction.PAUSE_CONTROL }
        )
    }

    @Test
    fun swipeUp_triggersScrollUp() {
        val engine = GestureRecognitionEngine()
        val p1 = baseOpenHandLandmarks(0.5f, 0.70f)
        val p2 = baseOpenHandLandmarks(0.5f, 0.60f)
        val p3 = baseOpenHandLandmarks(0.5f, 0.45f)

        engine.processHand(TrackedHand(p1, HandSide.RIGHT, 0.9f, 100L), generalRules, CursorSettings(), CalibrationSettings())
        engine.processHand(TrackedHand(p2, HandSide.RIGHT, 0.9f, 150L), generalRules, CursorSettings(), CalibrationSettings())
        val out = engine.processHand(TrackedHand(p3, HandSide.RIGHT, 0.9f, 210L), generalRules, CursorSettings(), CalibrationSettings())

        assertTrue(
            out.events.any { it is GestureEvent.ActionTriggered && it.action == AndroidAction.SCROLL_UP }
        )
    }
}
