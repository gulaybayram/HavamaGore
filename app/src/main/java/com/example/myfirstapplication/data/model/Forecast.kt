package com.example.myfirstapplication.data.model

/**
 * Ekrana giden hava durumu + nereden geldiği.
 * isCached = internetten alınamadı, cihazdaki son kayıt gösteriliyor.
 */
data class Forecast(
    val weather: WeatherResponse,
    val updatedAt: Long,      // verinin alındığı an (ms)
    val isCached: Boolean
)
