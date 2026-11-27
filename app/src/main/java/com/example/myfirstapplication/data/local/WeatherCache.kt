package com.example.myfirstapplication.data.local

import android.content.Context
import com.example.myfirstapplication.data.model.WeatherResponse
import com.google.gson.Gson
import java.util.Locale

/**
 * Son alınan hava durumunu cihazda saklar: internet yokken boş ekran yerine
 * en son bilinen havayı gösterebilmek için. Her konum ayrı tutulur.
 */
class WeatherCache private constructor(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences("weather_cache", Context.MODE_PRIVATE)
    private val gson = Gson()

    private data class Entry(val savedAt: Long, val weather: WeatherResponse)

    fun save(lat: Double, lon: Double, weather: WeatherResponse) {
        val json = gson.toJson(Entry(System.currentTimeMillis(), weather))
        prefs.edit().putString(key(lat, lon), json).apply()
    }

    /** Kayıtlı hava ve kaydedildiği an (ms); yoksa null */
    fun load(lat: Double, lon: Double): Pair<WeatherResponse, Long>? {
        val json = prefs.getString(key(lat, lon), null) ?: return null
        return try {
            val entry = gson.fromJson(json, Entry::class.java)
            entry.weather to entry.savedAt
        } catch (e: Exception) {
            null
        }
    }

    // ~1 km'ye yuvarla: GPS'in küçük oynamaları aynı kayda denk gelsin
    private fun key(lat: Double, lon: Double) =
        String.format(Locale.US, "%.2f,%.2f", lat, lon)

    companion object {
        @Volatile
        private var instance: WeatherCache? = null

        fun get(context: Context): WeatherCache =
            instance ?: synchronized(this) {
                instance ?: WeatherCache(context).also { instance = it }
            }
    }
}
