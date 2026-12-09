package com.hanoipetadoption.core.utils

import java.util.Calendar
import java.util.GregorianCalendar

fun daysInMonth(month: Int, year: Int): Int {
    require(month in 1..12)
    return GregorianCalendar(year, month - 1, 1).getActualMaximum(Calendar.DAY_OF_MONTH)
}

fun validDayOfMonth(day: Int, month: Int, year: Int): Int =
    day.coerceIn(1, daysInMonth(month, year))
