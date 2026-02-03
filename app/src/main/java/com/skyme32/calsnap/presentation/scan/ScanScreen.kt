package com.skyme32.calsnap.presentation.scan

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.skyme32.calsnap.R
import com.skyme32.calsnap.presentation.components.SessionCard

@Composable
fun ScanScreen(viewmodel: ScanViewModel) {
    val scanState by viewmodel.scanState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp, 8.dp)
    ) {
        when (val state = scanState) {
            is ScanState.Idle -> Text(stringResource(R.string.select_an_image))
            is ScanState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            is ScanState.Success -> {
                viewmodel.addAllSessions(state.sessions, replace = true)
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.sessions) { session ->
                        SessionCard(session = session)
                    }
                }
            }

            is ScanState.Error -> Text("Error: ${state.message}")
        }
    }
}