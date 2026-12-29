package com.airenissay.gesture.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.airenissay.gesture.domain.model.AndroidAction
import com.airenissay.gesture.domain.model.AppShortcut
import com.airenissay.gesture.domain.model.FingerType
import com.airenissay.gesture.domain.model.GestureProfile
import com.airenissay.gesture.domain.model.GestureRule
import com.airenissay.gesture.domain.model.GestureTriggerType
import com.airenissay.gesture.domain.model.MovementDirection
import com.airenissay.gesture.domain.model.ProfileType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "gesture_profiles")
data class GestureProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val nameAr: String,
    val type: String,
    val isActive: Boolean
) {
    fun toDomain() = GestureProfile(
        id = id,
        name = name,
        nameAr = nameAr,
        type = runCatching { ProfileType.valueOf(type) }.getOrDefault(ProfileType.CUSTOM),
        isActive = isActive
    )

    companion object {
        fun fromDomain(profile: GestureProfile) = GestureProfileEntity(
            id = profile.id,
            name = profile.name,
            nameAr = profile.nameAr,
            type = profile.type.name,
            isActive = profile.isActive
        )
    }
}

@Entity(tableName = "gesture_rules")
data class GestureRuleEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val name: String,
    val nameAr: String,
    val triggerType: String,
    val fingerCombinationJson: String,
    val movementDirection: String,
    val sequenceStepsJson: String,
    val activationDurationMs: Long,
    val sensitivity: Float,
    val action: String,
    val targetPackageName: String?,
    val isEnabled: Boolean,
    val isDefault: Boolean,
    val cooldownMs: Long
) {
    fun toDomain(): GestureRule {
        val fingers = runCatching {
            Json.decodeFromString<List<String>>(fingerCombinationJson)
                .mapNotNull { runCatching { FingerType.valueOf(it) }.getOrNull() }
                .toSet()
        }.getOrDefault(emptySet())

        val steps = runCatching {
            Json.decodeFromString<List<String>>(sequenceStepsJson)
                .mapNotNull { runCatching { GestureTriggerType.valueOf(it) }.getOrNull() }
        }.getOrDefault(emptyList())

        return GestureRule(
            id = id,
            profileId = profileId,
            name = name,
            nameAr = nameAr,
            triggerType = runCatching { GestureTriggerType.valueOf(triggerType) }
                .getOrDefault(GestureTriggerType.PINCH_THUMB_INDEX),
            fingerCombination = fingers,
            movementDirection = runCatching { MovementDirection.valueOf(movementDirection) }
                .getOrDefault(MovementDirection.NONE),
            sequenceSteps = steps,
            activationDurationMs = activationDurationMs,
            sensitivity = sensitivity,
            action = runCatching { AndroidAction.valueOf(action) }.getOrDefault(AndroidAction.NONE),
            targetPackageName = targetPackageName,
            isEnabled = isEnabled,
            isDefault = isDefault,
            cooldownMs = cooldownMs
        )
    }

    companion object {
        fun fromDomain(rule: GestureRule) = GestureRuleEntity(
            id = rule.id,
            profileId = rule.profileId,
            name = rule.name,
            nameAr = rule.nameAr,
            triggerType = rule.triggerType.name,
            fingerCombinationJson = Json.encodeToString(rule.fingerCombination.map { it.name }),
            movementDirection = rule.movementDirection.name,
            sequenceStepsJson = Json.encodeToString(rule.sequenceSteps.map { it.name }),
            activationDurationMs = rule.activationDurationMs,
            sensitivity = rule.sensitivity,
            action = rule.action.name,
            targetPackageName = rule.targetPackageName,
            isEnabled = rule.isEnabled,
            isDefault = rule.isDefault,
            cooldownMs = rule.cooldownMs
        )
    }
}

@Entity(tableName = "app_shortcuts")
data class AppShortcutEntity(
    @PrimaryKey val id: String,
    val label: String,
    val packageName: String,
    val appName: String
) {
    fun toDomain() = AppShortcut(
        id = id,
        label = label,
        packageName = packageName,
        appName = appName
    )

    companion object {
        fun fromDomain(shortcut: AppShortcut) = AppShortcutEntity(
            id = shortcut.id,
            label = shortcut.label,
            packageName = shortcut.packageName,
            appName = shortcut.appName
        )
    }
}
