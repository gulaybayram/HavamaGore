package com.example.myfirstapplication.ui.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// Sıcaklık -> renk skalası, "gün batımı" tonları:
// dondurucu mor -> soğuk mavi -> ılık leylak/gül -> sıcak turuncu -> çok sıcak kırmızı
// (Yeşil bilerek yok: aradaki geçişler de yeşile kaymasın diye mavi->leylak->turuncu sırası)
private val stops = listOf(
    -30.0 to Color(0xFF6A4CC9),
    -10.0 to Color(0xFF3A7BD5),
    5.0 to Color(0xFF4A90C8),
    15.0 to Color(0xFFA8679E),
    25.0 to Color(0xFFE9963E),
    35.0 to Color(0xFFD64545)
)

/** Sıcaklığa karşılık gelen renk; aradaki değerler yumuşakça karışır. */
fun temperatureColor(celsius: Double): Color {
    if (celsius <= stops.first().first) return stops.first().second
    if (celsius >= stops.last().first) return stops.last().second
    val i = stops.indexOfFirst { it.first > celsius }
    val (t0, c0) = stops[i - 1]
    val (t1, c1) = stops[i]
    return lerp(c0, c1, ((celsius - t0) / (t1 - t0)).toFloat())
}

/** Kartta durumun yanında gösterilen kısa sıcaklık etiketi */
fun temperatureLabel(celsius: Double): String = when {
    celsius <= -20 -> "Dondurucu"
    celsius <= 0 -> "Buz gibi"
    celsius <= 10 -> "Soğuk"
    celsius <= 18 -> "Serin"
    celsius <= 26 -> "Ilık"
    celsius <= 32 -> "Sıcak"
    else -> "Çok sıcak"
}
