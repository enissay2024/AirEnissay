package com.airenissay.gesture.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.airenissay.gesture.presentation.MainViewModel
import com.airenissay.gesture.presentation.screens.AboutScreen
import com.airenissay.gesture.presentation.screens.AppShortcutsScreen
import com.airenissay.gesture.presentation.screens.CalibrationScreen
import com.airenissay.gesture.presentation.screens.CameraSettingsScreen
import com.airenissay.gesture.presentation.screens.CursorSettingsScreen
import com.airenissay.gesture.presentation.screens.DashboardScreen
import com.airenissay.gesture.presentation.screens.GestureEditorScreen
import com.airenissay.gesture.presentation.screens.GestureManagerScreen
import com.airenissay.gesture.presentation.screens.GestureProfilesScreen
import com.airenissay.gesture.presentation.screens.HelpScreen
import com.airenissay.gesture.presentation.screens.LanguageSettingsScreen
import com.airenissay.gesture.presentation.screens.OnboardingScreen
import com.airenissay.gesture.presentation.screens.PermissionsCenterScreen
import com.airenissay.gesture.presentation.screens.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val DASHBOARD = "dashboard"
    const val GESTURE_MANAGER = "gesture_manager"
    const val GESTURE_EDITOR = "gesture_editor/{ruleId}"
    const val CURSOR_SETTINGS = "cursor_settings"
    const val CALIBRATION = "calibration"
    const val CAMERA_SETTINGS = "camera_settings"
    const val PROFILES = "profiles"
    const val APP_SHORTCUTS = "app_shortcuts"
    const val LANGUAGE = "language"
    const val PERMISSIONS = "permissions"
    const val HELP = "help"
    const val ABOUT = "about"

    fun gestureEditor(ruleId: String = "new") = "gesture_editor/$ruleId"
}

@Composable
fun AirEnissayNavGraph(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val language by viewModel.language.collectAsState()
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()
    val profiles by viewModel.profiles.collectAsState()
    val activeProfileId by viewModel.activeProfileId.collectAsState()
    val activeRules by viewModel.activeRules.collectAsState()
    val conflicts by viewModel.conflicts.collectAsState()
    val cursorSettings by viewModel.cursorSettings.collectAsState()
    val calibrationSettings by viewModel.calibrationSettings.collectAsState()
    val cameraSettings by viewModel.cameraSettings.collectAsState()
    val appShortcuts by viewModel.appShortcuts.collectAsState()
    val runtimeState by viewModel.runtimeState.collectAsState()
    val permissions by viewModel.permissions.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()

    val activeProfile = profiles.firstOrNull { it.id == activeProfileId }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onboardingCompleted = onboardingCompleted,
                onNavigateToOnboarding = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToDashboard = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onFinish = {
                    viewModel.completeOnboarding()
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                runtimeState = runtimeState,
                cameraSettings = cameraSettings,
                activeProfile = activeProfile,
                permissions = permissions,
                language = language,
                onStartControl = {
                    viewModel.refreshPermissions(context)
                    if (!permissions.cameraGranted || !permissions.overlayGranted) {
                        navController.navigate(Routes.PERMISSIONS)
                    } else {
                        viewModel.startControl(context)
                    }
                },
                onStopControl = { viewModel.stopControl(context) },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Routes.GESTURE_MANAGER) {
            GestureManagerScreen(
                rules = activeRules,
                conflicts = conflicts,
                runtimeState = runtimeState,
                language = language,
                onBack = { navController.popBackStack() },
                onAddGesture = { navController.navigate(Routes.gestureEditor("new")) },
                onEditGesture = { id -> navController.navigate(Routes.gestureEditor(id)) },
                onDuplicateGesture = { viewModel.duplicateRule(it) },
                onDeleteGesture = { viewModel.deleteRule(it) },
                onToggleEnabled = { rule, enabled -> viewModel.toggleRuleEnabled(rule, enabled) }
            )
        }

        composable(
            route = Routes.GESTURE_EDITOR,
            arguments = listOf(navArgument("ruleId") { type = NavType.StringType })
        ) { entry ->
            val ruleId = entry.arguments?.getString("ruleId")
            GestureEditorScreen(
                ruleId = ruleId,
                activeProfileId = activeProfileId,
                installedApps = installedApps,
                onLoadRule = { viewModel.getRuleById(it) },
                onLoadInstalledApps = { viewModel.loadInstalledApps(context) },
                onSave = { viewModel.saveRule(it) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CURSOR_SETTINGS) {
            CursorSettingsScreen(
                settings = cursorSettings,
                onUpdate = { viewModel.updateCursorSettings(it) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CALIBRATION) {
            CalibrationScreen(
                calibration = calibrationSettings,
                runtimeState = runtimeState,
                onUpdate = { viewModel.updateCalibrationSettings(it) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CAMERA_SETTINGS) {
            CameraSettingsScreen(
                settings = cameraSettings,
                onUpdate = { viewModel.updateCameraSettings(it) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PROFILES) {
            GestureProfilesScreen(
                profiles = profiles,
                activeProfileId = activeProfileId,
                language = language,
                onSelectProfile = { viewModel.setActiveProfile(it) },
                onCreateProfile = { en, ar -> viewModel.createCustomProfile(en, ar) },
                onDeleteProfile = { viewModel.deleteProfile(it) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.APP_SHORTCUTS) {
            AppShortcutsScreen(
                shortcuts = appShortcuts,
                installedApps = installedApps,
                onLoadInstalledApps = { viewModel.loadInstalledApps(context) },
                onAddShortcut = { label, pkg, appName -> viewModel.saveAppShortcut(label, pkg, appName) },
                onDeleteShortcut = { viewModel.deleteAppShortcut(it) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.LANGUAGE) {
            LanguageSettingsScreen(
                currentLanguage = language,
                onSelectLanguage = { viewModel.setLanguage(it) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PERMISSIONS) {
            PermissionsCenterScreen(
                permissions = permissions,
                onRefresh = { viewModel.refreshPermissions(context) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HELP) {
            HelpScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}
