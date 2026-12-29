package com.airenissay.gesture.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.airenissay.gesture.R
import com.airenissay.gesture.domain.model.AppLanguage
import com.airenissay.gesture.domain.model.CameraSettings
import com.airenissay.gesture.domain.model.GestureProfile
import com.airenissay.gesture.domain.model.HandSide
import com.airenissay.gesture.domain.model.ProfileType
import com.airenissay.gesture.domain.model.ResolutionPreset
import com.airenissay.gesture.presentation.components.FuturisticCard
import com.airenissay.gesture.presentation.components.FuturisticTopBar
import com.airenissay.gesture.presentation.components.StatusPill
import com.airenissay.gesture.presentation.theme.CyanAccent
import com.airenissay.gesture.presentation.theme.DeepBlack
import com.airenissay.gesture.presentation.theme.EmeraldSuccess
import com.airenissay.gesture.presentation.theme.PurpleAccent
import com.airenissay.gesture.presentation.theme.PurpleGlow
import com.airenissay.gesture.presentation.theme.RoseError

@Composable
fun CameraSettingsScreen(
    settings: CameraSettings,
    onUpdate: (CameraSettings) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = DeepBlack,
        topBar = {
            FuturisticTopBar(
                title = stringResource(R.string.screen_camera_settings),
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                FuturisticCard {
                    Text(stringResource(R.string.label_selected_hand), fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilterChip(
                            selected = settings.selectedHand == HandSide.RIGHT,
                            onClick = { onUpdate(settings.copy(selectedHand = HandSide.RIGHT)) },
                            label = { Text(stringResource(R.string.hand_right)) }
                        )
                        FilterChip(
                            selected = settings.selectedHand == HandSide.LEFT,
                            onClick = { onUpdate(settings.copy(selectedHand = HandSide.LEFT)) },
                            label = { Text(stringResource(R.string.hand_left)) }
                        )
                    }
                }
            }

            item {
                FuturisticCard {
                    Text(stringResource(R.string.cam_resolution_preset), fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ResolutionPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = settings.resolutionPreset == preset,
                                onClick = { onUpdate(settings.copy(resolutionPreset = preset)) },
                                label = { Text("${preset.width}x${preset.height}") }
                            )
                        }
                    }
                }
            }

            item {
                FuturisticCard {
                    Text("${stringResource(R.string.cam_target_fps)}: ${settings.targetFps} FPS")
                    Slider(
                        value = settings.targetFps.toFloat(),
                        onValueChange = { onUpdate(settings.copy(targetFps = it.toInt())) },
                        valueRange = 12f..30f
                    )

                    Text("${stringResource(R.string.cam_detection_confidence)}: ${(settings.detectionConfidence * 100).toInt()}%")
                    Slider(
                        value = settings.detectionConfidence,
                        onValueChange = { onUpdate(settings.copy(detectionConfidence = it)) },
                        valueRange = 0.35f..0.9f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.cam_auto_pause))
                        Switch(
                            checked = settings.autoPauseOnHandLost,
                            onCheckedChange = { onUpdate(settings.copy(autoPauseOnHandLost = it)) }
                        )
                    }
                }
            }

            item {
                FuturisticCard(borderColor = CyanAccent.copy(alpha = 0.4f)) {
                    Text(
                        text = stringResource(R.string.cam_privacy_note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyanAccent
                    )
                }
            }
        }
    }
}

@Composable
fun GestureProfilesScreen(
    profiles: List<GestureProfile>,
    activeProfileId: String,
    language: AppLanguage,
    onSelectProfile: (String) -> Unit,
    onCreateProfile: (String, String) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onBack: () -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = DeepBlack,
        topBar = {
            FuturisticTopBar(
                title = stringResource(R.string.screen_gesture_profiles),
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = PurpleAccent
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.action_add_profile))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(profiles, key = { it.id }) { profile ->
                val isActive = profile.id == activeProfileId
                FuturisticCard(
                    borderColor = if (isActive) PurpleGlow else com.airenissay.gesture.presentation.theme.BorderPurple,
                    onClick = { onSelectProfile(profile.id) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (language == AppLanguage.ARABIC) profile.nameAr else profile.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            StatusPill(label = profile.type.name, color = CyanAccent)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isActive) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldSuccess
                                )
                            }
                            if (profile.type == ProfileType.CUSTOM && profile.id != "profile_custom") {
                                IconButton(onClick = { onDeleteProfile(profile.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = RoseError)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var nameEn by remember { mutableStateOf("") }
        var nameAr by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(stringResource(R.string.action_add_profile)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameEn,
                        onValueChange = { nameEn = it },
                        label = { Text(stringResource(R.string.field_profile_name_en)) }
                    )
                    OutlinedTextField(
                        value = nameAr,
                        onValueChange = { nameAr = it },
                        label = { Text(stringResource(R.string.field_profile_name_ar)) }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onCreateProfile(nameEn, nameAr)
                    showCreateDialog = false
                }) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
