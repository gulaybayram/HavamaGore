package com.gulay.havamagore

import com.gulay.havamagore.data.DestinationData
import com.gulay.havamagore.data.model.CurrentWeather
import com.gulay.havamagore.data.model.DailyWeather
import com.gulay.havamagore.data.model.Destination
import com.gulay.havamagore.data.model.WeatherResponse
import com.gulay.havamagore.ui.util.Conditions
import com.gulay.havamagore.ui.util.EscapeAdvisor
import com.gulay.havamagore.ui.util.TripFilter
import com.gulay.havamagore.ui.util.TripMode
import com.gulay.havamagore.ui.util.WeatherCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * "Nereye kaçsam?" mantığının testleri: puanlama, hafta sonu günleri, rota seçimi.
 * İnternet gerekmez; hava verisi elle hazırlanır.
 */
class EscapeAdvisorTest {

    // ---- Yardımcılar ----

    /** 7 günlük sahte hava verisi. Varsayılan: 27 Kasım 2026 Cuma'dan başlayan bir hafta. */
    private fun weather(
        code: Int = 3,
        temp: Double = 10.0,
        snowDepthM: Double = 0.0,
        dailyCodes: List<Int> = List(7) { code },
        snowfall: List<Double> = List(7) { 0.0 },
        rainProbability: Int = 0,
        wind: Double = 10.0,
        startDate: String = "2026-11-27"
    ): WeatherResponse {
        val dates = (0 until 7).map { i ->
            val day = startDate.substring(8, 10).toInt() + i
            // Testlerde ay sonunu aşmıyoruz; Kasım 30 gün
            if (day <= 30) "2026-11-%02d".format(day) else "2026-12-%02d".format(day - 30)
        }
        return WeatherResponse(
            current = CurrentWeather(
                temperature = temp,
                feelsLike = temp - 2,
                weatherCode = code,
                windSpeed = wind,
                precipitation = 0.0,
                isDay = 1,
                snowDepthM = snowDepthM
            ),
            daily = DailyWeather(
                time = dates,
                tempMax = List(7) { temp + 3 },
                tempMin = List(7) { temp - 4 },
                rainProbability = List(7) { rainProbability },
                weatherCode = dailyCodes,
                snowfallCm = snowfall,
                feelsMax = List(7) { temp + 1 },
                feelsMin = List(7) { temp - 6 },
                windMax = List(7) { wind / 0.7 }
            )
        )
    }

    private fun conditions(
        condition: WeatherCondition = WeatherCondition.CLEAR,
        feelsLike: Double = 18.0,
        wind: Double = 10.0,
        rain: Int = 0,
        depthCm: Double = 0.0,
        freshCm: Double = 0.0
    ) = Conditions(
        condition = condition,
        temperature = feelsLike,
        feelsLike = feelsLike,
        windKmh = wind,
        rainProbability = rain,
        snowDepthCm = depthCm,
        freshSnowCm = freshCm,
        isDay = true
    )

    private val ankaraLat = 39.93
    private val ankaraLon = 32.86

    // ---- Güneş puanı ----

    @Test
    fun gunes_acikVeIlik_tamPuan() {
        assertEquals(10, EscapeAdvisor.score(conditions(), TripMode.SUN))
    }

    @Test
    fun gunes_yagmurVeRuzgar_puanDusurur() {
        val sunny = EscapeAdvisor.score(conditions(), TripMode.SUN)
        val rainy = EscapeAdvisor.score(
            conditions(condition = WeatherCondition.RAIN, rain = 70, wind = 45.0),
            TripMode.SUN
        )
        assertTrue("yağmurlu ($rainy) güneşliden ($sunny) düşük olmalı", rainy < sunny)
        assertEquals(1, rainy)   // 2 - 3 - 2 = -3 -> en az 1
    }

    @Test
    fun gunes_karliHava_dusukPuan() {
        // Eski davranış: güneş modunda kar kötü hava sayılır
        val snowy = EscapeAdvisor.score(
            conditions(condition = WeatherCondition.SNOW, feelsLike = -3.0, depthCm = 40.0),
            TripMode.SUN
        )
        assertTrue(snowy <= 2)
    }

    // ---- Kar puanı ----

    @Test
    fun kar_karYoksa_enDusukPuan() {
        assertEquals(1, EscapeAdvisor.score(conditions(depthCm = 1.0), TripMode.SNOW))
    }

    @Test
    fun kar_kalinKarVeGunes_yuksekPuan() {
        val score = EscapeAdvisor.score(
            conditions(feelsLike = -4.0, depthCm = 60.0, freshCm = 12.0),
            TripMode.SNOW
        )
        assertEquals(10, score)   // 6 (50+ cm) + 2 (taze) + 2 (açık)
    }

    @Test
    fun kar_karErirse_puanDuser() {
        val cold = EscapeAdvisor.score(conditions(feelsLike = -2.0, depthCm = 30.0), TripMode.SNOW)
        val warm = EscapeAdvisor.score(conditions(feelsLike = 9.0, depthCm = 30.0), TripMode.SNOW)
        assertEquals(2, cold - warm)
    }

    @Test
    fun kar_sertRuzgar_teleferikDurur() {
        val calm = EscapeAdvisor.score(conditions(feelsLike = -2.0, depthCm = 30.0), TripMode.SNOW)
        val stormy = EscapeAdvisor.score(
            conditions(feelsLike = -2.0, depthCm = 30.0, wind = 55.0),
            TripMode.SNOW
        )
        assertEquals(4, calm - stormy)
    }

    // ---- Rota seçimi (candidates) ----

    @Test
    fun adaylar_bulunulanSehirOnerilmez() {
        val names = EscapeAdvisor.candidates(ankaraLat, ankaraLon, DestinationData.all)
            .map { it.name }
        assertFalse(names.contains("Ankara"))
    }

    @Test
    fun adaylar_menzildekiKayakMerkezleriHepDahil() {
        val names = EscapeAdvisor.candidates(ankaraLat, ankaraLon, DestinationData.all)
            .map { it.name }
        assertTrue(names.contains("Ilgaz"))
        assertTrue(names.contains("Erciyes"))
    }

    @Test
    fun adaylar_cokUzaktakilerSorgulanmaz() {
        val names = EscapeAdvisor.candidates(ankaraLat, ankaraLon, DestinationData.all)
            .map { it.name }
        assertFalse(names.contains("Van"))
        assertFalse(names.contains("Kars"))
    }

    @Test
    fun adaylar_yurtDisindaBosListe() {
        // Mountain View, California
        assertTrue(EscapeAdvisor.candidates(37.39, -122.08, DestinationData.all).isEmpty())
    }

    // ---- Hafta sonu ve kar modu (evaluate) ----

    private val erciyes = Destination("Erciyes", 38.53, 35.47, "", isSki = true)
    private val konya = Destination("Konya", 37.87, 32.48, "")

    /** Ankara'dan Erciyes ve Konya; ws: [Ankara, Erciyes orta nokta, Erciyes, Konya orta nokta, Konya] */
    private fun result(erciyesWeather: WeatherResponse, konyaWeather: WeatherResponse) =
        EscapeAdvisor.build(
            ankaraLat, ankaraLon, listOf(erciyes, konya),
            listOf(weather(), weather(), erciyesWeather, weather(), konyaWeather)
        )

    @Test
    fun haftaSonu_cumaGunuCumartesiVePazarBakilir() {
        val r = result(weather(), weather(dailyCodes = listOf(3, 0, 61, 3, 3, 3, 3)))
        val konyaOption = EscapeAdvisor.evaluate(r, TripFilter.WEEKEND, TripMode.SUN)
            .options.first { it.destination.name == "Konya" }
        // Cumartesi açık, pazar yağmurlu -> cumartesi seçilmeli
        assertEquals("Cumartesi", konyaOption.dayLabel)
    }

    @Test
    fun haftaSonu_bugunPazarsaYalnizcaBugun() {
        val sunday = "2026-11-29"
        val r = EscapeAdvisor.build(
            ankaraLat, ankaraLon, listOf(konya),
            listOf(weather(startDate = sunday), weather(startDate = sunday), weather(startDate = sunday))
        )
        val option = EscapeAdvisor.evaluate(r, TripFilter.WEEKEND, TripMode.SUN).options.first()
        assertEquals("Pazar", option.dayLabel)
    }

    @Test
    fun kar_karYagdiktanSonrakiGunesliGunSecilir() {
        // Cumartesi 12 cm kar yağıyor, pazar güneş açıyor
        val erciyesWeather = weather(
            code = 3, temp = -3.0, snowDepthM = 0.35,
            dailyCodes = listOf(3, 73, 0, 0, 0, 0, 0),
            snowfall = listOf(0.0, 12.0, 0.0, 0.0, 0.0, 0.0, 0.0)
        )
        val best = EscapeAdvisor.evaluate(result(erciyesWeather, weather()), TripFilter.WEEKEND, TripMode.SNOW)
            .options.first()
        assertEquals("Erciyes", best.destination.name)
        assertEquals("Pazar", best.dayLabel)
    }

    @Test
    fun kar_karsizYerlerListelenmez() {
        val e = EscapeAdvisor.evaluate(result(weather(), weather()), TripFilter.WEEKEND, TripMode.SNOW)
        assertTrue(e.options.isEmpty())
        assertTrue(
            EscapeAdvisor.headline("Ankara", TripFilter.WEEKEND, TripMode.SNOW, e)
                .contains("kayaklık kar görünmüyor")
        )
    }
}
