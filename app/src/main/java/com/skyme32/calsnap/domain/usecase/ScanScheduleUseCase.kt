package com.skyme32.calsnap.domain.usecase

import android.net.Uri
import com.skyme32.calsnap.domain.model.OcrSession
import com.skyme32.calsnap.domain.parser.ScheduleParser
import com.skyme32.calsnap.domain.repository.OcrRepository

class ScanScheduleUseCase(private val ocrRepository: OcrRepository) {

    suspend fun executeScan(imageUri: Uri): List<OcrSession> {
        val text: String = ocrRepository.extractText(imageUri)
        return ScheduleParser.parse(text);
    }
}