package com.example.myfirstapplication.ui.viewmodel

import com.example.myfirstapplication.data.location.LocationRepository
import com.example.myfirstapplication.data.model.FavoriteCity
import com.example.myfirstapplication.data.model.WeatherResponse

data class FavoriteWeather(
    val city: FavoriteCity,
    val weather: WeatherResponse?   // null = bu şehir yüklenemedi
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val location: FavoriteCity = LocationRepository.DEFAULT_CITY,
    val isDefaultLocation: Boolean = true,   // true = GPS yok, varsayılan şehir
    val isLocating: Boolean = false,         // konum aranıyor
    val locationMessage: String? = null,     // konum alınamadıysa sebebi
    val myLocation: WeatherResponse? = null,
    val favorites: List<FavoriteWeather> = emptyList(),
    val hasError: Boolean = false,
    val isOffline: Boolean = false,          // internet yok, kayıtlı veri gösteriliyor
    val updatedAt: Long? = null,             // gösterilen verinin alındığı an
    val isRefreshing: Boolean = false        // aşağı çekip yenileme sürüyor
)
