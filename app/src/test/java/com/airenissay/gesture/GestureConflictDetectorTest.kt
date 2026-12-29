package com.airenissay.gesture

import com.airenissay.gesture.domain.gesture.GestureConflictDetector
import com.airenissay.gesture.domain.model.AndroidAction
import com.airenissay.gesture.domain.model.ConflictReason
import com.airenissay.gesture.domain.model.FingerType
import com.airenissay.gesture.domain.model.GestureRule
import com.airenissay.gesture.domain.model.GestureTriggerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GestureConflictDetectorTest {

    private val detector = GestureConflictDetector()

    @Test
    fun detectsDuplicateTriggerConflict() {
        val rules = listOf(
            GestureRule(
                id = "r1", profileId = "p1", name = "Rule 1", nameAr = "1",
                triggerType = GestureTriggerType.OPEN_PALM, action = AndroidAction.HOME, isEnabled = true
            ),
            GestureRule(
                id = "r2", profileId = "p1", name = "Rule 2", nameAr = "2",
                triggerType = GestureTriggerType.OPEN_PALM, action = AndroidAction.BACK, isEnabled = true
            )
        )
        val conflicts = detector.detectConflicts(rules)
        assertEquals(1, conflicts.size)
        assertEquals(ConflictReason.DUPLICATE_TRIGGER, conflicts.first().reason)
    }

    @Test
    fun detectsCustomCombinationOverlapWithPreset() {
        val rules = listOf(
            GestureRule(
                id = "r1", profileId = "p1", name = "Peace", nameAr = "1",
                triggerType = GestureTriggerType.PEACE_SIGN, action = AndroidAction.HOME, isEnabled = true
            ),
            GestureRule(
                id = "r2", profileId = "p1", name = "Custom 2 Fingers", nameAr = "2",
                triggerType = GestureTriggerType.CUSTOM_COMBINATION,
                fingerCombination = setOf(FingerType.INDEX, FingerType.MIDDLE),
                action = AndroidAction.BACK,
                isEnabled = true
            )
        )
        val conflicts = detector.detectConflicts(rules)
        assertTrue(conflicts.any { it.reason == ConflictReason.OVERLAPPING_FINGER_COMBINATION })
    }
}
