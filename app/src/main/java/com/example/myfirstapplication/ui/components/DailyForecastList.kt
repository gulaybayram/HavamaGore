package com.example.myfirstapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myfirstapplication.data.model.DailyWeather
import com.example.myfirstapplication.ui.util.WeatherCondition
import com.example.myfirstapplication.ui.util.temperatureColor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

private val RainBlue = Color(0xFF8FD3FF)

/**
 * 7 günlük liste: gün adı, ikon, yağış ihtimali ve en düşük–en yüksek sıcaklık çubuğu.
 * Çubuklar haftanın ortak ölçeğinde çizilir: hangi günün daha sıcak olduğu bir bakışta görünür.
 */
@Composable
fun DailyForecastList(daily: DailyWeather, modifier: Modifier = Modifier) {
    val weekMin = daily.tempMin.minOrNull() ?: 0.0
    val weekMax = daily.tempMax.maxOrNull() ?: 0.0

    Column(modifier = modifier) {
        daily.time.indices.forEach { i ->
            val rain = daily.rainProbability.getOrNull(i) ?: 0
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    dayName(i, daily.time[i]),
                    color = Color.White,
                    fontWeight = if (i == 0) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 15.sp,
                    modifier = Modifier.width(84.dp)
                )
                WeatherIllustration(
                    condition = WeatherCondition.fromCode(daily.weatherCode[i]),
                    isDay = true,
                    modifier = Modifier.size(32.dp)
                )
                // Yağış ihtimali yalnızca anlamlıysa
                Text(
                    if (rain >= 20) "%$rain" else "",
                    color = RainBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.width(40.dp).padding(start = 4.dp)
                )
                Text(
                    "${daily.tempMin[i].roundToInt()}°",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(34.dp)
                )
                TemperatureBar(
                    min = daily.tempMin[i],
                    max = daily.tempMax[i],
                    weekMin = weekMin,
                    weekMax = weekMax,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )
                Text(
                    "${daily.tempMax[i].roundToInt()}°",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.width(34.dp)
                )
            }
        }
    }
}

/** Gri ray üstünde, o günün min–max aralığı sıcaklık renkleriyle */
@Composable
private fun TemperatureBar(
    min: Double,
    max: Double,
    weekMin: Double,
    weekMax: Double,
    modifier: Modifier = Modifier
) {
    val span = (weekMax - weekMin).takeIf { it > 0 } ?: 1.0
    val start = ((min - weekMin) / span).toFloat().coerceIn(0f, 1f)
    val end = ((max - weekMin) / span).toFloat().coerceIn(start, 1f)
    val shape = RoundedCornerShape(50)

    BoxWithConstraints(
        modifier = modifier
            .height(6.dp)
            .background(Color.White.copy(alpha = 0.15f), shape)
    ) {
        Box(
            modifier = Modifier
                .offset(x = maxWidth * start)
                .width((maxWidth * (end - start)).coerceAtLeast(6.dp))
                .height(6.dp)
                .background(
                    Brush.horizontalGradient(listOf(temperatureColor(min), temperatureColor(max))),
                    shape
                )
        )
    }
}

private val dayNames = mapOf(
    Calendar.MONDAY to "Pazartesi",
    Calendar.TUESDAY to "Salı",
    Calendar.WEDNESDAY to "Çarşamba",
    Calendar.THURSDAY to "Perşembe",
    Calendar.FRIDAY to "Cuma",
    Calendar.SATURDAY to "Cumartesi",
    Calendar.SUNDAY to "Pazar"
)

/** 0 = "Bugün", 1 = "Yarın", sonrası gün adı ("Pazartesi") */
fun dayName(index: Int, isoDate: String): String {
    if (index == 0) return "Bugün"
    if (index == 1) return "Yarın"
    return try {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(isoDate)!!
        val dow = Calendar.getInstance().apply { time = date }.get(Calendar.DAY_OF_WEEK)
        dayNames[dow] ?: isoDate
    } catch (e: Exception) {
        "${isoDate.substring(8, 10)}.${isoDate.substring(5, 7)}"
    }
}
