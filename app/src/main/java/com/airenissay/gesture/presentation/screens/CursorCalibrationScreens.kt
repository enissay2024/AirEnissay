package com.airenissay.gesture.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.airenissay.gesture.R
import com.airenissay.gesture.domain.model.CalibrationSettings
import com.airenissay.gesture.domain.model.CursorSettings
import com.airenissay.gesture.domain.model.CursorShape
import com.airenissay.gesture.domain.model.TrackingRuntimeState
import com.airenissay.gesture.presentation.components.FuturisticCard
import com.airenissay.gesture.presentation.components.FuturisticTopBar
import com.airenissay.gesture.presentation.theme.CyanAccent
import com.airenissay.gesture.presentation.theme.DarkPurpleSurface
import com.airenissay.gesture.presentation.theme.DeepBlack
import com.airenissay.gesture.presentation.theme.PurpleAccent
import com.airenissay.gesture.presentation.theme.PurpleGlow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CursorSettingsScreen(
    settings: CursorSettings,
    onUpdate: (CursorSettings) -> Unit,
    onBack: () -> Unit
) {
    val palette = listOf(0xFFC77DFFL, 0xFF9D4EDDL, 0xFF22D3EEL, 0xFF10B981L, 0xFFF43F5EL, 0xFFFFFFFFL)

    Scaffold(
        containerColor = DeepBlack,
        topBar = {
            FuturisticTopBar(
                title = stringResource(R.string.screen_cursor_settings),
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
            // Live Cursor Preview
            item {
                FuturisticCard {
                    Text(stringResource(R.string.cursor_preview), fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(DarkPurpleSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(90.dp)) {
                            val c = Offset(size.width / 2f, size.height / 2f)
                            val r = (settings.sizeDp.dp.toPx()) / 2f
                            val col = Color(settings.colorHex).copy(alpha = settings.opacity)
                            when (settings.shape) {
                                CursorShape.CIRCLE -> {
                                    drawCircle(col, radius = r * 0.7f, center = c)
                                }
                                CursorShape.RING -> {
                                    drawCircle(col, radius = r * 0.75f, center = c, style = Stroke(width = 6f))
                                    drawCircle(col.copy(alpha = settings.opacity * 0.4f), radius = r * 0.3f, center = c)
                                }
                                CursorShape.POINTER -> {
                                    val p = Path().apply {
                                        moveTo(c.x - r * 0.35f, c.y - r * 0.55f)
                                        lineTo(c.x + r * 0.55f, c.y + r * 0.1f)
                                        lineTo(c.x + r * 0.05f, c.y + r * 0.15f)
                                        lineTo(c.x - r * 0.15f, c.y + r * 0.65f)
                                        close()
                                    }
                                    drawPath(p, col)
                                }
                                CursorShape.CROSSHAIR -> {
                                    val arm = r * 0.85f
                                    drawLine(col, Offset(c.x - arm, c.y), Offset(c.x + arm, c.y), strokeWidth = 5f)
                                    drawLine(col, Offset(c.x, c.y - arm), Offset(c.x, c.y + arm), strokeWidth = 5f)
                                }
                                CursorShape.DIAMOND -> {
                                    val d = r * 0.75f
                                    val p = Path().apply {
                                        moveTo(c.x, c.y - d)
                                        lineTo(c.x + d, c.y)
                                        lineTo(c.x, c.y + d)
                                        lineTo(c.x - d, c.y)
                                        close()
                                    }
                                    drawPath(p, col)
                                }
                            }
                        }
                    }
                }
            }

            // Shape & Color
            item {
                FuturisticCard {
                    Text(stringResource(R.string.cursor_shape), fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CursorShape.entries.forEach { shape ->
                            FilterChip(
                                selected = settings.shape == shape,
                                onClick = { onUpdate(settings.copy(shape = shape)) },
                                label = { Text(shape.name) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(stringResource(R.string.cursor_color), fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        palette.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (settings.colorHex == hex) 3.dp else 1.dp,
                                        color = if (settings.colorHex == hex) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { onUpdate(settings.copy(colorHex = hex)) }
                            )
                        }
                    }
                }
            }

            // Sliders
            item {
                FuturisticCard {
                    Text("${stringResource(R.string.cursor_size)}: ${settings.sizeDp.toInt()} dp")
                    Slider(
                        value = settings.sizeDp,
                        onValueChange = { onUpdate(settings.copy(sizeDp = it)) },
                        valueRange = 16f..56f
                    )

                    Text("${stringResource(R.string.cursor_opacity)}: ${(settings.opacity * 100).toInt()}%")
                    Slider(
                        value = settings.opacity,
                        onValueChange = { onUpdate(settings.copy(opacity = it)) },
                        valueRange = 0.25f..1f
                    )

                    Text("${stringResource(R.string.field_sensitivity)}: ${"%.2f".format(settings.sensitivity)}x")
                    Slider(
                        value = settings.sensitivity,
                        onValueChange = { onUpdate(settings.copy(sensitivity = it)) },
                        valueRange = 0.6f..2.5f
                    )

                    Text("${stringResource(R.string.cursor_speed)}: ${"%.2f".format(settings.speed)}x")
                    Slider(
                        value = settings.speed,
                        onValueChange = { onUpdate(settings.copy(speed = it)) },
                        valueRange = 0.6f..2.5f
                    )

                    Text("${stringResource(R.string.cursor_smoothing)}: ${(settings.smoothing * 100).toInt()}%")
                    Slider(
                        value = settings.smoothing,
                        onValueChange = { onUpdate(settings.copy(smoothing = it)) },
                        valueRange = 0.1f..0.9f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.cursor_click_animation))
                        Switch(
                            checked = settings.clickAnimationEnabled,
                            onCheckedChange = { onUpdate(settings.copy(clickAnimationEnabled = it)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalibrationScreen(
    calibration: CalibrationSettings,
    runtimeState: TrackingRuntimeState,
    onUpdate: (CalibrationSettings) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = DeepBlack,
        topBar = {
            FuturisticTopBar(
                title = stringResource(R.string.screen_calibration),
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
                    Text(stringResource(R.string.calibration_zone_preview), fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(DarkPurpleSurface)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val left = calibration.minX * size.width
                            val top = calibration.minY * size.height
                            val right = calibration.maxX * size.width
                            val bottom = calibration.maxY * size.height
                            drawRect(
                                color = PurpleGlow.copy(alpha = 0.2f),
                                topLeft = Offset(left, top),
                                size = Size((right - left).coerceAtLeast(10f), (bottom - top).coerceAtLeast(10f))
                            )
                            drawRect(
                                color = PurpleGlow,
                                topLeft = Offset(left, top),
                                size = Size((right - left).coerceAtLeast(10f), (bottom - top).coerceAtLeast(10f)),
                                style = Stroke(width = 3f)
                            )
                            if (runtimeState.isHandDetected) {
                                drawCircle(
                                    color = CyanAccent,
                                    radius = 12f,
                                    center = Offset(
                                        runtimeState.cursorXNormalized * size.width,
                                        runtimeState.cursorYNormalized * size.height
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item {
                FuturisticCard {
                    Text("${stringResource(R.string.cal_min_x)}: ${(calibration.minX * 100).toInt()}%")
                    Slider(
                        value = calibration.minX,
                        onValueChange = { onUpdate(calibration.copy(minX = it.coerceAtMost(calibration.maxX - 0.15f))) },
                        valueRange = 0f..0.45f
                    )

                    Text("${stringResource(R.string.cal_max_x)}: ${(calibration.maxX * 100).toInt()}%")
                    Slider(
                        value = calibration.maxX,
                        onValueChange = { onUpdate(calibration.copy(maxX = it.coerceAtLeast(calibration.minX + 0.15f))) },
                        valueRange = 0.55f..1f
                    )

                    Text("${stringResource(R.string.cal_min_y)}: ${(calibration.minY * 100).toInt()}%")
                    Slider(
                        value = calibration.minY,
                        onValueChange = { onUpdate(calibration.copy(minY = it.coerceAtMost(calibration.maxY - 0.15f))) },
                        valueRange = 0f..0.45f
                    )

                    Text("${stringResource(R.string.cal_max_y)}: ${(calibration.maxY * 100).toInt()}%")
                    Slider(
                        value = calibration.maxY,
                        onValueChange = { onUpdate(calibration.copy(maxY = it.coerceAtLeast(calibration.minY + 0.15f))) },
                        valueRange = 0.55f..1f
                    )

                    Text("${stringResource(R.string.cal_dead_zone)}: ${"%.3f".format(calibration.deadZone)}")
                    Slider(
                        value = calibration.deadZone,
                        onValueChange = { onUpdate(calibration.copy(deadZone = it)) },
                        valueRange = 0.001f..0.03f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.cal_mirror_horizontal))
                        Switch(
                            checked = calibration.mirrorHorizontal,
                            onCheckedChange = { onUpdate(calibration.copy(mirrorHorizontal = it)) }
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { onUpdate(CalibrationSettings()) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.action_reset_defaults))
                }
            }
        }
    }
}
