package com.skyme32.calsnap.domain.model

data class CalendarForm(
    val id: Long,
    val title: String,
    val description: String,
    val colorKey: String? = null,
    val hasVoucher: Boolean = false
)