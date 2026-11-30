package com.example.model

import java.util.Calendar

enum class Weekday(
    val bitMask: Int,
    val calendarDay: Int,
    val shortLabel: String,
    val singleChar: String
) {
    MONDAY(1 shl 0, Calendar.MONDAY, "Mon", "M"),
    TUESDAY(1 shl 1, Calendar.TUESDAY, "Tue", "T"),
    WEDNESDAY(1 shl 2, Calendar.WEDNESDAY, "Wed", "W"),
    THURSDAY(1 shl 3, Calendar.THURSDAY, "Thu", "T"),
    FRIDAY(1 shl 4, Calendar.FRIDAY, "Fri", "F"),
    SATURDAY(1 shl 5, Calendar.SATURDAY, "Sat", "S"),
    SUNDAY(1 shl 6, Calendar.SUNDAY, "Sun", "S");

    companion object {
        fun fromBitmask(mask: Int): Set<Weekday> =
            entries.filter { (mask and it.bitMask) != 0 }.toSet()

        fun toBitmask(days: Set<Weekday>): Int =
            days.fold(0) { acc, day -> acc or day.bitMask }

        fun fromCalendarDay(calendarDay: Int): Weekday =
            entries.first { it.calendarDay == calendarDay }
    }
}

data class Alarm(
    val id: Long = 0L,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val isEnabled: Boolean = true,
    val repeatDaysMask: Int = 0,
    val soundUri: String? = null,
    val soundName: String = "Default Alarm",
    val vibrate: Boolean = true,
    val snoozeMinutes: Int = 10,
    val createdAt: Long = System.currentTimeMillis()
) {
    val repeatDays: Set<Weekday>
        get() = Weekday.fromBitmask(repeatDaysMask)

    val isRepeating: Boolean
        get() = repeatDaysMask != 0
}
