package com.airenissay.gesture.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.airenissay.gesture.domain.model.AppLanguage
import com.airenissay.gesture.domain.model.CalibrationSettings
import com.airenissay.gesture.domain.model.CameraSettings
import com.airenissay.gesture.domain.model.CursorSettings
import com.airenissay.gesture.domain.model.CursorShape
import com.airenissay.gesture.domain.model.HandSide
import com.airenissay.gesture.domain.model.ResolutionPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "air_enissay_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")

        // Cursor
        val CURSOR_SIZE_DP = floatPreferencesKey("cursor_size_dp")
        val CURSOR_COLOR_HEX = longPreferencesKey("cursor_color_hex")
        val CURSOR_SHAPE = stringPreferencesKey("cursor_shape")
        val CURSOR_OPACITY = floatPreferencesKey("cursor_opacity")
        val CURSOR_SENSITIVITY = floatPreferencesKey("cursor_sensitivity")
        val CURSOR_SPEED = floatPreferencesKey("cursor_speed")
        val CURSOR_SMOOTHING = floatPreferencesKey("cursor_smoothing")
        val CURSOR_CLICK_ANIM = booleanPreferencesKey("cursor_click_anim")

        // Calibration
        val CAL_MIN_X = floatPreferencesKey("cal_min_x")
        val CAL_MAX_X = floatPreferencesKey("cal_max_x")
        val CAL_MIN_Y = floatPreferencesKey("cal_min_y")
        val CAL_MAX_Y = floatPreferencesKey("cal_max_y")
        val CAL_MIRROR = booleanPreferencesKey("cal_mirror")
        val CAL_DEAD_ZONE = floatPreferencesKey("cal_dead_zone")

        // Camera
        val CAMERA_HAND = stringPreferencesKey("camera_hand")
        val CAMERA_FPS = intPreferencesKey("camera_fps")
        val CAMERA_RES = stringPreferencesKey("camera_res")
        val CAMERA_AUTO_PAUSE = booleanPreferencesKey("camera_auto_pause")
        val CAMERA_CONFIDENCE = floatPreferencesKey("camera_confidence")
    }

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        when (prefs[Keys.LANGUAGE]) {
            AppLanguage.ARABIC.code -> AppLanguage.ARABIC
            else -> AppLanguage.ENGLISH
        }
    }

    val onboardingCompletedFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }

    val activeProfileIdFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_PROFILE_ID] ?: "profile_general"
    }

    val cursorSettingsFlow: Flow<CursorSettings> = context.dataStore.data.map { prefs ->
        CursorSettings(
            sizeDp = prefs[Keys.CURSOR_SIZE_DP] ?: 28f,
            colorHex = prefs[Keys.CURSOR_COLOR_HEX] ?: 0xFFC77DFF,
            shape = prefs[Keys.CURSOR_SHAPE]?.let { runCatching { CursorShape.valueOf(it) }.getOrNull() }
                ?: CursorShape.RING,
            opacity = prefs[Keys.CURSOR_OPACITY] ?: 0.9f,
            sensitivity = prefs[Keys.CURSOR_SENSITIVITY] ?: 1.4f,
            speed = prefs[Keys.CURSOR_SPEED] ?: 1.2f,
            smoothing = prefs[Keys.CURSOR_SMOOTHING] ?: 0.65f,
            clickAnimationEnabled = prefs[Keys.CURSOR_CLICK_ANIM] ?: true
        )
    }

    val calibrationSettingsFlow: Flow<CalibrationSettings> = context.dataStore.data.map { prefs ->
        CalibrationSettings(
            minX = prefs[Keys.CAL_MIN_X] ?: 0.15f,
            maxX = prefs[Keys.CAL_MAX_X] ?: 0.85f,
            minY = prefs[Keys.CAL_MIN_Y] ?: 0.15f,
            maxY = prefs[Keys.CAL_MAX_Y] ?: 0.85f,
            mirrorHorizontal = prefs[Keys.CAL_MIRROR] ?: true,
            deadZone = prefs[Keys.CAL_DEAD_ZONE] ?: 0.008f
        )
    }

    val cameraSettingsFlow: Flow<CameraSettings> = context.dataStore.data.map { prefs ->
        CameraSettings(
            selectedHand = prefs[Keys.CAMERA_HAND]?.let { runCatching { HandSide.valueOf(it) }.getOrNull() }
                ?: HandSide.RIGHT,
            targetFps = prefs[Keys.CAMERA_FPS] ?: 24,
            resolutionPreset = prefs[Keys.CAMERA_RES]?.let { runCatching { ResolutionPreset.valueOf(it) }.getOrNull() }
                ?: ResolutionPreset.BALANCED,
            autoPauseOnHandLost = prefs[Keys.CAMERA_AUTO_PAUSE] ?: true,
            detectionConfidence = prefs[Keys.CAMERA_CONFIDENCE] ?: 0.6f
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setActiveProfileId(profileId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_PROFILE_ID] = profileId }
    }

    suspend fun updateCursorSettings(settings: CursorSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CURSOR_SIZE_DP] = settings.sizeDp
            prefs[Keys.CURSOR_COLOR_HEX] = settings.colorHex
            prefs[Keys.CURSOR_SHAPE] = settings.shape.name
            prefs[Keys.CURSOR_OPACITY] = settings.opacity
            prefs[Keys.CURSOR_SENSITIVITY] = settings.sensitivity
            prefs[Keys.CURSOR_SPEED] = settings.speed
            prefs[Keys.CURSOR_SMOOTHING] = settings.smoothing
            prefs[Keys.CURSOR_CLICK_ANIM] = settings.clickAnimationEnabled
        }
    }

    suspend fun updateCalibrationSettings(settings: CalibrationSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CAL_MIN_X] = settings.minX
            prefs[Keys.CAL_MAX_X] = settings.maxX
            prefs[Keys.CAL_MIN_Y] = settings.minY
            prefs[Keys.CAL_MAX_Y] = settings.maxY
            prefs[Keys.CAL_MIRROR] = settings.mirrorHorizontal
            prefs[Keys.CAL_DEAD_ZONE] = settings.deadZone
        }
    }

    suspend fun updateCameraSettings(settings: CameraSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CAMERA_HAND] = settings.selectedHand.name
            prefs[Keys.CAMERA_FPS] = settings.targetFps
            prefs[Keys.CAMERA_RES] = settings.resolutionPreset.name
            prefs[Keys.CAMERA_AUTO_PAUSE] = settings.autoPauseOnHandLost
            prefs[Keys.CAMERA_CONFIDENCE] = settings.detectionConfidence
        }
    }
}
