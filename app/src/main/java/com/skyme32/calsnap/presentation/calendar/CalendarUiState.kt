package com.skyme32.calsnap.presentation.calendar

import com.skyme32.calsnap.domain.model.CalendarColor
import com.skyme32.calsnap.domain.model.OcrSession
import com.skyme32.calsnap.domain.model.UserCalendar

data class CalendarUiState(
    val sessions: List<OcrSession> = emptyList(),
    val availableCalendars: List<UserCalendar> = emptyList(),
    val selectedCalendar: UserCalendar? = null,

    val title: String = "",
    val description: String = "",

    val availableColors: List<CalendarColor> = emptyList(),
    val selectedColor: CalendarColor? = null,

    val hasVoucher: Boolean = false,
    val voucherStartIndex: String = "0",

    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed class CalendarUiEvent {
    data class ShowMessage(val message: String) : CalendarUiEvent()
}