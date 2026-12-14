package com.example.superstroy.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.location.LocationListenerCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.location.LocationRequestCompat
import com.example.superstroy.domain.repository.GeoLocation
import com.example.superstroy.domain.repository.LocationProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.coroutines.resume

/** Реализация LocationProvider через LocationManager (GPS + Network). */
class LocationProviderImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : LocationProvider {

    /** Получает текущие координаты: сначала из кэша, затем запрашивает новые. */
    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): GeoLocation? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        if (!isAnyProviderEnabled(lm)) {
            Log.e("Location", "Геолокация выключена в настройках телефона")
            return null
        }
        return getCachedLocation(lm) ?: requestNewLocation(lm)
    }

    /** Проверяет, включён ли хотя бы один провайдер геолокации. */
    private fun isAnyProviderEnabled(lm: LocationManager): Boolean =
        lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

    /** Возвращает самую свежую координату из системного кэша или null. */
    @SuppressLint("MissingPermission")
    private fun getCachedLocation(lm: LocationManager): GeoLocation? = try {
        val locations = listOfNotNull(
            lm.getLastKnownLocation(LocationManager.GPS_PROVIDER),
            lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER),
            lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
        )
        val best = locations.maxByOrNull { it.time }
        if (best != null) {
            Log.d(
                "Location",
                "Из кэша (${best.provider}): ${best.latitude}, ${best.longitude}"
            )
        }
        best?.let { GeoLocation(it.latitude, it.longitude) }
    } catch (e: SecurityException) {
        null
    }

    /** Запрашивает новые координаты у GPS и Network параллельно с таймаутом. */
    @SuppressLint("MissingPermission")
    private suspend fun requestNewLocation(lm: LocationManager): GeoLocation? =
        withTimeoutOrNull(TIMEOUT_MS) {
            suspendCancellableCoroutine { cont ->
                val listener = object : LocationListenerCompat {
                    override fun onLocationChanged(location: Location) {
                        Log.d(
                            "Location",
                            "Новые координаты (${location.provider}): " +
                                    "${location.latitude}, ${location.longitude}"
                        )
                        if (cont.isActive) {
                            cont.resume(GeoLocation(location.latitude, location.longitude))
                        }
                    }
                }
                val request = buildLocationRequest()
                try {
                    enabledProviders(lm).forEach { provider ->
                        LocationManagerCompat.requestLocationUpdates(
                            lm,
                            provider,
                            request,
                            ContextCompat.getMainExecutor(context),
                            listener
                        )
                    }
                    cont.invokeOnCancellation {
                        LocationManagerCompat.removeUpdates(lm, listener)
                    }
                } catch (e: SecurityException) {
                    Log.e("Location", "Нет разрешения на геолокацию", e)
                    cont.resume(null)
                } catch (e: Exception) {
                    Log.e("Location", "Ошибка запроса координат", e)
                    cont.resume(null)
                }
            }
        }

    /** Создаёт запрос на высокоточное обновление координат. */
    private fun buildLocationRequest(): LocationRequestCompat =
        LocationRequestCompat.Builder(0L)
            .setMinUpdateIntervalMillis(0L)
            .setMinUpdateDistanceMeters(0f)
            .setQuality(LocationRequestCompat.QUALITY_HIGH_ACCURACY)
            .build()

    /** Возвращает список включённых провайдеров геолокации. */
    private fun enabledProviders(lm: LocationManager): List<String> = buildList {
        if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            add(LocationManager.GPS_PROVIDER)
        }
        if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            add(LocationManager.NETWORK_PROVIDER)
        }
    }

    private companion object {
        /** Таймаут ожидания новых координат, мс. */
        const val TIMEOUT_MS = 20_000L
    }
}
