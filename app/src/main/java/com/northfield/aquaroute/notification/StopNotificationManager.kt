package com.northfield.aquaroute.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.northfield.aquaroute.MainActivity
import com.northfield.aquaroute.R
import com.northfield.aquaroute.data.AquaRouteRepository
import com.northfield.aquaroute.data.local.PoolStopEntity
import com.northfield.aquaroute.domain.RecapFormatter
import com.northfield.aquaroute.widget.AquaRouteWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object StopNotificationManager {
    private const val CHANNEL_ID = "aquaroute_active_stop"
    private const val NOTIFICATION_ID = 6501
    const val EXTRA_STOP_ID = "extra_stop_id"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun postActiveStopNotification(
        context: Context,
        stop: PoolStopEntity,
    ): Boolean {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPermission || !NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return false
        }
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val completeIntent = Intent(context, MarkStopCompleteReceiver::class.java).apply {
            putExtra(EXTRA_STOP_ID, stop.id)
        }
        val completePending = PendingIntent.getBroadcast(
            context,
            stop.id.hashCode(),
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(stop.poolName)
            .setContentText(
                context.getString(
                    R.string.notification_stop_body_format,
                    stop.gateCode.ifBlank { "--" },
                    RecapFormatter.formatLsi(stop.lastLsi),
                ),
            )
            .setContentIntent(openPending)
            .setOngoing(!stop.isCompletedToday)
            .addAction(
                0,
                context.getString(R.string.notification_action_complete),
                completePending,
            )
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        return true
    }

    fun dismissActiveStopNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }
}

class MarkStopCompleteReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent?,
    ) {
        val stopId = intent?.getStringExtra(StopNotificationManager.EXTRA_STOP_ID) ?: return
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val repo = AquaRouteRepository(context.applicationContext)
                repo.toggleStopComplete(stopId, true)
                StopNotificationManager.dismissActiveStopNotification(context.applicationContext)
                AquaRouteWidget.refreshAll(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
