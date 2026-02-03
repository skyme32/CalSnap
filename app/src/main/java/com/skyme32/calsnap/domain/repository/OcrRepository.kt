package com.skyme32.calsnap.domain.repository

import android.net.Uri

interface OcrRepository {
    suspend fun extractText(imageUri: Uri): String
}