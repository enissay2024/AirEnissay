package com.airenissay.gesture.presentation

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.airenissay.gesture.AirEnissayApp
import com.airenissay.gesture.core.PermissionHelper
import com.airenissay.gesture.domain.model.AppLanguage
import com.airenissay.gesture.domain.model.AppShortcut
import com.airenissay.gesture.domain.model.CalibrationSettings
import com.airenissay.gesture.domain.model.CameraSettings
import com.airenissay.gesture.domain.model.ControlStatus
import com.airenissay.gesture.domain.model.CursorSettings
import com.airenissay.gesture.domain.model.GestureConflict
import com.airenissay.gesture.domain.model.GestureProfile
import com.airenissay.gesture.domain.model.GestureRule
import com.airenissay.gesture.domain.model.PermissionStatusState
import com.airenissay.gesture.domain.model.ProfileType
import com.airenissay.gesture.domain.model.TrackingRuntimeState
import com.airenissay.gesture.service.AirEnissayForegroundService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class InstalledAppInfo(
    val appName: String,
    val packageName: String
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as AirEnissayApp).container
    private val repository = container.repository
    private val conflictDetector = container.conflictDetector

    val language: StateFlow<AppLanguage> = repository.language.stateIn(
        viewModelScope, SharingStarted.Eagerly, AppLanguage.ENGLISH
    )

    val onboardingCompleted: StateFlow<Boolean> = repository.onboardingCompleted.stateIn(
        viewModelScope, SharingStarted.Eagerly, false
    )

    val profiles: StateFlow<List<GestureProfile>> = repository.profiles.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )

    val activeProfileId: StateFlow<String> = repository.activeProfileId.stateIn(
        viewModelScope, SharingStarted.Eagerly, "profile_general"
    )

    val activeRules: StateFlow<List<GestureRule>> = repository.activeProfileRules.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )

    val conflicts: StateFlow<List<GestureConflict>> = activeRules
        .map { conflictDetector.detectConflicts(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val cursorSettings: StateFlow<CursorSettings> = repository.cursorSettings.stateIn(
        viewModelScope, SharingStarted.Eagerly, CursorSettings()
    )

    val calibrationSettings: StateFlow<CalibrationSettings> = repository.calibrationSettings.stateIn(
        viewModelScope, SharingStarted.Eagerly, CalibrationSettings()
    )

    val cameraSettings: StateFlow<CameraSettings> = repository.cameraSettings.stateIn(
        viewModelScope, SharingStarted.Eagerly, CameraSettings()
    )

    val appShortcuts: StateFlow<List<AppShortcut>> = repository.appShortcuts.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )

    val runtimeState: StateFlow<TrackingRuntimeState> = repository.runtimeState

    private val _permissions = MutableStateFlow(PermissionHelper.getPermissionStatus(application))
    val permissions: StateFlow<PermissionStatusState> = _permissions.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    fun refreshPermissions(context: Context = getApplication()) {
        _permissions.value = PermissionHelper.getPermissionStatus(context)
    }

    fun startControl(context: Context) {
        val perms = PermissionHelper.getPermissionStatus(context)
        _permissions.value = perms
        if (!perms.cameraGranted || !perms.overlayGranted) {
            repository.updateRuntimeState {
                it.copy(controlStatus = ControlStatus.PERMISSION_REQUIRED)
            }
            return
        }
        AirEnissayForegroundService.start(context)
    }

    fun stopControl(context: Context) {
        AirEnissayForegroundService.stop(context)
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(lang) }
    }

    fun completeOnboarding() {
        viewModelScope.launch { repository.setOnboardingCompleted(true) }
    }

    fun setActiveProfile(profileId: String) {
        viewModelScope.launch { repository.setActiveProfile(profileId) }
    }

    fun createCustomProfile(name: String, nameAr: String) {
        viewModelScope.launch {
            val id = "profile_${UUID.randomUUID()}"
            val profile = GestureProfile(
                id = id,
                name = name.trim().ifEmpty { "Custom Profile" },
                nameAr = nameAr.trim().ifEmpty { name.trim().ifEmpty { "ملف مخصص" } },
                type = ProfileType.CUSTOM,
                isActive = false
            )
            repository.saveProfile(profile)
            repository.setActiveProfile(id)
        }
    }

    fun deleteProfile(profileId: String) {
        viewModelScope.launch { repository.deleteProfile(profileId) }
    }

    suspend fun getRuleById(ruleId: String): GestureRule? = repository.getRuleById(ruleId)

    fun saveRule(rule: GestureRule) {
        viewModelScope.launch { repository.saveRule(rule) }
    }

    fun deleteRule(ruleId: String) {
        viewModelScope.launch { repository.deleteRule(ruleId) }
    }

    fun duplicateRule(rule: GestureRule) {
        viewModelScope.launch { repository.duplicateRule(rule) }
    }

    fun toggleRuleEnabled(rule: GestureRule, enabled: Boolean) {
        viewModelScope.launch { repository.toggleRuleEnabled(rule, enabled) }
    }

    fun updateCursorSettings(settings: CursorSettings) {
        viewModelScope.launch { repository.updateCursorSettings(settings) }
    }

    fun updateCalibrationSettings(settings: CalibrationSettings) {
        viewModelScope.launch { repository.updateCalibrationSettings(settings) }
    }

    fun updateCameraSettings(settings: CameraSettings) {
        viewModelScope.launch { repository.updateCameraSettings(settings) }
    }

    fun saveAppShortcut(label: String, packageName: String, appName: String) {
        viewModelScope.launch {
            repository.saveAppShortcut(
                AppShortcut(
                    id = "shortcut_${UUID.randomUUID()}",
                    label = label.ifBlank { appName },
                    packageName = packageName,
                    appName = appName
                )
            )
        }
    }

    fun deleteAppShortcut(shortcutId: String) {
        viewModelScope.launch { repository.deleteAppShortcut(shortcutId) }
    }

    fun loadInstalledApps(context: Context = getApplication()) {
        viewModelScope.launch(Dispatchers.IO) {
            val pm = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = pm.queryIntentActivities(mainIntent, 0)
            val apps = resolveInfos
                .mapNotNull { info ->
                    val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                    if (pkg == context.packageName) return@mapNotNull null
                    val label = info.loadLabel(pm)?.toString() ?: pkg
                    InstalledAppInfo(appName = label, packageName = pkg)
                }
                .distinctBy { it.packageName }
                .sortedBy { it.appName.lowercase() }
            _installedApps.value = apps
        }
    }
}
