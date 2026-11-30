package com.example

import com.example.model.Alarm
import com.example.model.Weekday
import com.example.utils.TimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class TimeFormatterTest {

    @Test
    fun formatStopwatch_formatsMinutesSecondsAndCentis() {
        assertEquals("00:00" to ".00", TimeFormatter.formatStopwatch(0L))
        assertEquals("01:24" to ".38", TimeFormatter.formatStopwatch(84_385L))
        assertEquals("1:05:12" to ".09", TimeFormatter.formatStopwatch(3_912_090L))
    }

    @Test
    fun formatTimer_roundsUpPartialSecondsCleanly() {
        assertEquals("00:00", TimeFormatter.formatTimer(0L))
        assertEquals("00:01", TimeFormatter.formatTimer(100L))
        assertEquals("05:00", TimeFormatter.formatTimer(300_000L))
        assertEquals("01:02:03", TimeFormatter.formatTimer(3_723_000L))
    }

    @Test
    fun formatAlarmTime_handles12hAnd24h() {
        assertEquals("12:05" to "AM", TimeFormatter.formatAlarmTime(0, 5, is24Hour = false))
        assertEquals("01:30" to "PM", TimeFormatter.formatAlarmTime(13, 30, is24Hour = false))
        assertEquals("13:30" to null, TimeFormatter.formatAlarmTime(13, 30, is24Hour = true))
    }

    @Test
    fun computeNextAlarmTriggerMillis_schedulesNextDayWhenTimePassed() {
        val baseNow = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 13, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val alarm = Alarm(id = 1L, hour = 8, minute = 30)
        val trigger = TimeFormatter.computeNextAlarmTriggerMillis(alarm, baseNow)

        val expected = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 14, 8, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertEquals(expected, trigger)
    }

    @Test
    fun formatRepeatDaysSummary_formatsPresetsAndCustomDays() {
        val weekdaysMask = Weekday.toBitmask(
            setOf(
                Weekday.MONDAY, Weekday.TUESDAY, Weekday.WEDNESDAY,
                Weekday.THURSDAY, Weekday.FRIDAY
            )
        )
        val weekendMask = Weekday.toBitmask(setOf(Weekday.SATURDAY, Weekday.SUNDAY))
        val allMask = Weekday.toBitmask(Weekday.entries.toSet())

        assertEquals("Once", TimeFormatter.formatRepeatDaysSummary(0))
        assertEquals("Weekdays", TimeFormatter.formatRepeatDaysSummary(weekdaysMask))
        assertEquals("Weekends", TimeFormatter.formatRepeatDaysSummary(weekendMask))
        assertEquals("Every day", TimeFormatter.formatRepeatDaysSummary(allMask))
        assertTrue(TimeFormatter.formatRepeatDaysSummary(Weekday.MONDAY.bitMask).contains("Mon"))
    }
}
