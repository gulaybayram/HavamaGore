package com.example.myfirstapplication.ui.util

import com.example.myfirstapplication.data.model.Destination
import com.example.myfirstapplication.data.model.WeatherResponse
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class TripFilter(val label: String, val minHours: Double, val maxHours: Double) {
    DAY("Günübirlik (1-2 saat)", 0.0, 2.5),
    WEEKEND("Hafta sonu (3-5 saat)", 2.5, 5.5)
}

/** Ne arıyorsun? Güneşli ılık bir yer mi, kayaklık kar mı? */
enum class TripMode(val label: String) {
    SUN("☀️ Güneş"),
    SNOW("❄️ Kar")
}

/**
 * Puanlamaya giren hava özeti. Günübirlikte "şu an", hafta sonunda o günün tahmini.
 */
data class Conditions(
    val condition: WeatherCondition,
    val temperature: Double,
    val feelsLike: Double,
    val windKmh: Double,
    val rainProbability: Int,
    val snowDepthCm: Double,   // yerdeki kar
    val freshSnowCm: Double,   // o gün yağacak kar
    val snowYesterdayCm: Double = 0.0,
    val isDay: Boolean
) {
    val totalSnowCm: Double get() = snowDepthCm + freshSnowCm
    /** Bugün ya da dün yağan kar: "taze kar" sayılır */
    val recentSnowCm: Double get() = maxOf(freshSnowCm, snowYesterdayCm)
}

/** API'den gelen ham rota: süre aralığına ve moda göre puanlanmadan önceki hali */
data class EscapeRoute(
    val destination: Destination,
    val roadKm: Int,
    val hours: Double,
    val bearing: Double,
    val destWeather: WeatherResponse,
    val midWeather: WeatherResponse
)

data class EscapeResult(
    val originWeather: WeatherResponse,
    val routes: List<EscapeRoute>
)

/** Ekranda gösterilen, puanlanmış rota */
data class EscapeOption(
    val destination: Destination,
    val roadKm: Int,
    val hours: Double,
    val bearing: Double,
    val dest: Conditions,
    val mid: Conditions,
    val dayLabel: String,      // "Şu an", "Cumartesi", "Pazar"
    val score: Int
)

/** Seçilen süre + mod için hesaplanmış sonuç */
data class EscapeEvaluation(
    val originScore: Int,
    val options: List<EscapeOption>
)

object EscapeAdvisor {

    private const val ROAD_FACTOR = 1.35      // düz mesafe -> tahmini yol mesafesi
    private const val AVG_SPEED_KMH = 80.0
    private const val MIN_ROAD_KM = 15.0      // bulunduğun şehrin kendisini önerme (Bursa→Uludağ kalsın)
    private const val PER_FILTER = 12         // her süre aralığı için en fazla bu kadar rota
    private const val MIN_SNOW_CM = 3.0       // "Kar" modunda bundan azı listelenmez

    /**
     * Konuma göre sorgulanacak yerleri seçer: her süre aralığından en yakın PER_FILTER
     * tanesi, artı menzildeki bütün kayak merkezleri ("Kar" modunda elenmesinler diye).
     * Boş liste = yakında bilinen bir yer yok (ör. yurt dışı).
     */
    fun candidates(
        originLat: Double,
        originLon: Double,
        all: List<Destination>
    ): List<Destination> {
        val maxHours = TripFilter.entries.maxOf { it.maxHours }
        val inRange = all
            .map { d ->
                val km = haversineKm(originLat, originLon, d.latitude, d.longitude) * ROAD_FACTOR
                Triple(d, km, km / AVG_SPEED_KMH)
            }
            .filter { (_, km, h) -> km >= MIN_ROAD_KM && h <= maxHours }

        val nearest = TripFilter.entries.flatMap { f ->
            inRange
                .filter { (d, _, h) -> !d.isSki && h > f.minHours && h <= f.maxHours }
                .sortedBy { (_, km, _) -> km }
                .take(PER_FILTER)
                .map { it.first }
        }
        val skiResorts = inRange.filter { it.first.isSki }.map { it.first }
        return nearest + skiResorts
    }

    /** İstek sırası: [çıkış], sonra her rota için [orta nokta, varış] */
    fun points(
        originLat: Double,
        originLon: Double,
        destinations: List<Destination>
    ): List<Pair<Double, Double>> = buildList {
        add(originLat to originLon)
        destinations.forEach { d ->
            add((originLat + d.latitude) / 2 to (originLon + d.longitude) / 2)
            add(d.latitude to d.longitude)
        }
    }

    fun build(
        originLat: Double,
        originLon: Double,
        destinations: List<Destination>,
        weathers: List<WeatherResponse>
    ): EscapeResult {
        val routes = destinations.mapIndexed { i, d ->
            val roadKm = haversineKm(originLat, originLon, d.latitude, d.longitude) * ROAD_FACTOR
            EscapeRoute(
                destination = d,
                roadKm = roadKm.roundToInt(),
                hours = roadKm / AVG_SPEED_KMH,
                bearing = bearingDeg(originLat, originLon, d.latitude, d.longitude),
                midWeather = weathers[1 + i * 2],
                destWeather = weathers[2 + i * 2]
            )
        }
        return EscapeResult(weathers[0], routes)
    }

    /** Süre aralığına ve moda göre rotaları puanlar ve sıralar */
    fun evaluate(result: EscapeResult, filter: TripFilter, mode: TripMode): EscapeEvaluation {
        val days = daysFor(filter, result.originWeather)

        val options = result.routes
            .filter { it.hours > filter.minHours && it.hours <= filter.maxHours }
            .map { r ->
                // Hafta sonunda iki günden hangisi daha iyiyse onu göster
                val best = days.maxBy { day ->
                    routeScore(conditionsOf(r.destWeather, day), conditionsOf(r.midWeather, day), mode)
                }
                val dest = conditionsOf(r.destWeather, best)
                val mid = conditionsOf(r.midWeather, best)
                EscapeOption(
                    destination = r.destination,
                    roadKm = r.roadKm,
                    hours = r.hours,
                    bearing = r.bearing,
                    dest = dest,
                    mid = mid,
                    dayLabel = dayLabel(r.destWeather, best),
                    score = routeScore(dest, mid, mode)
                )
            }
            // Kar modunda karsız yerleri hiç gösterme
            .filter { mode == TripMode.SUN || it.dest.totalSnowCm >= MIN_SNOW_CM }
            .sortedWith(compareByDescending<EscapeOption> { it.score }.thenBy { it.hours })

        val originScore = days.maxOf { score(conditionsOf(result.originWeather, it), mode) }
        return EscapeEvaluation(originScore, options)
    }

    fun headline(
        originName: String,
        filter: TripFilter,
        mode: TripMode,
        evaluation: EscapeEvaluation
    ): String {
        val best = evaluation.options.firstOrNull()
        val whenText = if (filter == TripFilter.DAY) "bugün" else "hafta sonu"

        if (mode == TripMode.SNOW) {
            if (best == null) return "Bu mesafede $whenText kayaklık kar görünmüyor ❄️"
            val cm = best.dest.totalSnowCm.roundToInt()
            val fresh = if (best.dest.recentSnowCm >= 2) ", üstüne taze kar" else ""
            return "⛷️ ${best.destination.name} öne çıkıyor: $cm cm kar$fresh"
        }

        if (best == null) return "Bu süre aralığında rota bulunamadı"
        val gain = best.score - evaluation.originScore
        return when {
            gain >= 3 -> "$originName $whenText pek parlak değil, " +
                    "${best.destination.name} $gain puan daha güzel ☀️"
            gain >= 1 -> "${best.destination.name} biraz daha iyi görünüyor, kaçamak yapılır 🙂"
            evaluation.originScore >= 7 ->
                "${whenText.replaceFirstChar { it.uppercase() }} $originName zaten çok iyi, kaçmana gerek yok 😄"
            else -> "Çevrede de durum pek farklı değil, belki içeride güzel bir plan? 🎬"
        }
    }

    // ---- Puanlama ----

    private fun routeScore(dest: Conditions, mid: Conditions, mode: TripMode): Int =
        when (mode) {
            // Güneş: varış iki kat ağırlıklı, yolun havası da keyfi etkiler
            TripMode.SUN -> ((score(dest, mode) * 2 + score(mid, mode)) / 3.0).roundToInt()
            // Kar: önemli olan varış; ama yolda kar/fırtına varsa sürüş zorlaşır
            TripMode.SNOW -> {
                val roadPenalty = if (mid.condition == WeatherCondition.SNOW ||
                    mid.condition == WeatherCondition.STORM
                ) 1 else 0
                (score(dest, mode) - roadPenalty).coerceIn(1, 10)
            }
        }

    fun score(c: Conditions, mode: TripMode): Int =
        if (mode == TripMode.SUN) sunScore(c) else snowScore(c)

    /** 1..10: ne kadar güneşli ve keyifli */
    private fun sunScore(c: Conditions): Int {
        var s = when (c.condition) {
            WeatherCondition.CLEAR -> 10
            WeatherCondition.CLOUDY -> 6
            WeatherCondition.FOG -> 4
            WeatherCondition.SNOW -> 3
            WeatherCondition.RAIN -> 2
            WeatherCondition.STORM -> 1
        }
        s -= when {
            c.rainProbability >= 60 -> 3
            c.rainProbability >= 30 -> 1
            else -> 0
        }
        s -= when {
            c.windKmh >= 40 -> 2
            c.windKmh >= 25 -> 1
            else -> 0
        }
        s -= when {
            c.feelsLike <= 0 -> 2
            c.feelsLike < 8 -> 1
            c.feelsLike >= 34 -> 2
            else -> 0
        }
        return s.coerceIn(1, 10)
    }

    /** 1..10: kayak için ne kadar iyi (kar kalınlığı + taze kar + gökyüzü) */
    private fun snowScore(c: Conditions): Int {
        val snow = c.totalSnowCm
        if (snow < MIN_SNOW_CM) return 1

        var s = when {
            snow >= 50 -> 6
            snow >= 20 -> 5
            snow >= 10 -> 4
            else -> 3
        }
        s += when {
            c.recentSnowCm >= 10 -> 2
            c.recentSnowCm >= 2 -> 1
            else -> 0
        }
        // Kardan sonraki güneşli gün kayağın en güzel günüdür
        s += when (c.condition) {
            WeatherCondition.CLEAR -> 2
            WeatherCondition.CLOUDY, WeatherCondition.SNOW -> 1
            WeatherCondition.FOG -> -1
            WeatherCondition.RAIN -> -3
            WeatherCondition.STORM -> -4
        }
        s -= when {
            c.windKmh >= 50 -> 4   // teleferikler durur
            c.windKmh >= 35 -> 2
            else -> 0
        }
        if (c.feelsLike > 6) s -= 2   // kar erir, ağır ve ıslak olur
        return s.coerceIn(1, 10)
    }

    // ---- Hangi gün(ler)e bakılacak ----

    /** null = şu an (anlık veri), sayı = günlük tahmindeki gün sırası */
    private fun daysFor(filter: TripFilter, w: WeatherResponse): List<Int?> =
        if (filter == TripFilter.DAY) listOf(null) else weekendIndices(w.daily.time)

    /**
     * Önümüzdeki hafta sonunun günleri. Bugün cumartesiyse [bugün, yarın],
     * pazarsa yalnızca [bugün].
     */
    private fun weekendIndices(dates: List<String>): List<Int?> {
        val days = dates.map { dayOfWeek(it) }
        val first = days.indexOfFirst { it == Calendar.SATURDAY || it == Calendar.SUNDAY }
        if (first == -1) return listOf(null)
        return if (days[first] == Calendar.SATURDAY && days.getOrNull(first + 1) == Calendar.SUNDAY) {
            listOf(first, first + 1)
        } else {
            listOf(first)
        }
    }

    private fun dayOfWeek(isoDate: String): Int? = try {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(isoDate)
        Calendar.getInstance().apply { time = date!! }.get(Calendar.DAY_OF_WEEK)
    } catch (e: Exception) {
        null
    }

    private fun dayLabel(w: WeatherResponse, day: Int?): String {
        if (day == null) return "Şu an"
        return when (dayOfWeek(w.daily.time[day])) {
            Calendar.SATURDAY -> "Cumartesi"
            Calendar.SUNDAY -> "Pazar"
            else -> w.daily.time[day]
        }
    }

    private fun conditionsOf(w: WeatherResponse, day: Int?): Conditions {
        val d = w.daily
        val depthNowCm = (w.current.snowDepthM ?: 0.0) * 100

        if (day == null) {
            return Conditions(
                condition = WeatherCondition.fromCode(w.current.weatherCode),
                temperature = w.current.temperature,
                feelsLike = w.current.feelsLike,
                windKmh = w.current.windSpeed,
                rainProbability = d.rainProbability.firstOrNull() ?: 0,
                snowDepthCm = depthNowCm,
                freshSnowCm = d.snowfallCm?.firstOrNull() ?: 0.0,
                isDay = w.current.isDay != 0
            )
        }

        // Gelecek bir gün: yerdeki kar ≈ bugünkü kar + o güne kadar yağacak kar
        // (erimeyi hesaba katmıyoruz, kaba bir tahmin)
        val snowBefore = (0 until day).sumOf { d.snowfallCm?.getOrNull(it) ?: 0.0 }
        val feelsMax = d.feelsMax?.getOrNull(day) ?: d.tempMax[day]
        val feelsMin = d.feelsMin?.getOrNull(day) ?: d.tempMin[day]
        return Conditions(
            condition = WeatherCondition.fromCode(d.weatherCode[day]),
            temperature = d.tempMax[day],
            feelsLike = (feelsMax + feelsMin) / 2,
            // Günün en sert rüzgarı; gün boyu ortalaması kabaca bunun %70'i
            windKmh = (d.windMax?.getOrNull(day) ?: 0.0) * 0.7,
            rainProbability = d.rainProbability.getOrNull(day) ?: 0,
            snowDepthCm = depthNowCm + snowBefore,
            freshSnowCm = d.snowfallCm?.getOrNull(day) ?: 0.0,
            snowYesterdayCm = if (day > 0) d.snowfallCm?.getOrNull(day - 1) ?: 0.0 else 0.0,
            isDay = true
        )
    }

    // ---- Coğrafya ----

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }

    private fun bearingDeg(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val p1 = Math.toRadians(lat1)
        val p2 = Math.toRadians(lat2)
        val dl = Math.toRadians(lon2 - lon1)
        val y = sin(dl) * cos(p2)
        val x = cos(p1) * sin(p2) - sin(p1) * cos(p2) * cos(dl)
        return (Math.toDegrees(atan2(y, x)) + 360) % 360
    }
}

fun EscapeOption.durationLabel(): String {
    val totalMin = (hours * 60).roundToInt()
    val h = totalMin / 60
    val m = totalMin % 60
    return if (h > 0) "$h sa $m dk" else "$m dk"
}
