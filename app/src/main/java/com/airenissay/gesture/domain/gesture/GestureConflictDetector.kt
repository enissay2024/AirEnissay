package com.airenissay.gesture.domain.gesture

import com.airenissay.gesture.domain.model.ConflictReason
import com.airenissay.gesture.domain.model.GestureConflict
import com.airenissay.gesture.domain.model.GestureRule
import com.airenissay.gesture.domain.model.GestureTriggerType
import com.airenissay.gesture.domain.model.MovementDirection

class GestureConflictDetector {

    fun detectConflicts(rules: List<GestureRule>): List<GestureConflict> {
        val enabledRules = rules.filter { it.isEnabled }
        val conflicts = mutableListOf<GestureConflict>()

        for (i in enabledRules.indices) {
            for (j in i + 1 until enabledRules.size) {
                val a = enabledRules[i]
                val b = enabledRules[j]
                val reason = findConflictReason(a, b)
                if (reason != null) {
                    conflicts += GestureConflict(
                        ruleAId = a.id,
                        ruleAName = a.name,
                        ruleBId = b.id,
                        ruleBName = b.name,
                        reason = reason
                    )
                }
            }
        }
        return conflicts
    }

    private fun findConflictReason(a: GestureRule, b: GestureRule): ConflictReason? {
        if (a.triggerType == b.triggerType) {
            if (a.triggerType == GestureTriggerType.CUSTOM_COMBINATION) {
                if (a.fingerCombination == b.fingerCombination &&
                    a.movementDirection == b.movementDirection
                ) {
                    return ConflictReason.OVERLAPPING_FINGER_COMBINATION
                }
            } else if (a.triggerType == GestureTriggerType.SEQUENCE) {
                if (a.sequenceSteps == b.sequenceSteps) {
                    return ConflictReason.DUPLICATE_TRIGGER
                }
                if (isPrefix(a.sequenceSteps, b.sequenceSteps) ||
                    isPrefix(b.sequenceSteps, a.sequenceSteps)
                ) {
                    return ConflictReason.SEQUENCE_PREFIX_CONFLICT
                }
            } else if (a.movementDirection == b.movementDirection) {
                return ConflictReason.DUPLICATE_TRIGGER
            }
        }

        if (a.movementDirection != MovementDirection.NONE &&
            a.movementDirection == b.movementDirection &&
            a.triggerType == b.triggerType
        ) {
            return ConflictReason.SAME_DIRECTION_CONFLICT
        }

        if (a.triggerType == GestureTriggerType.CUSTOM_COMBINATION &&
            b.triggerType != GestureTriggerType.CUSTOM_COMBINATION
        ) {
            if (matchesPresetFingers(b.triggerType, a.fingerCombination) &&
                a.movementDirection == b.movementDirection
            ) {
                return ConflictReason.OVERLAPPING_FINGER_COMBINATION
            }
        }
        if (b.triggerType == GestureTriggerType.CUSTOM_COMBINATION &&
            a.triggerType != GestureTriggerType.CUSTOM_COMBINATION
        ) {
            if (matchesPresetFingers(a.triggerType, b.fingerCombination) &&
                a.movementDirection == b.movementDirection
            ) {
                return ConflictReason.OVERLAPPING_FINGER_COMBINATION
            }
        }

        return null
    }

    private fun isPrefix(shorter: List<GestureTriggerType>, longer: List<GestureTriggerType>): Boolean {
        if (shorter.isEmpty() || shorter.size >= longer.size) return false
        return longer.take(shorter.size) == shorter
    }

    private fun matchesPresetFingers(
        trigger: GestureTriggerType,
        fingers: Set<com.airenissay.gesture.domain.model.FingerType>
    ): Boolean {
        val preset = when (trigger) {
            GestureTriggerType.OPEN_PALM -> com.airenissay.gesture.domain.model.FingerType.entries.toSet()
            GestureTriggerType.CLOSED_FIST -> emptySet()
            GestureTriggerType.THUMB_UP -> setOf(com.airenissay.gesture.domain.model.FingerType.THUMB)
            GestureTriggerType.PEACE_SIGN -> setOf(
                com.airenissay.gesture.domain.model.FingerType.INDEX,
                com.airenissay.gesture.domain.model.FingerType.MIDDLE
            )
            GestureTriggerType.POINTING -> setOf(com.airenissay.gesture.domain.model.FingerType.INDEX)
            else -> return false
        }
        return fingers == preset
    }
}
