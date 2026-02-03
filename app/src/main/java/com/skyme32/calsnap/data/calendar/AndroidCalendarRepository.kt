package com.skyme32.calsnap.data.calendar

import android.content.ContentValues
import android.content.Context
import android.provider.CalendarContract
import androidx.compose.ui.graphics.Color
import com.skyme32.calsnap.R
import com.skyme32.calsnap.domain.model.CalendarColor
import com.skyme32.calsnap.domain.model.CalendarForm
import com.skyme32.calsnap.domain.model.OcrSession
import com.skyme32.calsnap.domain.model.UserCalendar
import com.skyme32.calsnap.domain.repository.CalendarRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject

class AndroidCalendarRepository @Inject constructor(private val context: Context) :
    CalendarRepository {

    override suspend fun createEvent(
        session: OcrSession,
        calendar: CalendarForm
    ) = withContext(Dispatchers.IO) {

        val startMillis = Calendar.getInstance().apply {
            set(
                session.date.year,
                session.date.monthValue - 1,
                session.date.dayOfMonth,
                session.startTime.hour,
                session.startTime.minute
            )
        }.timeInMillis

        val endMillis = Calendar.getInstance().apply {
            set(
                session.date.year,
                session.date.monthValue - 1,
                session.date.dayOfMonth,
                session.endTime.hour,
                session.endTime.minute
            )
        }.timeInMillis

        val values = ContentValues().apply {
            put(CalendarContract.Events.DTSTART, startMillis)
            put(CalendarContract.Events.DTEND, endMillis)
            put(CalendarContract.Events.TITLE, calendar.title.takeIf { it.isNotBlank() }
                ?: session.description)
            put(
                CalendarContract.Events.DESCRIPTION, if (session.hasVoucher)
                    context.getString(R.string.voucher).uppercase()
                else calendar.description.takeIf { it.isNotBlank() } ?: session.description)
            put(CalendarContract.Events.CALENDAR_ID, calendar.id)
            put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
            put(CalendarContract.Events.EVENT_END_TIMEZONE, TimeZone.getDefault().id)
            calendar.colorKey?.let { key ->
                put(CalendarContract.Events.EVENT_COLOR_KEY, key)
            }
        }

        val uri = context.contentResolver.insert(CalendarContract.Events.CONTENT_URI, values)
        requireNotNull(uri)
    }

    override suspend fun getUserCalendars(context: Context): List<UserCalendar> {
        val calendars = mutableListOf<UserCalendar>()
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_NAME
        )

        context.contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            projection, "${CalendarContract.Calendars.VISIBLE} = 1",
            null, null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                calendars.add(
                    UserCalendar(
                        id = cursor.getLong(0),
                        name = cursor.getString(1),
                        accountName = cursor.getString(2)
                    )
                )
            }
        }

        return calendars
    }

    override suspend fun getEventColors(context: Context): List<CalendarColor> {
        val colors = mutableListOf<CalendarColor>()
        val projection = arrayOf(CalendarContract.Colors.COLOR_KEY, CalendarContract.Colors.COLOR)
        val selection = "${CalendarContract.Colors.COLOR_TYPE} = ?"
        val selectionArgs = arrayOf(CalendarContract.Colors.TYPE_EVENT.toString())

        context.contentResolver.query(
            CalendarContract.Colors.CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            null
        )?.use { cursor ->
            val keyIndex = cursor.getColumnIndex(CalendarContract.Colors.COLOR_KEY)
            val colorIndex = cursor.getColumnIndex(CalendarContract.Colors.COLOR)

            while (cursor.moveToNext()) {
                colors.add(
                    CalendarColor(
                        key = cursor.getString(keyIndex),
                        color = Color(cursor.getInt(colorIndex))
                    )
                )
            }
        }

        return colors
    }
}