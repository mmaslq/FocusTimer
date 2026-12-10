package com.example.focustimer.service

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class TimerBroadcastReceiver: BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent){
        if (intent.action == NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED){
            val notificationManager = context.getSystemService(NotificationManager::class.java)
            if (notificationManager.currentInterruptionFilter == NotificationManager.INTERRUPTION_FILTER_ALL) {
                context.stopService(
                    Intent(context,
                    TimerForegroundService::class.java)
                )
            }
        }
    }
}