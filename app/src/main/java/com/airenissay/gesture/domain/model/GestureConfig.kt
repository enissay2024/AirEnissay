package com.airenissay.gesture.domain.model

enum class ProfileType {
    GENERAL,
    MEDIA,
    BROWSING,
    CUSTOM
}

data class GestureProfile(
    val id: String,
    val name: String,
    val nameAr: String,
    val type: ProfileType,
    val isActive: Boolean = false
)

data class GestureRule(
    val id: String,
    val profileId: String,
    val name: String,
    val nameAr: String,
    val triggerType: GestureTriggerType,
    val fingerCombination: Set<FingerType> = emptySet(),
    val movementDirection: MovementDirection = MovementDirection.NONE,
    val sequenceSteps: List<GestureTriggerType> = emptyList(),
    val activationDurationMs: Long = 180L,
    val sensitivity: Float = 0.7f,
    val action: AndroidAction,
    val targetPackageName: String? = null,
    val isEnabled: Boolean = true,
    val isDefault: Boolean = false,
    val cooldownMs: Long = 450L
)

data class GestureConflict(
    val ruleAId: String,
    val ruleAName: String,
    val ruleBId: String,
    val ruleBName: String,
    val reason: ConflictReason
)

enum class ConflictReason {
    DUPLICATE_TRIGGER,
    OVERLAPPING_FINGER_COMBINATION,
    SAME_DIRECTION_CONFLICT,
    SEQUENCE_PREFIX_CONFLICT
}
