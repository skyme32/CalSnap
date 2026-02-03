package com.skyme32.calsnap.domain.repository

import android.content.Context
import android.net.Uri
import com.skyme32.calsnap.domain.model.CalendarColor
import com.skyme32.calsnap.domain.model.CalendarForm
import com.skyme32.calsnap.domain.model.OcrSession
import com.skyme32.calsnap.domain.model.UserCalendar

interface CalendarRepository {
    suspend fun createEvent(session: OcrSession, calendar: CalendarForm): Uri?
    suspend fun getUserCalendars(context: Context): List<UserCalendar>
    suspend fun getEventColors(context: Context): List<CalendarColor>
}