package com.airenissay.gesture.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.airenissay.gesture.domain.model.AppLanguage

val DeepBlack = Color(0xFF06050A)
val DarkPurpleSurface = Color(0xFF120D1D)
val DarkPurpleCard = Color(0xFF1B132B)
val DarkPurpleElevated = Color(0xFF261B3D)
val PurpleAccent = Color(0xFF9D4EDD)
val PurpleGlow = Color(0xFFC77DFF)
val PurpleDeep = Color(0xFF5A189A)
val CyanAccent = Color(0xFF22D3EE)
val EmeraldSuccess = Color(0xFF10B981)
val AmberWarning = Color(0xFFF59E0B)
val RoseError = Color(0xFFF43F5E)
val TextPrimary = Color(0xFFF5F3FF)
val TextSecondary = Color(0xFFB4A9D6)
val BorderPurple = Color(0xFF3A285C)

val PrimaryGradient = Brush.linearGradient(
    colors = listOf(PurpleDeep, PurpleAccent, PurpleGlow)
)

val SurfaceGradient = Brush.verticalGradient(
    colors = listOf(DarkPurpleCard, DarkPurpleSurface)
)

private val AirEnissayColorScheme = darkColorScheme(
    primary = PurpleAccent,
    onPrimary = Color.White,
    primaryContainer = PurpleDeep,
    onPrimaryContainer = TextPrimary,
    secondary = PurpleGlow,
    onSecondary = DeepBlack,
    secondaryContainer = DarkPurpleElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = CyanAccent,
    background = DeepBlack,
    onBackground = TextPrimary,
    surface = DarkPurpleSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkPurpleCard,
    onSurfaceVariant = TextSecondary,
    outline = BorderPurple,
    error = RoseError
)

private val AirEnissayTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        color = TextPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        color = TextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        color = TextSecondary
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextPrimary
    )
)

@Composable
fun AirEnissayTheme(
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val layoutDirection = if (language == AppLanguage.ARABIC) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = AirEnissayColorScheme,
            typography = AirEnissayTypography,
            content = content
        )
    }
}
