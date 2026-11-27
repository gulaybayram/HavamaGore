package com.example.myfirstapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myfirstapplication.data.model.HourlyWeather
import com.example.myfirstapplication.ui.util.WeatherCondition
import kotlin.math.roundToInt

/** Şeritteki tek bir saat */
data class HourItem(
    val label: String,          // "Şimdi" ya da "14:00"
    val temperature: Int,
    val condition: WeatherCondition,
    val rainProbability: Int,
    val isDay: Boolean,
    val isNow: Boolean
)

private const val HOURS = 24
private val RainBlue = Color(0xFF8FD3FF)

/**
 * Saatlik listeden şu anki saatten başlayan 24 saati çıkarır.
 * API günün 00:00'ından başlayan liste verir; şu anki saati "2026-11-27T11" önekiyle buluruz.
 */
fun upcomingHours(hourly: HourlyWeather, currentTime: String?): List<HourItem> {
    val prefix = currentTime?.take(13)   // "2026-11-27T11"
    val start = prefix?.let { p -> hourly.time.indexOfFirst { it.startsWith(p) } }
        ?.takeIf { it >= 0 } ?: 0

    return (start until minOf(start + HOURS, hourly.time.size)).map { i ->
        HourItem(
            label = if (i == start) "Şimdi" else hourly.time[i].substring(11, 16),
            temperature = hourly.temperature[i].roundToInt(),
            condition = WeatherCondition.fromCode(hourly.weatherCode[i]),
            rainProbability = hourly.rainProbability.getOrNull(i) ?: 0,
            isDay = hourly.isDay.getOrNull(i) != 0,
            isNow = i == start
        )
    }
}

@Composable
fun HourlyStrip(
    hourly: HourlyWeather,
    currentTime: String?,
    modifier: Modifier = Modifier
) {
    val hours = remember(hourly, currentTime) { upcomingHours(hourly, currentTime) }

    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(hours) { HourCell(it) }
    }
}

@Composable
private fun HourCell(item: HourItem) {
    val shape = RoundedCornerShape(18.dp)
    val background = when {
        item.isNow -> Color.White.copy(alpha = 0.25f)        // "Şimdi" öne çıksın
        !item.isDay -> Color.Black.copy(alpha = 0.18f)       // gece saatleri koyu
        else -> Color.White.copy(alpha = 0.08f)
    }
    val rainy = item.rainProbability >= 40

    Column(
        modifier = Modifier
            .width(64.dp)
            .background(background, shape)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            item.label,
            color = Color.White.copy(alpha = if (item.isNow) 1f else 0.8f),
            fontSize = 12.sp,
            fontWeight = if (item.isNow) FontWeight.SemiBold else FontWeight.Normal
        )
        WeatherIllustration(
            condition = item.condition,
            isDay = item.isDay,
            modifier = Modifier.size(40.dp)
        )
        Text(
            "${item.temperature}°",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(2.dp))
        // Yağış ihtimali: yüksekse mavi ve kalın, düşükse silik
        Text(
            if (item.rainProbability >= 10) "💧%${item.rainProbability}" else " ",
            color = if (rainy) RainBlue else Color.White.copy(alpha = 0.55f),
            fontSize = 11.sp,
            fontWeight = if (rainy) FontWeight.Bold else FontWeight.Normal
        )
    }
}
