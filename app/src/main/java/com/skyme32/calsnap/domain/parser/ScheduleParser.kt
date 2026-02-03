package com.skyme32.calsnap.domain.parser

import com.skyme32.calsnap.domain.model.OcrSession
import java.time.LocalDate
import java.time.LocalTime

object ScheduleParser {
    private val dateRegex = Regex("""(\d{1,2})/(\d{1,2})""")
    private val startTimeRegex = Regex("""\((\d{1,2}):(\d{2})\)""")

    fun parse(text: String): List<OcrSession> {
        val lines = text
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val currentYear = LocalDate.now().year
        return parseSessions(lines, currentYear)
    }

    private fun parseSessions(lines: List<String>, year: Int): List<OcrSession> {
        return lines.mapNotNull { line ->
            val dateMatch = dateRegex.find(line)

            if (dateMatch != null) {
                OcrSession(
                    date = LocalDate.of(
                        year,
                        dateMatch.groupValues[2].toInt(),
                        dateMatch.groupValues[1].toInt()
                    ),
                    startTime = parseStartTime(line) ?: LocalTime.of(10, 0),
                    endTime = LocalTime.of(13, 0),
                    description = line,
                    hasVoucher = false
                )
            } else null
        }
    }

    private fun parseStartTime(line: String): LocalTime? {
        val match = startTimeRegex.find(line) ?: return null
        val hour = match.groupValues[1].toInt()
        val minute = match.groupValues[2].toInt()
        return LocalTime.of(hour, minute)
    }
}