package com.airenissay.gesture.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.airenissay.gesture.R
import com.airenissay.gesture.domain.model.AndroidAction
import com.airenissay.gesture.domain.model.AppLanguage
import com.airenissay.gesture.domain.model.FingerType
import com.airenissay.gesture.domain.model.GestureConflict
import com.airenissay.gesture.domain.model.GestureRule
import com.airenissay.gesture.domain.model.GestureTriggerType
import com.airenissay.gesture.domain.model.MovementDirection
import com.airenissay.gesture.domain.model.TrackingRuntimeState
import com.airenissay.gesture.presentation.InstalledAppInfo
import com.airenissay.gesture.presentation.components.FuturisticCard
import com.airenissay.gesture.presentation.components.FuturisticTopBar
import com.airenissay.gesture.presentation.components.StatusPill
import com.airenissay.gesture.presentation.theme.AmberWarning
import com.airenissay.gesture.presentation.theme.CyanAccent
import com.airenissay.gesture.presentation.theme.DeepBlack
import com.airenissay.gesture.presentation.theme.EmeraldSuccess
import com.airenissay.gesture.presentation.theme.PurpleAccent
import com.airenissay.gesture.presentation.theme.PurpleGlow
import com.airenissay.gesture.presentation.theme.RoseError
import com.airenissay.gesture.presentation.theme.TextSecondary
import java.util.UUID

@Composable
fun GestureManagerScreen(
    rules: List<GestureRule>,
    conflicts: List<GestureConflict>,
    runtimeState: TrackingRuntimeState,
    language: AppLanguage,
    onBack: () -> Unit,
    onAddGesture: () -> Unit,
    onEditGesture: (String) -> Unit,
    onDuplicateGesture: (GestureRule) -> Unit,
    onDeleteGesture: (String) -> Unit,
    onToggleEnabled: (GestureRule, Boolean) -> Unit
) {
    Scaffold(
        containerColor = DeepBlack,
        topBar = {
            FuturisticTopBar(
                title = stringResource(R.string.screen_gesture_manager),
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddGesture,
                containerColor = PurpleAccent
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.action_add_gesture))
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
            // Live Gesture Test Banner
            item {
                FuturisticCard(borderColor = CyanAccent.copy(alpha = 0.5f)) {
                    Text(
                        text = stringResource(R.string.gesture_test_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = CyanAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (runtimeState.isServiceRunning) {
                            "${stringResource(R.string.label_last_gesture)}: ${runtimeState.lastDetectedGesture?.name ?: "-"} → ${runtimeState.lastExecutedAction?.name ?: "-"}"
                        } else {
                            stringResource(R.string.gesture_test_inactive_hint)
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Conflict Warnings
            if (conflicts.isNotEmpty()) {
                item {
                    FuturisticCard(borderColor = AmberWarning) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = AmberWarning)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.gesture_conflicts_detected, conflicts.size),
                                color = AmberWarning,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        conflicts.forEach { conflict ->
                            Text(
                                text = "• ${conflict.ruleAName} ↔ ${conflict.ruleBName} (${conflict.reason.name})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AmberWarning
                            )
                        }
                    }
                }
            }

            items(rules, key = { it.id }) { rule ->
                FuturisticCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (language == AppLanguage.ARABIC) rule.nameAr else rule.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusPill(label = rule.triggerType.name, color = PurpleGlow)
                                StatusPill(label = rule.action.name, color = EmeraldSuccess)
                            }
                        }
                        Switch(
                            checked = rule.isEnabled,
                            onCheckedChange = { onToggleEnabled(rule, it) }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = { onEditGesture(rule.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.action_edit), tint = CyanAccent)
                        }
                        IconButton(onClick = { onDuplicateGesture(rule) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = stringResource(R.string.action_duplicate), tint = PurpleGlow)
                        }
                        IconButton(onClick = { onDeleteGesture(rule.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.action_delete), tint = RoseError)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GestureEditorScreen(
    ruleId: String?,
    activeProfileId: String,
    installedApps: List<InstalledAppInfo>,
    onLoadRule: suspend (String) -> GestureRule?,
    onLoadInstalledApps: () -> Unit,
    onSave: (GestureRule) -> Unit,
    onBack: () -> Unit
) {
    var existingRule by remember { mutableStateOf<GestureRule?>(null) }
    var name by remember { mutableStateOf("") }
    var nameAr by remember { mutableStateOf("") }
    var triggerType by remember { mutableStateOf(GestureTriggerType.PINCH_THUMB_INDEX) }
    var fingers by remember { mutableStateOf(setOf<FingerType>()) }
    var direction by remember { mutableStateOf(MovementDirection.NONE) }
    var sequenceSteps by remember { mutableStateOf(listOf<GestureTriggerType>()) }
    var durationMs by remember { mutableLongStateOf(180L) }
    var sensitivity by remember { mutableFloatStateOf(0.7f) }
    var action by remember { mutableStateOf(AndroidAction.LEFT_CLICK) }
    var targetPackage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(ruleId) {
        onLoadInstalledApps()
        if (!ruleId.isNullOrBlank() && ruleId != "new") {
            val loaded = onLoadRule(ruleId)
            if (loaded != null) {
                existingRule = loaded
                name = loaded.name
                nameAr = loaded.nameAr
                triggerType = loaded.triggerType
                fingers = loaded.fingerCombination
                direction = loaded.movementDirection
                sequenceSteps = loaded.sequenceSteps
                durationMs = loaded.activationDurationMs
                sensitivity = loaded.sensitivity
                action = loaded.action
                targetPackage = loaded.targetPackageName
            }
        }
    }

    Scaffold(
        containerColor = DeepBlack,
        topBar = {
            FuturisticTopBar(
                title = stringResource(R.string.screen_gesture_editor),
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
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.field_gesture_name_en)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = nameAr,
                    onValueChange = { nameAr = it },
                    label = { Text(stringResource(R.string.field_gesture_name_ar)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Trigger Type Dropdown
            item {
                EnumDropdown(
                    label = stringResource(R.string.field_trigger_type),
                    selected = triggerType,
                    values = GestureTriggerType.entries,
                    onSelect = { triggerType = it }
                )
            }

            // Finger Combination Chips
            item {
                FuturisticCard {
                    Text(stringResource(R.string.field_finger_combination), fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FingerType.entries.forEach { finger ->
                            val selected = finger in fingers
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    fingers = if (selected) fingers - finger else fingers + finger
                                },
                                label = { Text(finger.name) }
                            )
                        }
                    }
                }
            }

            // Movement Direction
            item {
                EnumDropdown(
                    label = stringResource(R.string.field_movement_direction),
                    selected = direction,
                    values = MovementDirection.entries,
                    onSelect = { direction = it }
                )
            }

            // Sequence Builder
            if (triggerType == GestureTriggerType.SEQUENCE) {
                item {
                    FuturisticCard {
                        Text(stringResource(R.string.field_sequence_steps), fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (sequenceSteps.isEmpty()) "-" else sequenceSteps.joinToString(" → ") { it.name },
                            color = CyanAccent
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                GestureTriggerType.PINCH_THUMB_INDEX,
                                GestureTriggerType.PINCH_THUMB_MIDDLE,
                                GestureTriggerType.OPEN_PALM,
                                GestureTriggerType.CLOSED_FIST,
                                GestureTriggerType.THUMB_UP
                            ).forEach { step ->
                                FilterChip(
                                    selected = false,
                                    onClick = { sequenceSteps = sequenceSteps + step },
                                    label = { Text("+ ${step.name}") }
                                )
                            }
                        }
                        if (sequenceSteps.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = { sequenceSteps = emptyList() },
                                colors = ButtonDefaults.buttonColors(containerColor = RoseError)
                            ) {
                                Text(stringResource(R.string.action_clear_sequence))
                            }
                        }
                    }
                }
            }

            // Activation Duration & Sensitivity
            item {
                FuturisticCard {
                    Text("${stringResource(R.string.field_activation_duration)}: ${durationMs} ms")
                    Slider(
                        value = durationMs.toFloat(),
                        onValueChange = { durationMs = it.toLong() },
                        valueRange = 50f..1200f
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("${stringResource(R.string.field_sensitivity)}: ${(sensitivity * 100).toInt()}%")
                    Slider(
                        value = sensitivity,
                        onValueChange = { sensitivity = it },
                        valueRange = 0.2f..1.0f
                    )
                }
            }

            // Android Action Dropdown
            item {
                EnumDropdown(
                    label = stringResource(R.string.field_android_action),
                    selected = action,
                    values = AndroidAction.entries,
                    onSelect = { action = it }
                )
            }

            // Target App Selector when LAUNCH_APP
            if (action == AndroidAction.LAUNCH_APP) {
                item {
                    var expanded by remember { mutableStateOf(false) }
                    val selectedAppName = installedApps.firstOrNull { it.packageName == targetPackage }?.appName
                        ?: targetPackage ?: stringResource(R.string.action_select_app)
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedAppName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.field_target_app)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            installedApps.forEach { app ->
                                DropdownMenuItem(
                                    text = { Text("${app.appName} (${app.packageName})") },
                                    onClick = {
                                        targetPackage = app.packageName
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val finalName = name.trim().ifEmpty { "${triggerType.name} → ${action.name}" }
                        val finalNameAr = nameAr.trim().ifEmpty { finalName }
                        val rule = GestureRule(
                            id = existingRule?.id ?: "rule_${UUID.randomUUID()}",
                            profileId = existingRule?.profileId ?: activeProfileId,
                            name = finalName,
                            nameAr = finalNameAr,
                            triggerType = triggerType,
                            fingerCombination = fingers,
                            movementDirection = direction,
                            sequenceSteps = sequenceSteps,
                            activationDurationMs = durationMs,
                            sensitivity = sensitivity,
                            action = action,
                            targetPackageName = if (action == AndroidAction.LAUNCH_APP) targetPackage else null,
                            isEnabled = existingRule?.isEnabled ?: true,
                            isDefault = existingRule?.isDefault ?: false,
                            cooldownMs = existingRule?.cooldownMs ?: 450L
                        )
                        onSave(rule)
                        onBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent)
                ) {
                    Text(stringResource(R.string.action_save), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T : Enum<T>> EnumDropdown(
    label: String,
    selected: T,
    values: List<T>,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selected.name,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            values.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item.name) },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    }
                )
            }
        }
    }
}
