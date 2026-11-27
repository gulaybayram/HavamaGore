package com.example.myfirstapplication.ui.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** "14:32" (bugünse), "dün 14:32" ya da "25 Kas 14:32" */
fun updatedLabel(millis: Long): String {
    val tr = Locale.forLanguageTag("tr-TR")
    val then = Calendar.getInstance().apply { timeInMillis = millis }
    val now = Calendar.getInstance()
    val time = SimpleDateFormat("HH:mm", tr).format(Date(millis))

    fun sameDay(a: Calendar, b: Calendar) =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
                a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    val yesterday = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    return when {
        sameDay(then, now) -> time
        sameDay(then, yesterday) -> "dün $time"
        else -> SimpleDateFormat("d MMM HH:mm", tr).format(Date(millis))
    }
}
