package com.example.focustimer.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.focustimer.R
import com.example.focustimer.data.SessionReportManager
import com.example.focustimer.util.formatAsTimer

class TimerNotificationHelper(
    private val context: Context,
    private val contentPendingIntent: PendingIntent,
    private val stopPendingIntent: PendingIntent,
) {

    companion object{
        const val CHANNEL_ID = "focus_timer_channel"
        const val NOTIFICATION_ID = 101
        const val SUMMARY_NOTIFICATION_ID = 1002
    }

    private val notificationManager = context.getSystemService(NotificationManager::class.java)
    private val reportManager = SessionReportManager(context)

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.timer_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun build(seconds: Int): Notification{

        val contentText = context.getString(
            R.string.timer_notification_content,
            seconds.formatAsTimer()
        )

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                android.R.drawable.ic_media_pause,
                context.getString(R.string.timer_action_stop),
                stopPendingIntent
            )
            .build()
    }


    fun update(seconds: Int) {
        notificationManager.notify(NOTIFICATION_ID, build(seconds))
    }

    fun setDoNotDisturb(enabled: Boolean) {
        if (!notificationManager.isNotificationPolicyAccessGranted) return

        val filter = if (enabled) {
            NotificationManager.INTERRUPTION_FILTER_PRIORITY
        } else {
            NotificationManager.INTERRUPTION_FILTER_ALL
        }
        notificationManager.setInterruptionFilter(filter)
    }


    fun showSessionSummaryNotification(secondsElapsed: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val formattedDuration = secondsElapsed.formatAsTimer()
        val reportUri = reportManager.createReportUri(formattedDuration)

        val viewReportIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(reportUri, "text/plain")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val openReportPendingIntent = PendingIntent.getActivity(
            context,
            201,
            viewReportIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(context.getString(R.string.notif_summary_title))
            .setContentText(context.getString(R.string.notif_summary_text, formattedDuration))
            .setAutoCancel(true)
            .setContentIntent(openReportPendingIntent)
            .addAction(
                android.R.drawable.ic_menu_view,
                context.getString(R.string.action_open_report),
                openReportPendingIntent
            )
            .build()

        NotificationManagerCompat.from(context).notify(SUMMARY_NOTIFICATION_ID, notification)
    }
}