package com.example.focustimer.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.focustimer.R
import com.example.focustimer.util.formatAsTimer

class TimerNotificationHelper(
    private val context: Context,
    private val contentPendingIntent: PendingIntent,
    private val stopPendingIntent: PendingIntent,
) {

    companion object{
        const val CHANNEL_ID = "focus_timer_channel"
        const val NOTIFICATION_ID = 101
    }

    private val notificationManager = context.getSystemService(NotificationManager::class.java)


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
}