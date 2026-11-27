package com.example.myfirstapplication.ui.viewmodel

import com.example.myfirstapplication.data.model.WeatherResponse

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(
        val weather: WeatherResponse,
        val updatedAt: Long,
        val isCached: Boolean     // true = internet yok, cihazdaki son kayıt
    ) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}