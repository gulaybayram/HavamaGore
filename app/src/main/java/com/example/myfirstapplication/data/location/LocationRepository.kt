package com.example.myfirstapplication.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.example.myfirstapplication.data.model.FavoriteCity
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.round
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** Konum isteğinin sonucu: ekranda doğru mesajı göstermek için */
enum class LocationStatus { OK, NO_PERMISSION, SERVICES_OFF, NOT_FOUND }

/** Kullanıcının konumu. isDefault = GPS alınamadı, varsayılan şehir gösteriliyor. */
data class UserLocation(
    val city: FavoriteCity,
    val isDefault: Boolean
)

/**
 * Uygulama genelinde tek konum kaynağı. Ana sayfa da "Nereye kaçsam?" ekranı da
 * buradan okur, böylece konum bir kez alınır.
 */
class LocationRepository private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val client = LocationServices.getFusedLocationProviderClient(appContext)

    private val _location = MutableStateFlow(UserLocation(DEFAULT_CITY, isDefault = true))
    val location: StateFlow<UserLocation> = _location.asStateFlow()

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            appContext, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    /** Konumu günceller. Başarısızsa varsayılan şehir kalır, sebebi döner. */
    suspend fun refresh(): LocationStatus {
        if (!hasPermission()) return LocationStatus.NO_PERMISSION
        if (!isLocationEnabled()) return LocationStatus.SERVICES_OFF

        // 1) Taze konum iste (önbellekteki eski konumu kabul etme): emülatörde konum
        //    değiştirildiğinde ya da şehir değiştirdiğinde eski şehir gelmesin.
        // 2) Olmazsa pil dostu yöntem, son 1 dakikadaki konum da olur.
        // 3) O da olmazsa son bilinen konum.
        val loc = withTimeoutOrNull(8_000) {
            currentLocation(Priority.PRIORITY_HIGH_ACCURACY, maxAgeMs = 0)
        } ?: withTimeoutOrNull(5_000) {
            currentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, maxAgeMs = 60_000)
        } ?: lastKnownLocation() ?: return LocationStatus.NOT_FOUND

        // ~1 km hassasiyet hava durumu için fazlasıyla yeterli
        val lat = round(loc.latitude * 100) / 100
        val lon = round(loc.longitude * 100) / 100
        val name = cityName(lat, lon) ?: "Konumum"

        _location.value = UserLocation(FavoriteCity(name, lat, lon), isDefault = false)
        return LocationStatus.OK
    }

    private fun isLocationEnabled(): Boolean {
        val lm = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return LocationManagerCompat.isLocationEnabled(lm)
    }

    @SuppressLint("MissingPermission") // izin refresh() içinde kontrol ediliyor
    private suspend fun currentLocation(
        priority: Int,
        maxAgeMs: Long
    ): Location? = suspendCancellableCoroutine { cont ->
        val cts = CancellationTokenSource()
        cont.invokeOnCancellation { cts.cancel() }

        fun finish(location: Location?) {
            if (cont.isActive) cont.resume(location)
        }

        try {
            val request = CurrentLocationRequest.Builder()
                .setPriority(priority)
                .setMaxUpdateAgeMillis(maxAgeMs)
                .build()
            client.getCurrentLocation(request, cts.token)
                .addOnSuccessListener { finish(it) }
                .addOnFailureListener { finish(null) }
        } catch (e: SecurityException) {
            finish(null)
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun lastKnownLocation(): Location? = suspendCancellableCoroutine { cont ->
        fun finish(location: Location?) {
            if (cont.isActive) cont.resume(location)
        }
        try {
            client.lastLocation
                .addOnSuccessListener { finish(it) }
                .addOnFailureListener { finish(null) }
        } catch (e: SecurityException) {
            finish(null)
        }
    }

    /** Koordinattan il adı (ör. "Bursa"). Bulunamazsa null. */
    private suspend fun cityName(lat: Double, lon: Double): String? =
        withContext(Dispatchers.IO) {
            if (!Geocoder.isPresent()) return@withContext null
            try {
                val geocoder = Geocoder(appContext, Locale.forLanguageTag("tr-TR"))
                @Suppress("DEPRECATION") // yeni API yalnızca Android 13+, bu her sürümde çalışır
                val address = geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                    ?: return@withContext null
                // Türkiye'de adminArea = il (Bursa). Başka ülkelerde adminArea eyalet olur
                // (California), orada şehir adı locality'de (Mountain View).
                if (address.countryCode == "TR") {
                    address.adminArea ?: address.locality ?: address.subAdminArea
                } else {
                    address.locality ?: address.subAdminArea ?: address.adminArea
                }
            } catch (e: Exception) {
                null
            }
        }

    companion object {
        /** GPS izni verilmezse ya da konum alınamazsa gösterilen şehir */
        val DEFAULT_CITY = FavoriteCity("Bursa", 40.1826, 29.0665)

        @Volatile
        private var instance: LocationRepository? = null

        fun get(context: Context): LocationRepository =
            instance ?: synchronized(this) {
                instance ?: LocationRepository(context).also { instance = it }
            }
    }
}
