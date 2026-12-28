package com.northfield.aquaroute.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.northfield.aquaroute.data.local.WaterLogEntity
import com.northfield.aquaroute.domain.RecapFormatter
import com.northfield.aquaroute.domain.ThemeMode
import com.northfield.aquaroute.ui.theme.BalancedDark
import com.northfield.aquaroute.ui.theme.BalancedLight

@Composable
fun LsiTrendChartCanvas(
    logs: List<WaterLogEntity>,
    themeMode: ThemeMode,
    modifier: Modifier = Modifier,
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val safeBandColor = (if (isDark) BalancedDark else BalancedLight).copy(alpha = 0.16f)
    val lineColor = MaterialTheme.colorScheme.primary
    val pointColor = MaterialTheme.colorScheme.secondary
    val ordered = logs.sortedBy { it.recordedAtEpochMs }.takeLast(12)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "+0.60",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = ordered.lastOrNull()?.let { "Latest ${RecapFormatter.formatLsi(it.lsi)}" } ?: "0.00",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
            ) {
                fun yForLsi(lsi: Double): Float {
                    val clamped = lsi.toFloat().coerceIn(-0.60f, 0.60f)
                    val norm = (0.60f - clamped) / 1.20f
                    return norm * size.height
                }

                // Target safe corridor (-0.30 to +0.30)
                val topSafe = yForLsi(0.30)
                val bottomSafe = yForLsi(-0.30)
                drawRect(
                    color = safeBandColor,
                    topLeft = Offset(0f, topSafe),
                    size = Size(size.width, bottomSafe - topSafe),
                )

                val zeroY = yForLsi(0.0)
                drawLine(
                    color = lineColor.copy(alpha = 0.3f),
                    start = Offset(0f, zeroY),
                    end = Offset(size.width, zeroY),
                    strokeWidth = 1.dp.toPx(),
                )

                if (ordered.isNotEmpty()) {
                    val stepX = if (ordered.size == 1) 0f else size.width / (ordered.size - 1)
                    val path = Path()
                    ordered.forEachIndexed { index, entry ->
                        val x = if (ordered.size == 1) size.width / 2f else index * stepX
                        val y = yForLsi(entry.lsi)
                        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    if (ordered.size > 1) {
                        drawPath(
                            path = path,
                            color = lineColor,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                    ordered.forEachIndexed { index, entry ->
                        val x = if (ordered.size == 1) size.width / 2f else index * stepX
                        val y = yForLsi(entry.lsi)
                        drawCircle(
                            color = pointColor,
                            radius = 5.dp.toPx(),
                            center = Offset(x, y),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "-0.60",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
