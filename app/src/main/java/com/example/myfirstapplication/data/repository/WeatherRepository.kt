package com.example.myfirstapplication.data.repository

import com.example.myfirstapplication.data.local.WeatherCache
import com.example.myfirstapplication.data.model.Forecast
import com.example.myfirstapplication.data.remote.ApiClient
import com.example.myfirstapplication.data.remote.WeatherApi
import kotlin.coroutines.cancellation.CancellationException

class WeatherRepository(
    private val cache: WeatherCache,
    private val api: WeatherApi = ApiClient.weatherApi
) {
    /**
     * Önce internetten dener, başarılıysa kaydeder.
     * İnternet yoksa (ya da sunucu hata verirse) cihazdaki son kaydı döner.
     * İkisi de yoksa hata.
     */
    suspend fun getForecast(lat: Double, lon: Double): Result<Forecast> {
        return try {
            val weather = api.getForecast(lat, lon)
            cache.save(lat, lon, weather)
            Result.success(Forecast(weather, System.currentTimeMillis(), isCached = false))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cached = cache.load(lat, lon)
            if (cached != null) {
                Result.success(Forecast(cached.first, cached.second, isCached = true))
            } else {
                Result.failure(e)
            }
        }
    }
}
