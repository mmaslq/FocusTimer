package com.example.focustimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.focustimer.ui.FocusTimer
import com.example.focustimer.ui.FocusTimerViewModel
import com.example.focustimer.ui.premission.rememberNotificationPermissionAction
import com.example.focustimer.ui.theme.FocusTimerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: FocusTimerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FocusTimerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val startWithPermission = rememberNotificationPermissionAction(
                        onPermissionChecked = viewModel::onStartClick
                    )

                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                    FocusTimer(
                        uiState = uiState,
                        onStartClick = startWithPermission,
                        onStopClick = viewModel::onStopClick,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}