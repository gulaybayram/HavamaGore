package com.example.myfirstapplication.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstapplication.data.local.FavoritesStore
import com.example.myfirstapplication.data.local.WeatherCache
import com.example.myfirstapplication.data.location.LocationRepository
import com.example.myfirstapplication.data.location.LocationStatus
import com.example.myfirstapplication.data.location.UserLocation
import com.example.myfirstapplication.data.model.FavoriteCity
import com.example.myfirstapplication.data.repository.WeatherRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val store = FavoritesStore.get(application)
    private val locationRepo = LocationRepository.get(application)
    private val repository = WeatherRepository(WeatherCache.get(application))

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Konum kararı verilene kadar (izin soruluyor / GPS bekleniyor) hava durumu çekme,
    // yoksa önce Bursa yüklenip sonra gerçek konuma atlar.
    private val locationResolved = MutableStateFlow(false)
    private var permissionAsked = false

    init {
        viewModelScope.launch {
            combine(store.favorites, locationRepo.location, locationResolved) { favs, loc, ready ->
                Triple(favs, loc, ready)
            }.collectLatest { (favs, loc, ready) ->
                if (ready) load(favs, loc)
            }
        }

        if (locationRepo.hasPermission()) refreshLocation()
    }

    /** Ekran açılınca izin istenmeli mi? Döndürmede tekrar sormamak için yalnızca bir kez true. */
    fun shouldRequestPermission(): Boolean {
        if (permissionAsked || locationRepo.hasPermission()) return false
        permissionAsked = true
        return true
    }

    fun onPermissionResult(granted: Boolean) {
        if (granted) refreshLocation() else locationResolved.value = true
    }

    fun retry() {
        viewModelScope.launch { load(store.favorites.value, locationRepo.location.value) }
    }

    /** Aşağı çekip yenileme */
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            load(store.favorites.value, locationRepo.location.value)
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    private fun refreshLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLocating = true, locationMessage = null) }
            val status = locationRepo.refresh()   // başarısızsa varsayılan şehir kalır
            _uiState.update {
                it.copy(
                    isLocating = false,
                    locationMessage = when (status) {
                        LocationStatus.OK, LocationStatus.NO_PERMISSION -> null
                        LocationStatus.SERVICES_OFF ->
                            "Telefonun konum servisi kapalı. Açıp tekrar dene."
                        LocationStatus.NOT_FOUND ->
                            "Konum bulunamadı. Biraz sonra tekrar dene."
                    }
                )
            }
            locationResolved.value = true
        }
    }

    private suspend fun load(favorites: List<FavoriteCity>, location: UserLocation) {
        _uiState.update {
            it.copy(
                isLoading = true,
                hasError = false,
                location = location.city,
                isDefaultLocation = location.isDefault,
                // Konum değiştiyse eski şehrin havasını yeni adla gösterme
                myLocation = if (it.location == location.city) it.myLocation else null
            )
        }

        coroutineScope {
            val home = async {
                repository.getForecast(location.city.latitude, location.city.longitude)
            }
            val favs = favorites.map { city ->
                async { city to repository.getForecast(city.latitude, city.longitude) }
            }

            val homeResult = home.await()
            val favResults = favs.awaitAll()

            val homeForecast = homeResult.getOrNull()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    myLocation = homeForecast?.weather,
                    favorites = favResults.map { (city, result) ->
                        FavoriteWeather(city, result.getOrNull()?.weather)
                    },
                    hasError = homeResult.isFailure,
                    // Konumun ya da favorilerden biri kayıttan geldiyse çevrimdışıyız
                    isOffline = homeForecast?.isCached == true ||
                            favResults.any { (_, r) -> r.getOrNull()?.isCached == true },
                    updatedAt = homeForecast?.updatedAt
                )
            }
        }
    }
}
