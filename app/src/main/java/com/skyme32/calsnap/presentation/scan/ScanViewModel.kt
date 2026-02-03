package com.skyme32.calsnap.presentation.scan

import android.net.Uri
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skyme32.calsnap.domain.model.OcrSession
import com.skyme32.calsnap.domain.usecase.ScanScheduleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val scanUseCase: ScanScheduleUseCase
) : ViewModel() {

    private val _scanState = MutableStateFlow<ScanState>(ScanState.Idle)
    val scanState: StateFlow<ScanState> = _scanState

    private val _sessions = mutableStateListOf<OcrSession>()
    val sessions: List<OcrSession> = _sessions

    fun scanImage(uri: Uri) {
        viewModelScope.launch {
            _scanState.value = ScanState.Loading
            try {
                val sessions = scanUseCase.executeScan(uri)
                _scanState.value = ScanState.Success(sessions)
            } catch (e: Exception) {
                _scanState.value = ScanState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun addAllSessions(newSessions: List<OcrSession>, replace: Boolean = false) {
        if (replace) { _sessions.clear() }
        _sessions.addAll(newSessions)
    }
}