package com.northfield.aquaroute.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.aquaroute.R
import com.northfield.aquaroute.domain.LsiBand
import com.northfield.aquaroute.domain.LsiResult
import com.northfield.aquaroute.domain.RecapFormatter
import com.northfield.aquaroute.domain.ThemeMode
import com.northfield.aquaroute.ui.theme.BalancedDark
import com.northfield.aquaroute.ui.theme.BalancedLight
import com.northfield.aquaroute.ui.theme.CorrosiveDark
import com.northfield.aquaroute.ui.theme.CorrosiveLight
import com.northfield.aquaroute.ui.theme.ScaleDark
import com.northfield.aquaroute.ui.theme.ScaleLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LsiBalanceArcCanvas(
    lsiResult: LsiResult,
    themeMode: ThemeMode,
    modifier: Modifier = Modifier,
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val corrosiveColor = if (isDark) CorrosiveDark else CorrosiveLight
    val balancedColor = if (isDark) BalancedDark else BalancedLight
    val scaleColor = if (isDark) ScaleDark else ScaleLight
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val needleDotBorder = MaterialTheme.colorScheme.surfaceContainerLowest

    val targetColor = when (lsiResult.band) {
        LsiBand.CORROSIVE -> corrosiveColor
        LsiBand.BALANCED -> balancedColor
        LsiBand.SCALE_FORMING -> scaleColor
    }
    val animatedBandColor by animateColorAsState(
        targetValue = targetColor,
        label = "lsiBandColor",
    )

    // Semicircular arc spans -0.50 (180 deg) to +0.50 (360 deg), clamped softly for extreme inputs
    val normalizedProgress = ((lsiResult.lsi.toFloat().coerceIn(-0.55f, 0.55f) + 0.50f) / 1.00f)
        .coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = normalizedProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "lsiNeedleProgress",
    )

    val haptic = LocalHapticFeedback.current
    var previousBand by remember { mutableStateOf(lsiResult.band) }
    LaunchedEffect(lsiResult.band) {
        if (lsiResult.band != previousBand) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            previousBand = lsiResult.band
        }
    }

    val bandLabel = when (lsiResult.band) {
        LsiBand.CORROSIVE -> stringResource(R.string.lsi_band_corrosive)
        LsiBand.BALANCED -> stringResource(R.string.lsi_band_balanced)
        LsiBand.SCALE_FORMING -> stringResource(R.string.lsi_band_scale)
    }
    val formattedLsi = RecapFormatter.formatLsi(lsiResult.lsi)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "LSI $formattedLsi $bandLabel"
            },
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.lsi_console_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Box(
                    modifier = Modifier
                        .background(
                            color = animatedBandColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = bandLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = animatedBandColor,
                        modifier = Modifier.testTag("txt_lsi_band"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(174.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(166.dp)
                        .testTag("canvas_lsi_arc"),
                ) {
                    val strokePx = 18.dp.toPx()
                    val diameter = minOf(size.width - strokePx * 2f, (size.height - 16.dp.toPx()) * 2f)
                    val topLeft = Offset(
                        x = (size.width - diameter) / 2f,
                        y = size.height - diameter / 2f - 10.dp.toPx(),
                    )
                    val arcSize = Size(diameter, diameter)

                    // Subtle recessed base track
                    drawArc(
                        color = trackColor,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx + 6.dp.toPx(), cap = StrokeCap.Round),
                    )

                    // Smooth gradient sweep: corrosive crimson -> balanced emerald -> scale amber
                    val arcBrush = Brush.horizontalGradient(
                        0.0f to corrosiveColor,
                        0.28f to balancedColor,
                        0.72f to balancedColor,
                        1.0f to scaleColor,
                        startX = topLeft.x,
                        endX = topLeft.x + diameter,
                    )
                    drawArc(
                        brush = arcBrush,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )

                    // Target corridor tick markers at -0.30 (0.20) and +0.30 (0.80)
                    val center = Offset(topLeft.x + diameter / 2f, topLeft.y + diameter / 2f)
                    val radius = diameter / 2f
                    listOf(0.20f, 0.50f, 0.80f).forEach { frac ->
                        val angleRad = (180.0 + frac * 180.0) * (PI / 180.0)
                        val innerR = radius - strokePx * 0.9f
                        val outerR = radius + strokePx * 0.9f
                        drawLine(
                            color = needleDotBorder.copy(alpha = 0.85f),
                            start = Offset(
                                x = center.x + (innerR * cos(angleRad)).toFloat(),
                                y = center.y + (innerR * sin(angleRad)).toFloat(),
                            ),
                            end = Offset(
                                x = center.x + (outerR * cos(angleRad)).toFloat(),
                                y = center.y + (outerR * sin(angleRad)).toFloat(),
                            ),
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    // Active gauge indicator dot & radial needle
                    val needleAngleRad = (180.0 + animatedProgress * 180.0) * (PI / 180.0)
                    val indicatorPoint = Offset(
                        x = center.x + (radius * cos(needleAngleRad)).toFloat(),
                        y = center.y + (radius * sin(needleAngleRad)).toFloat(),
                    )
                    val tailPoint = Offset(
                        x = center.x + ((radius - strokePx * 1.45f) * cos(needleAngleRad)).toFloat(),
                        y = center.y + ((radius - strokePx * 1.45f) * sin(needleAngleRad)).toFloat(),
                    )
                    drawLine(
                        color = animatedBandColor,
                        start = tailPoint,
                        end = indicatorPoint,
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = needleDotBorder,
                        radius = 12.dp.toPx(),
                        center = indicatorPoint,
                    )
                    drawCircle(
                        color = animatedBandColor,
                        radius = 8.dp.toPx(),
                        center = indicatorPoint,
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 12.dp),
                ) {
                    Text(
                        text = formattedLsi,
                        style = MaterialTheme.typography.displaySmall,
                        color = animatedBandColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("txt_lsi_value"),
                    )
                    Text(
                        text = stringResource(R.string.lsi_target_corridor),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "-0.50",
                    style = MaterialTheme.typography.labelSmall,
                    color = corrosiveColor,
                )
                Text(
                    text = stringResource(
                        R.string.lsi_carb_alk_format,
                        lsiResult.carbonateAlkalinityPpm.toInt().toString(),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "+0.50",
                    style = MaterialTheme.typography.labelSmall,
                    color = scaleColor,
                )
            }
        }
    }
}
