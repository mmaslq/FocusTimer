package com.example.focustimer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.focustimer.R


@Composable
fun FocusTimer(
    uiState: FocusTimerUiState,
    onStartClick: () -> Unit,
    onStopClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = uiState.formattedTime,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.displayLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = onStartClick,
                enabled = !uiState.isRunning,
                modifier = Modifier.width(120.dp)
            ) {
                Text(text = stringResource(R.string.action_start))
            }

            OutlinedButton(
                onClick = onStopClick,
                enabled = uiState.isRunning,
                modifier = Modifier.width(120.dp)
            ) {
                Text(text = stringResource(R.string.action_stop))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FocusTimerPreview() {
    MaterialTheme {
        FocusTimer(
            uiState = FocusTimerUiState(formattedTime = "01:25", isRunning = true),
            onStartClick = {},
            onStopClick = {}
        )
    }
}