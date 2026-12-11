package com.example.focustimer.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.focustimer.data.TimerRepository
import com.example.focustimer.util.formatAsTimer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn


data class FocusTimerUiState(
    val formattedTime: String = "00:00",
    val isRunning: Boolean = false,
    val coverUri: Uri? = null
)

class FocusTimerViewModel(app: Application): AndroidViewModel(app) {

    private val _coverUri = MutableStateFlow<Uri?>(null)
    val uiState = combine(
        TimerRepository.state,
        _coverUri
    ) { repoState, coverUri ->

        FocusTimerUiState(
            formattedTime = repoState.elapsedSeconds.formatAsTimer(),
            isRunning = repoState.isRunning,
            coverUri = coverUri
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FocusTimerUiState()
    )

    fun setCoverUri(uri: Uri?){
        _coverUri.value = uri
    }

}