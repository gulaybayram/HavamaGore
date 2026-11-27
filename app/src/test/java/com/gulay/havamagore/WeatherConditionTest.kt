package com.gulay.havamagore

import com.gulay.havamagore.ui.util.WeatherAdvisor
import com.gulay.havamagore.ui.util.WeatherCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** WMO hava kodlarının doğru duruma çevrilmesi ve tavsiye metinleri */
class WeatherConditionTest {

    @Test
    fun wmoKodlari_dogruDurumaCevrilir() {
        assertEquals(WeatherCondition.CLEAR, WeatherCondition.fromCode(0))
        assertEquals(WeatherCondition.CLOUDY, WeatherCondition.fromCode(3))
        assertEquals(WeatherCondition.FOG, WeatherCondition.fromCode(45))
        assertEquals(WeatherCondition.RAIN, WeatherCondition.fromCode(61))
        assertEquals(WeatherCondition.RAIN, WeatherCondition.fromCode(81))   // sağanak
        assertEquals(WeatherCondition.SNOW, WeatherCondition.fromCode(73))
        assertEquals(WeatherCondition.SNOW, WeatherCondition.fromCode(86))   // kar sağanağı
        assertEquals(WeatherCondition.STORM, WeatherCondition.fromCode(95))
    }

    @Test
    fun bilinmeyenKod_bulutluSayilir() {
        assertEquals(WeatherCondition.CLOUDY, WeatherCondition.fromCode(42))
    }

    @Test
    fun tavsiye_firtinaHerSeydenOnceGelir() {
        val text = WeatherAdvisor.advice(WeatherCondition.STORM, feelsLike = 20.0, rainProbability = 90, windSpeed = 60.0)
        assertTrue(text.contains("fırtına"))
    }

    @Test
    fun tavsiye_yuksekYagisIhtimalindeSemsiye() {
        val text = WeatherAdvisor.advice(WeatherCondition.CLOUDY, feelsLike = 15.0, rainProbability = 70, windSpeed = 5.0)
        assertTrue(text.contains("Şemsiye"))
    }

    @Test
    fun tavsiye_dondurucuSoguk() {
        val text = WeatherAdvisor.advice(WeatherCondition.CLEAR, feelsLike = -5.0, rainProbability = 0, windSpeed = 5.0)
        assertTrue(text.contains("Buz gibi"))
    }
}
