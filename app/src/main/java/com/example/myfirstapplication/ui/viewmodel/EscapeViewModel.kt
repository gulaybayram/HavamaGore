package com.example.myfirstapplication.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstapplication.data.DestinationData
import com.example.myfirstapplication.data.location.LocationRepository
import com.example.myfirstapplication.data.repository.EscapeRepository
import com.example.myfirstapplication.ui.util.EscapeAdvisor
import com.example.myfirstapplication.ui.util.EscapeResult
import com.example.myfirstapplication.ui.util.TripFilter
import com.example.myfirstapplication.ui.util.TripMode
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface EscapeUiState {
    data object Loading : EscapeUiState
    data class Success(val result: EscapeResult) : EscapeUiState
    data class Error(val message: String) : EscapeUiState
    /** Konumun yakınında önerilecek yer yok (ör. yurt dışındasın) */
    data object NoRoutes : EscapeUiState
}

class EscapeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = EscapeRepository()
    // Ana sayfada alınan konum (GPS yoksa varsayılan şehir)
    private val origin = LocationRepository.get(application).location.value.city
    // Tüm Türkiye listesinden yalnızca bu konumdan ulaşılabilir olanlar
    private val destinations =
        EscapeAdvisor.candidates(origin.latitude, origin.longitude, DestinationData.all)

    private val _uiState = MutableStateFlow<EscapeUiState>(EscapeUiState.Loading)
    val uiState: StateFlow<EscapeUiState> = _uiState.asStateFlow()

    private val _filter = MutableStateFlow(TripFilter.DAY)
    val filter: StateFlow<TripFilter> = _filter.asStateFlow()

    private val _mode = MutableStateFlow(TripMode.SUN)
    val mode: StateFlow<TripMode> = _mode.asStateFlow()

    val originName: String get() = origin.name

    init {
        load()
    }

    fun setFilter(filter: TripFilter) {
        _filter.value = filter
    }

    // Mod değişince yeni istek gerekmez: aynı veri farklı puanlanır
    fun setMode(mode: TripMode) {
        _mode.value = mode
    }

    fun retry() = load()

    private fun load() {
        if (destinations.isEmpty()) {
            _uiState.value = EscapeUiState.NoRoutes
            return
        }
        viewModelScope.launch {
            _uiState.value = EscapeUiState.Loading
            val points = EscapeAdvisor.points(origin.latitude, origin.longitude, destinations)
            repository.fetch(points).fold(
                onSuccess = {
                    _uiState.value = EscapeUiState.Success(
                        EscapeAdvisor.build(origin.latitude, origin.longitude, destinations, it)
                    )
                },
                onFailure = { e ->
                    _uiState.value = EscapeUiState.Error(
                        if (e is IOException) "İnternet bağlantını kontrol et."
                        else "Rotalar alınamadı."
                    )
                }
            )
        }
    }
}