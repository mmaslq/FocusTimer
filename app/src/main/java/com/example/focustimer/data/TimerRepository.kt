package com.example.focustimer.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TimerState(
    val elapsedSeconds: Int = 0,
    val isRunning: Boolean = false
)

object TimerRepository {
    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    fun updateSeconds(seconds: Int) {
        _state.update { it.copy(elapsedSeconds = seconds, isRunning = true) }
    }

    fun reset() {
        _state.value = TimerState()
    }
}