package com.example.focustimer.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.focustimer.data.TimerRepository
import com.example.focustimer.service.TimerForegroundService
import com.example.focustimer.util.formatAsTimer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn


data class FocusTimerUiState(
    val formattedTime: String = "00:00",
    val isRunning: Boolean = false
)

class FocusTimerViewModel(app: Application): AndroidViewModel(app) {

    val uiState = TimerRepository.state.map { timerState ->

        FocusTimerUiState(
            formattedTime = timerState.elapsedSeconds.formatAsTimer(),
            isRunning = timerState.isRunning
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FocusTimerUiState()
    )


    fun onStartClick(){
        val context = getApplication<Application>()
        val intent = Intent(context, TimerForegroundService::class.java)
        context.startService(intent)
    }


    fun onStopClick(){
        val context = getApplication<Application>()
        val intent = Intent(context, TimerForegroundService::class.java)
        context.stopService(intent)
    }

}