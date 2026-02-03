package com.skyme32.calsnap.presentation.scan

import com.skyme32.calsnap.domain.model.OcrSession

sealed class ScanState {
    object Idle : ScanState()
    object Loading : ScanState()
    data class Success(val sessions: List<OcrSession>) : ScanState()
    data class Error(val message: String) : ScanState()
}