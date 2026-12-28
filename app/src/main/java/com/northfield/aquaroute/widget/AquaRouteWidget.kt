package com.northfield.aquaroute.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.aquaroute.MainActivity
import com.northfield.aquaroute.R
import com.northfield.aquaroute.data.AquaRouteRepository
import com.northfield.aquaroute.data.local.AquaRouteDatabase
import com.northfield.aquaroute.data.local.PoolStopEntity
import com.northfield.aquaroute.domain.RecapFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AquaRouteWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val stops = withContext(Dispatchers.IO) {
            AquaRouteDatabase.getInstance(context).aquaRouteDao().getAllStops()
        }
        val remaining = stops.count { !it.isCompletedToday }
        val total = stops.size
        val nextStop = stops.firstOrNull { !it.isCompletedToday }

        provideContent {
            GlanceTheme {
                WidgetContent(
                    context = context,
                    remaining = remaining,
                    total = total,
                    nextStop = nextStop,
                )
            }
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context.applicationContext)
                val ids = manager.getGlanceIds(AquaRouteWidget::class.java)
                ids.forEach { glanceId ->
                    AquaRouteWidget().update(context.applicationContext, glanceId)
                }
            }
        }
    }
}

@Composable
private fun WidgetContent(
    context: Context,
    remaining: Int,
    total: Int,
    nextStop: PoolStopEntity?,
) {
    val openIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.surface)
            .cornerRadius(20.dp)
            .padding(14.dp)
            .clickable(actionStartActivity(openIntent)),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.app_name),
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Box(
                modifier = GlanceModifier
                    .background(GlanceTheme.colors.primaryContainer)
                    .cornerRadius(12.dp)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = context.getString(R.string.widget_remaining_format, remaining, total),
                    style = TextStyle(
                        color = GlanceTheme.colors.onPrimaryContainer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        if (nextStop != null) {
            Text(
                text = nextStop.poolName,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Spacer(modifier = GlanceModifier.height(2.dp))
            Text(
                text = context.getString(
                    R.string.widget_next_meta_format,
                    nextStop.gateCode.ifBlank { "--" },
                    RecapFormatter.formatLsi(nextStop.lastLsi),
                ),
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 12.sp,
                ),
                maxLines = 1,
            )
            Spacer(modifier = GlanceModifier.height(10.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Box(
                    modifier = GlanceModifier
                        .background(GlanceTheme.colors.primary)
                        .cornerRadius(14.dp)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .clickable(actionRunCallback<CompleteNextStopAction>()),
                ) {
                    Text(
                        text = context.getString(R.string.widget_action_mark_done),
                        style = TextStyle(
                            color = GlanceTheme.colors.onPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                Spacer(modifier = GlanceModifier.width(8.dp))
                Box(
                    modifier = GlanceModifier
                        .background(GlanceTheme.colors.secondaryContainer)
                        .cornerRadius(14.dp)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .clickable(actionStartActivity(openIntent)),
                ) {
                    Text(
                        text = context.getString(R.string.widget_action_quick_log),
                        style = TextStyle(
                            color = GlanceTheme.colors.onSecondaryContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }
        } else {
            Text(
                text = context.getString(R.string.widget_all_done),
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }
    }
}

class CompleteNextStopAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val repo = AquaRouteRepository(context.applicationContext)
        repo.markNextIncompleteStopComplete()
        AquaRouteWidget.refreshAll(context.applicationContext)
    }
}

class AquaRouteWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AquaRouteWidget()
}
