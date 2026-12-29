package com.airenissay.gesture.data.repository

import com.airenissay.gesture.data.local.datastore.SettingsDataStore
import com.airenissay.gesture.data.local.db.AirEnissayDao
import com.airenissay.gesture.data.local.db.AppShortcutEntity
import com.airenissay.gesture.data.local.db.DefaultSeedData
import com.airenissay.gesture.data.local.db.GestureProfileEntity
import com.airenissay.gesture.data.local.db.GestureRuleEntity
import com.airenissay.gesture.domain.model.AppLanguage
import com.airenissay.gesture.domain.model.AppShortcut
import com.airenissay.gesture.domain.model.CalibrationSettings
import com.airenissay.gesture.domain.model.CameraSettings
import com.airenissay.gesture.domain.model.CursorSettings
import com.airenissay.gesture.domain.model.GestureProfile
import com.airenissay.gesture.domain.model.GestureRule
import com.airenissay.gesture.domain.model.TrackingRuntimeState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID

class AirEnissayRepository(
    private val dao: AirEnissayDao,
    private val settingsDataStore: SettingsDataStore
) {
    private val _runtimeState = MutableStateFlow(TrackingRuntimeState())
    val runtimeState: StateFlow<TrackingRuntimeState> = _runtimeState.asStateFlow()

    val language: Flow<AppLanguage> = settingsDataStore.languageFlow
    val onboardingCompleted: Flow<Boolean> = settingsDataStore.onboardingCompletedFlow
    val activeProfileId: Flow<String> = settingsDataStore.activeProfileIdFlow
    val cursorSettings: Flow<CursorSettings> = settingsDataStore.cursorSettingsFlow
    val calibrationSettings: Flow<CalibrationSettings> = settingsDataStore.calibrationSettingsFlow
    val cameraSettings: Flow<CameraSettings> = settingsDataStore.cameraSettingsFlow

    val profiles: Flow<List<GestureProfile>> = dao.observeProfiles().map { list ->
        list.map { it.toDomain() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeProfileRules: Flow<List<GestureRule>> = activeProfileId.flatMapLatest { profileId ->
        dao.observeRulesForProfile(profileId).map { list -> list.map { it.toDomain() } }
    }

    fun observeRulesForProfile(profileId: String): Flow<List<GestureRule>> =
        dao.observeRulesForProfile(profileId).map { list -> list.map { it.toDomain() } }

    val appShortcuts: Flow<List<AppShortcut>> = dao.observeAppShortcuts().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun ensureSeeded() {
        dao.seedInitialData(
            profiles = DefaultSeedData.defaultProfiles().map { GestureProfileEntity.fromDomain(it) },
            rules = DefaultSeedData.defaultRules().map { GestureRuleEntity.fromDomain(it) }
        )
    }

    fun updateRuntimeState(transform: (TrackingRuntimeState) -> TrackingRuntimeState) {
        _runtimeState.update(transform)
    }

    suspend fun setLanguage(language: AppLanguage) = settingsDataStore.setLanguage(language)

    suspend fun setOnboardingCompleted(completed: Boolean) =
        settingsDataStore.setOnboardingCompleted(completed)

    suspend fun setActiveProfile(profileId: String) {
        dao.markActiveProfile(profileId)
        settingsDataStore.setActiveProfileId(profileId)
    }

    suspend fun saveProfile(profile: GestureProfile) {
        dao.insertProfile(GestureProfileEntity.fromDomain(profile))
    }

    suspend fun deleteProfile(profileId: String) {
        if (profileId == "profile_general") return
        dao.deleteRulesByProfile(profileId)
        dao.deleteProfile(profileId)
        setActiveProfile("profile_general")
    }

    suspend fun getRuleById(ruleId: String): GestureRule? =
        dao.getRuleById(ruleId)?.toDomain()

    suspend fun saveRule(rule: GestureRule) {
        dao.insertRule(GestureRuleEntity.fromDomain(rule))
    }

    suspend fun deleteRule(ruleId: String) {
        dao.deleteRule(ruleId)
    }

    suspend fun duplicateRule(rule: GestureRule) {
        val copy = rule.copy(
            id = "rule_${UUID.randomUUID()}",
            name = "${rule.name} (Copy)",
            nameAr = "${rule.nameAr} (نسخة)",
            isDefault = false,
            isEnabled = false
        )
        dao.insertRule(GestureRuleEntity.fromDomain(copy))
    }

    suspend fun toggleRuleEnabled(rule: GestureRule, enabled: Boolean) {
        dao.insertRule(GestureRuleEntity.fromDomain(rule.copy(isEnabled = enabled)))
    }

    suspend fun updateCursorSettings(settings: CursorSettings) =
        settingsDataStore.updateCursorSettings(settings)

    suspend fun updateCalibrationSettings(settings: CalibrationSettings) =
        settingsDataStore.updateCalibrationSettings(settings)

    suspend fun updateCameraSettings(settings: CameraSettings) =
        settingsDataStore.updateCameraSettings(settings)

    suspend fun saveAppShortcut(shortcut: AppShortcut) {
        dao.insertAppShortcut(AppShortcutEntity.fromDomain(shortcut))
    }

    suspend fun deleteAppShortcut(shortcutId: String) {
        dao.deleteAppShortcut(shortcutId)
    }
}
