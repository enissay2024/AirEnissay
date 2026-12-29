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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.airenissay.gesture.domain.model.AppShortcut
import com.airenissay.gesture.presentation.InstalledAppInfo
import com.airenissay.gesture.presentation.components.FuturisticCard
import com.airenissay.gesture.presentation.components.FuturisticTopBar
import com.airenissay.gesture.presentation.theme.BorderPurple
import com.airenissay.gesture.presentation.theme.DeepBlack
import com.airenissay.gesture.presentation.theme.EmeraldSuccess
import com.airenissay.gesture.presentation.theme.PurpleAccent
import com.airenissay.gesture.presentation.theme.PurpleGlow
import com.airenissay.gesture.presentation.theme.RoseError

@Composable
fun AppShortcutsScreen(
    shortcuts: List<AppShortcut>,
    installedApps: List<InstalledAppInfo>,
    onLoadInstalledApps: () -> Unit,
    onAddShortcut: (String, String, String) -> Unit,
    onDeleteShortcut: (String) -> Unit,
    onBack: () -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onLoadInstalledApps()
    }

    Scaffold(
        containerColor = DeepBlack,
        topBar = {
            FuturisticTopBar(
                title = stringResource(R.string.screen_app_shortcuts),
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showPicker = true },
                containerColor = PurpleAccent
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.action_add_shortcut))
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
            if (shortcuts.isEmpty()) {
                item {
                    FuturisticCard {
                        Text(
                            text = stringResource(R.string.shortcuts_empty_hint),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
            items(shortcuts, key = { it.id }) { shortcut ->
                FuturisticCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(shortcut.label, fontWeight = FontWeight.Bold)
                            Text(shortcut.packageName, style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(onClick = { onDeleteShortcut(shortcut.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = RoseError)
                        }
                    }
                }
            }
        }
    }

    if (showPicker) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text(stringResource(R.string.action_select_app)) },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp)) {
                    items(installedApps) { app ->
                        TextButton(
                            onClick = {
                                onAddShortcut(app.appName, app.packageName, app.appName)
                                showPicker = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${app.appName} (${app.packageName})")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
fun LanguageSettingsScreen(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = DeepBlack,
        topBar = {
            FuturisticTopBar(
                title = stringResource(R.string.screen_language_settings),
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LanguageOptionCard(
                title = "English (LTR)",
                subtitle = "Left-to-Right layout",
                selected = currentLanguage == AppLanguage.ENGLISH,
                onClick = { onSelectLanguage(AppLanguage.ENGLISH) }
            )
            LanguageOptionCard(
                title = "العربية (RTL)",
                subtitle = "اتجاه من اليمين إلى اليسار",
                selected = currentLanguage == AppLanguage.ARABIC,
                onClick = { onSelectLanguage(AppLanguage.ARABIC) }
            )
        }
    }
}

@Composable
private fun LanguageOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FuturisticCard(
        borderColor = if (selected) PurpleGlow else BorderPurple,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            }
            if (selected) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
            }
        }
    }
}
