package com.gulay.havamagore.ui.viewmodel

import com.gulay.havamagore.data.model.City

sealed interface CityUiState {
    data object Loading : CityUiState
    data class Success(val cities: List<City>) : CityUiState
    data class Empty(val query: String) : CityUiState
    data class Error(val message: String) : CityUiState
}