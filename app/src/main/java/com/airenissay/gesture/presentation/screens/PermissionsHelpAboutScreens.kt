package com.airenissay.gesture.presentation.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.airenissay.gesture.BuildConfig
import com.airenissay.gesture.R
import com.airenissay.gesture.core.PermissionHelper
import com.airenissay.gesture.domain.model.PermissionStatusState
import com.airenissay.gesture.presentation.components.AirEnissayLogo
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
fun PermissionsCenterScreen(
    permissions: PermissionStatusState,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onRefresh() }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onRefresh() }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onRefresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = DeepBlack,
        topBar = {
            FuturisticTopBar(
                title = stringResource(R.string.screen_permissions_center),
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PermissionRowCard(
                    title = stringResource(R.string.perm_camera_title),
                    description = stringResource(R.string.perm_camera_desc),
                    granted = permissions.cameraGranted,
                    onRequest = { cameraLauncher.launch(Manifest.permission.CAMERA) }
                )
            }
            item {
                PermissionRowCard(
                    title = stringResource(R.string.perm_overlay_title),
                    description = stringResource(R.string.perm_overlay_desc),
                    granted = permissions.overlayGranted,
                    onRequest = { context.startActivity(PermissionHelper.overlaySettingsIntent(context)) }
                )
            }
            item {
                PermissionRowCard(
                    title = stringResource(R.string.perm_accessibility_title),
                    description = stringResource(R.string.perm_accessibility_desc),
                    granted = permissions.accessibilityEnabled,
                    onRequest = { context.startActivity(PermissionHelper.accessibilitySettingsIntent()) }
                )
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                item {
                    PermissionRowCard(
                        title = stringResource(R.string.perm_notifications_title),
                        description = stringResource(R.string.perm_notifications_desc),
                        granted = permissions.notificationsGranted,
                        onRequest = { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionRowCard(
    title: String,
    description: String,
    granted: Boolean,
    onRequest: () -> Unit
) {
    FuturisticCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            StatusPill(
                label = if (granted) stringResource(R.string.perm_granted) else stringResource(R.string.perm_required),
                color = if (granted) EmeraldSuccess else RoseError
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(description, style = MaterialTheme.typography.bodyMedium)
        if (!granted) {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onRequest,
                colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent)
            ) {
                Text(stringResource(R.string.action_grant))
            }
        }
    }
}

@Composable
fun HelpScreen(onBack: () -> Unit) {
    Scaffold(
        containerColor = DeepBlack,
        topBar = {
            FuturisticTopBar(
                title = stringResource(R.string.screen_help),
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FuturisticCard {
                    Text(stringResource(R.string.help_getting_started_title), fontWeight = FontWeight.Bold, color = PurpleGlow)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(stringResource(R.string.help_getting_started_body), style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                FuturisticCard {
                    Text(stringResource(R.string.help_default_gestures_title), fontWeight = FontWeight.Bold, color = CyanAccent)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(stringResource(R.string.help_default_gestures_body), style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                FuturisticCard {
                    Text(stringResource(R.string.help_privacy_title), fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(stringResource(R.string.help_privacy_body), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        containerColor = DeepBlack,
        topBar = {
            FuturisticTopBar(
                title = stringResource(R.string.screen_about),
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AirEnissayLogo(size = 88.dp)
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = PurpleGlow
            )
            Text(
                text = "v${BuildConfig.VERSION_NAME} • ${BuildConfig.APPLICATION_ID}",
                style = MaterialTheme.typography.bodyMedium
            )
            FuturisticCard {
                Text(
                    text = stringResource(R.string.about_description),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
