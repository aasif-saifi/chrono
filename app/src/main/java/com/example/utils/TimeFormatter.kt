package com.example.utils

import com.example.model.Alarm
import com.example.model.Weekday
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object TimeFormatter {

    fun formatTime(
        timeMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
        is24Hour: Boolean,
        includeSeconds: Boolean = true
    ): String {
        val pattern = when {
            is24Hour && includeSeconds -> "HH:mm:ss"
            is24Hour && !includeSeconds -> "HH:mm"
            !is24Hour && includeSeconds -> "hh:mm:ss"
            else -> "hh:mm"
        }
        val sdf = SimpleDateFormat(pattern, Locale.getDefault()).apply {
            this.timeZone = timeZone
        }
        return sdf.format(Date(timeMillis))
    }

    fun formatAmPm(
        timeMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val sdf = SimpleDateFormat("a", Locale.getDefault()).apply {
            this.timeZone = timeZone
        }
        return sdf.format(Date(timeMillis)).uppercase(Locale.getDefault())
    }

    fun formatAlarmTime(hour: Int, minute: Int, is24Hour: Boolean): Pair<String, String?> {
        return if (is24Hour) {
            String.format(Locale.getDefault(), "%02d:%02d", hour, minute) to null
        } else {
            val amPm = if (hour < 12) "AM" else "PM"
            val hour12 = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            String.format(Locale.getDefault(), "%02d:%02d", hour12, minute) to amPm
        }
    }

    fun formatDateAndDay(
        timeMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val sdf = SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()).apply {
            this.timeZone = timeZone
        }
        return sdf.format(Date(timeMillis))
    }

    fun formatShortDate(
        timeMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val sdf = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).apply {
            this.timeZone = timeZone
        }
        return sdf.format(Date(timeMillis))
    }

    fun formatCityDayAndOffset(
        timeMillis: Long,
        cityTimeZone: TimeZone,
        localTimeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val localCal = Calendar.getInstance(localTimeZone).apply { timeInMillis = timeMillis }
        val cityCal = Calendar.getInstance(cityTimeZone).apply { timeInMillis = timeMillis }

        val localDay = localCal.get(Calendar.YEAR) * 400 + localCal.get(Calendar.DAY_OF_YEAR)
        val cityDay = cityCal.get(Calendar.YEAR) * 400 + cityCal.get(Calendar.DAY_OF_YEAR)
        val dayLabel = when {
            cityDay > localDay -> "Tomorrow"
            cityDay < localDay -> "Yesterday"
            else -> "Today"
        }

        val diffMillis = cityTimeZone.getOffset(timeMillis) - localTimeZone.getOffset(timeMillis)
        val totalMinutes = diffMillis / 60_000
        val hours = totalMinutes / 60
        val mins = abs(totalMinutes % 60)

        val offsetText = when {
            totalMinutes == 0 -> "Same time"
            mins == 0 -> {
                val sign = if (hours > 0) "+" else ""
                "$sign${hours}h"
            }
            else -> {
                val sign = if (totalMinutes > 0) "+" else "-"
                "$sign${abs(hours)}h ${mins}m"
            }
        }
        return "$dayLabel • $offsetText"
    }

    fun computeNextAlarmTriggerMillis(alarm: Alarm, nowMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, alarm.hour)
            set(Calendar.MINUTE, alarm.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (!alarm.isRepeating) {
            if (cal.timeInMillis <= nowMillis) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            return cal.timeInMillis
        }

        val repeatDays = alarm.repeatDays
        for (offset in 0..7) {
            val candidate = (cal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, offset)
            }
            val weekday = Weekday.fromCalendarDay(candidate.get(Calendar.DAY_OF_WEEK))
            if (weekday in repeatDays && candidate.timeInMillis > nowMillis) {
                return candidate.timeInMillis
            }
        }
        // Fallback: next day
        cal.add(Calendar.DAY_OF_YEAR, 1)
        return cal.timeInMillis
    }

    fun formatTimeUntil(targetMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diff = (targetMillis - nowMillis).coerceAtLeast(0L)
        val totalMinutes = (diff + 59_999L) / 60_000L
        val days = totalMinutes / (24 * 60)
        val hours = (totalMinutes % (24 * 60)) / 60
        val minutes = totalMinutes % 60

        return when {
            totalMinutes <= 1L -> "in less than a minute"
            days > 0 -> "in ${days}d ${hours}h ${minutes}m"
            hours > 0 && minutes > 0 -> "in ${hours}h ${minutes}m"
            hours > 0 -> "in ${hours}h"
            else -> "in ${minutes}m"
        }
    }

    fun formatRepeatDaysSummary(repeatDaysMask: Int): String {
        if (repeatDaysMask == 0) return "Once"
        val days = Weekday.fromBitmask(repeatDaysMask)
        if (days.size == 7) return "Every day"
        val weekdays = setOf(
            Weekday.MONDAY, Weekday.TUESDAY, Weekday.WEDNESDAY,
            Weekday.THURSDAY, Weekday.FRIDAY
        )
        val weekend = setOf(Weekday.SATURDAY, Weekday.SUNDAY)
        if (days == weekdays) return "Weekdays"
        if (days == weekend) return "Weekends"
        return Weekday.entries.filter { it in days }.joinToString(", ") { it.shortLabel }
    }

    /**
     * Returns (mainDigits, centiseconds) e.g. ("01:24", ".38") or ("1:05:12", ".09")
     */
    fun formatStopwatch(millis: Long): Pair<String, String> {
        val safeMillis = millis.coerceAtLeast(0L)
        val centis = (safeMillis / 10) % 100
        val totalSeconds = safeMillis / 1000
        val seconds = totalSeconds % 60
        val minutes = (totalSeconds / 60) % 60
        val hours = totalSeconds / 3600

        val main = if (hours > 0) {
            String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
        }
        val fractional = String.format(Locale.getDefault(), ".%02d", centis)
        return main to fractional
    }

    fun formatStopwatchCompact(millis: Long): String {
        val (main, frac) = formatStopwatch(millis)
        return "$main$frac"
    }

    fun formatTimer(millis: Long): String {
        val safeMillis = millis.coerceAtLeast(0L)
        val totalSeconds = (safeMillis + 999L) / 1000L
        val seconds = totalSeconds % 60
        val minutes = (totalSeconds / 60) % 60
        val hours = totalSeconds / 3600
        return if (hours > 0) {
            String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
        }
    }
}
