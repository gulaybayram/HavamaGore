package com.example.myfirstapplication.data.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    val current: CurrentWeather,
    val daily: DailyWeather,
    val hourly: HourlyWeather? = null   // yalnızca detay ekranı isteğinde gelir
)

data class CurrentWeather(
    val time: String? = null,   // "2026-11-27T11:15" (yerel saat)
    @SerializedName("temperature_2m") val temperature: Double,
    @SerializedName("apparent_temperature") val feelsLike: Double,
    @SerializedName("weather_code") val weatherCode: Int,
    @SerializedName("wind_speed_10m") val windSpeed: Double,
    @SerializedName("precipitation") val precipitation: Double,
    @SerializedName("is_day") val isDay: Int,
    // Yalnızca "Nereye kaçsam?" isteğinde gelir, diğer ekranlarda null
    @SerializedName("snow_depth") val snowDepthM: Double? = null      // metre
)

data class DailyWeather(
    val time: List<String>,
    @SerializedName("temperature_2m_max") val tempMax: List<Double>,
    @SerializedName("temperature_2m_min") val tempMin: List<Double>,
    @SerializedName("precipitation_probability_max") val rainProbability: List<Int?>,
    @SerializedName("weather_code") val weatherCode: List<Int>,
    // Yalnızca "Nereye kaçsam?" isteğinde gelir, diğer ekranlarda null
    @SerializedName("snowfall_sum") val snowfallCm: List<Double?>? = null,
    @SerializedName("apparent_temperature_max") val feelsMax: List<Double?>? = null,
    @SerializedName("apparent_temperature_min") val feelsMin: List<Double?>? = null,
    @SerializedName("wind_speed_10m_max") val windMax: List<Double?>? = null
)

data class HourlyWeather(
    val time: List<String>,
    @SerializedName("temperature_2m") val temperature: List<Double>,
    @SerializedName("weather_code") val weatherCode: List<Int>,
    @SerializedName("precipitation_probability") val rainProbability: List<Int?>,
    @SerializedName("is_day") val isDay: List<Int>
)
