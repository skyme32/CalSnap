package com.skyme32.calsnap.domain.usecase

import android.content.Context
import com.skyme32.calsnap.domain.model.CalendarColor
import com.skyme32.calsnap.domain.model.CalendarForm
import com.skyme32.calsnap.domain.model.OcrSession
import com.skyme32.calsnap.domain.model.UserCalendar
import com.skyme32.calsnap.domain.repository.CalendarRepository

class CalendarUseCase(private val calendarRepository: CalendarRepository) {

    suspend fun executeCalendar(sessions: List<OcrSession>, calendar: CalendarForm) {
        sessions.forEach { session ->
            try {
                calendarRepository.createEvent(session, calendar)
            } catch (e: IllegalArgumentException) {
                calendarRepository.createEvent(
                    session,
                    calendar.copy(colorKey = null)
                )
            }
        }
    }

    suspend fun getCalendar(context: Context): List<UserCalendar> {
        return calendarRepository.getUserCalendars(context);
    }

    suspend fun getEventColors(context: Context): List<CalendarColor> {
        return calendarRepository.getEventColors(context);
    }
}

