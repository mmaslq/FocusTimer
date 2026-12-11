package com.example.focustimer.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.focustimer.MainActivity
import com.example.focustimer.data.SessionReportManager
import com.example.focustimer.data.TimerRepository

class TimerForegroundService : Service() {


    private enum class RequestCode(val id: Int) {
        STOP_TIMER(0),
        OPEN_APP(1),
        OPEN_REPORT(2)
    }

    companion object {
        private const val ACTION_STOP = "com.example.focustimer.ACTION_STOP"
    }

    private var secondsElapsed = 0
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var notificationHelper: TimerNotificationHelper
    private lateinit var reportManager: SessionReportManager
    private val dndModeReceiver = TimerBroadcastReceiver()

    private val timerRunnable = object : Runnable {
        override fun run() {
            secondsElapsed++
            TimerRepository.updateSeconds(secondsElapsed)
            notificationHelper.update(secondsElapsed)
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        reportManager = SessionReportManager(this)
        notificationHelper = TimerNotificationHelper(
            this,
            createContentPendingIntent(),
            createStopPendingIntent()
        )

        ContextCompat.registerReceiver(
            this,
            dndModeReceiver,
            IntentFilter(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED),
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    private fun createContentPendingIntent(): PendingIntent{
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            this,
            RequestCode.OPEN_APP.id,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createStopPendingIntent(): PendingIntent{
        val stopIntent = Intent(this, TimerForegroundService::class.java).apply {
            action = ACTION_STOP
        }
        return PendingIntent.getService(
            this,
            RequestCode.STOP_TIMER.id,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createOpenReportPendingIntent(reportUri: Uri): PendingIntent {
        val viewReportIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(reportUri, "text/plain")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return PendingIntent.getActivity(
            this,
            RequestCode.OPEN_REPORT.id,
            viewReportIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP){
            stopSelf()
            return START_NOT_STICKY
        }

        notificationHelper.setDoNotDisturb(true)

        secondsElapsed = 0
        TimerRepository.updateSeconds(0)

        val foregroundServiceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }

        ServiceCompat.startForeground(
            this,
            TimerNotificationHelper.NOTIFICATION_ID,
            notificationHelper.build(0),
            foregroundServiceType
        )

        handler.removeCallbacks(timerRunnable)
        handler.postDelayed(timerRunnable, 1000L)

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        unregisterReceiver(dndModeReceiver)
        notificationHelper.setDoNotDisturb(false)
        handler.removeCallbacks(timerRunnable)

        val reportUri = reportManager.createReportUri(secondsElapsed)
        notificationHelper.showSessionSummaryNotification(
            secondsElapsed,
            createOpenReportPendingIntent(reportUri)
        )
        TimerRepository.reset()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}