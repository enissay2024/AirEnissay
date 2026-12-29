package com.airenissay.gesture.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CameraFront
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.airenissay.gesture.R
import com.airenissay.gesture.domain.model.AppLanguage
import com.airenissay.gesture.domain.model.CameraSettings
import com.airenissay.gesture.domain.model.ControlStatus
import com.airenissay.gesture.domain.model.GestureProfile
import com.airenissay.gesture.domain.model.HandSide
import com.airenissay.gesture.domain.model.PermissionStatusState
import com.airenissay.gesture.domain.model.TrackingRuntimeState
import com.airenissay.gesture.presentation.components.AirEnissayLogo
import com.airenissay.gesture.presentation.components.FuturisticCard
import com.airenissay.gesture.presentation.components.SectionHeader
import com.airenissay.gesture.presentation.components.StatusPill
import com.airenissay.gesture.presentation.navigation.Routes
import com.airenissay.gesture.presentation.theme.AmberWarning
import com.airenissay.gesture.presentation.theme.CyanAccent
import com.airenissay.gesture.presentation.theme.DarkPurpleElevated
import com.airenissay.gesture.presentation.theme.DeepBlack
import com.airenissay.gesture.presentation.theme.EmeraldSuccess
import com.airenissay.gesture.presentation.theme.PurpleAccent
import com.airenissay.gesture.presentation.theme.PurpleDeep
import com.airenissay.gesture.presentation.theme.PurpleGlow
import com.airenissay.gesture.presentation.theme.RoseError
import com.airenissay.gesture.presentation.theme.TextSecondary

@Composable
fun DashboardScreen(
    runtimeState: TrackingRuntimeState,
    cameraSettings: CameraSettings,
    activeProfile: GestureProfile?,
    permissions: PermissionStatusState,
    language: AppLanguage,
    onStartControl: () -> Unit,
    onStopControl: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val statusColor = when (runtimeState.controlStatus) {
        ControlStatus.ACTIVE, ControlStatus.HAND_DETECTED -> EmeraldSuccess
        ControlStatus.CAMERA_READY, ControlStatus.WAITING_FOR_HAND, ControlStatus.STARTING -> CyanAccent
        ControlStatus.PAUSED -> AmberWarning
        ControlStatus.PERMISSION_REQUIRED, ControlStatus.ERROR -> RoseError
        ControlStatus.STOPPED -> TextSecondary
    }

    val statusText = when (runtimeState.controlStatus) {
        ControlStatus.STOPPED -> stringResource(R.string.status_service_stopped)
        ControlStatus.STARTING -> stringResource(R.string.status_starting)
        ControlStatus.CAMERA_READY -> stringResource(R.string.status_camera_ready)
        ControlStatus.WAITING_FOR_HAND -> stringResource(R.string.status_waiting_for_hand)
        ControlStatus.HAND_DETECTED -> stringResource(R.string.status_hand_detected)
        ControlStatus.ACTIVE -> stringResource(R.string.status_gesture_active)
        ControlStatus.PAUSED -> stringResource(R.string.status_paused)
        ControlStatus.PERMISSION_REQUIRED -> stringResource(R.string.status_permission_required)
        ControlStatus.ERROR -> runtimeState.errorMessageKey ?: stringResource(R.string.status_error)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AirEnissayLogo(size = 46.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = PurpleGlow
                        )
                        Text(
                            text = stringResource(R.string.dashboard_subtitle),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Row {
                    IconButton(onClick = { onNavigate(Routes.HELP) }) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = stringResource(R.string.screen_help), tint = PurpleGlow)
                    }
                    IconButton(onClick = { onNavigate(Routes.ABOUT) }) {
                        Icon(Icons.Default.Info, contentDescription = stringResource(R.string.screen_about), tint = PurpleGlow)
                    }
                }
            }
        }

        // Hero Control Card
        item {
            FuturisticCard(
                borderColor = if (runtimeState.isServiceRunning) PurpleGlow else PurpleDeep
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = statusText, color = statusColor)
                        if (runtimeState.activeFps > 0) {
                            Text(
                                text = "${runtimeState.activeFps} FPS",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanAccent
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (runtimeState.isServiceRunning) onStopControl() else onStartControl()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(
                                Brush.horizontalGradient(
                                    if (runtimeState.isServiceRunning) {
                                        listOf(RoseError, Color(0xFFBE123C))
                                    } else {
                                        listOf(PurpleDeep, PurpleAccent)
                                    }
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = if (runtimeState.isServiceRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (runtimeState.isServiceRunning) {
                                stringResource(R.string.action_stop_control)
                            } else {
                                stringResource(R.string.action_start_control)
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (!permissions.allRequiredGranted) {
                        FuturisticCard(
                            borderColor = AmberWarning.copy(alpha = 0.6f),
                            onClick = { onNavigate(Routes.PERMISSIONS) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.status_permission_required),
                                        color = AmberWarning,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.dashboard_perm_hint),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Icon(Icons.Default.Security, contentDescription = null, tint = AmberWarning)
                            }
                        }
                    }
                }
            }
        }

        // Live Telemetry Grid
        item {
            SectionHeader(stringResource(R.string.dashboard_live_status))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TelemetryTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.label_camera_status),
                    value = if (runtimeState.isServiceRunning) stringResource(R.string.state_active) else stringResource(R.string.state_off),
                    color = if (runtimeState.isServiceRunning) CyanAccent else TextSecondary
                )
                TelemetryTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.label_hand_status),
                    value = if (runtimeState.isHandDetected) stringResource(R.string.status_hand_detected) else stringResource(R.string.status_waiting_for_hand),
                    color = if (runtimeState.isHandDetected) EmeraldSuccess else TextSecondary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TelemetryTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.label_cursor_status),
                    value = if (runtimeState.isCursorVisible) stringResource(R.string.state_visible) else stringResource(R.string.state_hidden),
                    color = if (runtimeState.isCursorVisible) PurpleGlow else TextSecondary
                )
                TelemetryTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.label_selected_hand),
                    value = if (cameraSettings.selectedHand == HandSide.RIGHT) {
                        stringResource(R.string.hand_right)
                    } else {
                        stringResource(R.string.hand_left)
                    },
                    color = CyanAccent
                )
            }
        }

        // Active Profile & Shortcuts
        item {
            FuturisticCard(onClick = { onNavigate(Routes.PROFILES) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.label_active_profile),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = if (language == AppLanguage.ARABIC) {
                                activeProfile?.nameAr ?: "عام"
                            } else {
                                activeProfile?.name ?: "General"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = PurpleGlow
                        )
                    }
                    StatusPill(label = stringResource(R.string.action_change), color = PurpleAccent)
                }
            }
        }

        // Navigation Grid to all Settings & Tools
        item {
            SectionHeader(stringResource(R.string.dashboard_controls_settings))
            val items = listOf(
                Triple(R.string.screen_gesture_manager, Icons.Default.Gesture, Routes.GESTURE_MANAGER),
                Triple(R.string.screen_cursor_settings, Icons.Default.Mouse, Routes.CURSOR_SETTINGS),
                Triple(R.string.screen_calibration, Icons.Default.CenterFocusStrong, Routes.CALIBRATION),
                Triple(R.string.screen_camera_settings, Icons.Default.CameraFront, Routes.CAMERA_SETTINGS),
                Triple(R.string.screen_gesture_profiles, Icons.Default.Tune, Routes.PROFILES),
                Triple(R.string.screen_app_shortcuts, Icons.Default.Apps, Routes.APP_SHORTCUTS),
                Triple(R.string.screen_language_settings, Icons.Default.Language, Routes.LANGUAGE),
                Triple(R.string.screen_permissions_center, Icons.Default.Security, Routes.PERMISSIONS)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { (titleRes, icon, route) ->
                            ShortcutCard(
                                modifier = Modifier.weight(1f),
                                title = stringResource(titleRes),
                                icon = icon,
                                onClick = { onNavigate(route) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryTile(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    color: Color
) {
    FuturisticCard(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ShortcutCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    FuturisticCard(modifier = modifier, onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = PurpleGlow,
            modifier = Modifier
                .size(32.dp)
                .background(DarkPurpleElevated, RoundedCornerShape(10.dp))
                .padding(6.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
