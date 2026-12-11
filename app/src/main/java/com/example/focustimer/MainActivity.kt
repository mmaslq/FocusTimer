package com.example.focustimer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.focustimer.databinding.ActivityMainBinding
import com.example.focustimer.service.TimerForegroundService
import com.example.focustimer.ui.FocusTimerViewModel
import com.example.focustimer.ui.premission.SessionPermissionHelper
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: FocusTimerViewModel by viewModels()

    private val permissionHelper = SessionPermissionHelper(this){
        ContextCompat.startForegroundService(
            this,
            Intent(this, TimerForegroundService::class.java)
        )
    }
    private var currentCoverUri: Uri? = null
    private val pickCoverLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setCoverUri(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnStart.setOnClickListener {
            permissionHelper.checkAndStart()
        }

        binding.btnStop.setOnClickListener {
            stopService(Intent(this, TimerForegroundService::class.java))
        }

        binding.btnPickCover.setOnClickListener {
            pickCoverLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        observeUiState()
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.tvTimer.text = state.formattedTime
                    binding.btnStart.isEnabled = !state.isRunning
                    binding.btnStop.isEnabled = state.isRunning

                    if (state.coverUri != currentCoverUri) {
                        currentCoverUri = state.coverUri
                        binding.ivSessionCover.setImageURI(state.coverUri)
                    }
                }
            }
        }
    }
}