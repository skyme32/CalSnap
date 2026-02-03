package com.skyme32.calsnap.presentation.calendar

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skyme32.calsnap.domain.model.CalendarColor
import com.skyme32.calsnap.domain.model.CalendarForm
import com.skyme32.calsnap.domain.model.OcrSession
import com.skyme32.calsnap.domain.model.UserCalendar
import com.skyme32.calsnap.domain.usecase.CalendarUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalendarFormViewModel @Inject constructor(
    private val calendarUseCase: CalendarUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    private val _uiEvents = MutableSharedFlow<CalendarUiEvent>()
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()
    val uiEvents = _uiEvents.asSharedFlow()

    fun initForm(context: Context, sessions: List<OcrSession>) {
        viewModelScope.launch {
            try {
                val calendars = calendarUseCase.getCalendar(context)
                val colors = calendarUseCase.getEventColors(context)
                _uiState.update {
                    it.copy(
                        sessions = sessions,
                        availableCalendars = calendars,
                        selectedCalendar = calendars.firstOrNull(),
                        availableColors = colors,
                        selectedColor = colors.firstOrNull()
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = e.message ?: "Error cargando calendarios")
                }
            }
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value) }

    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value) }

    fun onCalendarSelected(calendar: UserCalendar) =
        _uiState.update { it.copy(selectedCalendar = calendar) }

    fun onColorSelected(color: CalendarColor) = _uiState.update { it.copy(selectedColor = color) }

    fun onVoucherChecked(checked: Boolean) = _uiState.update { it.copy(hasVoucher = checked) }

    fun onVoucherIndexChange(value: String) {
        if (value.all { it.isDigit() }) {
            _uiState.update { it.copy(voucherStartIndex = value) }
        }
    }

    fun createEvents() {
        val state = _uiState.value
        val calendar = state.selectedCalendar ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val startIndex = state.voucherStartIndex.toIntOrNull() ?: 0
            val sessions = state.sessions.mapIndexed { index, session ->
                val hasVoucher = state.hasVoucher && index >= startIndex && (index - startIndex) % 3 == 0

                session.copy(
                    description = state.description.ifBlank { session.description },
                    hasVoucher = hasVoucher
                )
            }

            val form = CalendarForm(
                id = calendar.id,
                title = state.title,
                description = state.description,
                colorKey = state.selectedColor?.key,
                hasVoucher = state.hasVoucher
            )

            calendarUseCase.executeCalendar(sessions, form)

            _uiEvents.emit(
                CalendarUiEvent.ShowMessage("${sessions.size} eventos creados")
            )

            _uiState.update { it.copy(isLoading = false) }
        }
    }
}