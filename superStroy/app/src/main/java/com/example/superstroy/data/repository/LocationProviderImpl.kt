package com.example.superstroy.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.Looper
import android.util.Log
import androidx.core.location.LocationListenerCompat
import androidx.core.location.LocationManagerCompat
import com.example.superstroy.domain.repository.GeoLocation
import com.example.superstroy.domain.repository.LocationProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.coroutines.resume
import androidx.core.content.ContextCompat
import androidx.core.location.LocationRequestCompat

/** Реализация LocationProvider через LocationManager (GPS).
 * @param context Context.
 *
 * @return LocationProvider .
 * */
class LocationProviderImpl @Inject constructor (
    @ApplicationContext private val context: Context
): LocationProvider {

    /** Получает текущие координаты через LocationManager или null при ошибке. */
    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): GeoLocation? {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

        val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        Log.d("Location", "GPS enabled: $isGpsEnabled, Network enabled: $isNetworkEnabled")

        if (!isGpsEnabled && !isNetworkEnabled) {
            Log.e("Location", "ВЫХОД: Геолокация полностью выключена в настройках телефона")
            return null
        }

        // 1. Проверяем кэш (среди всех провайдеров)
        val cachedLocation = getBestLastKnownLocation(locationManager)
        if (cachedLocation != null) {
            Log.d("Location", "Взято из кэша (${cachedLocation.provider}): ${cachedLocation.latitude}, ${cachedLocation.longitude}")
            return GeoLocation(cachedLocation.latitude, cachedLocation.longitude)
        }

        Log.d("Location", "Кэш пуст, запускаем поиск (GPS + Network)...")

        // 2. Слушаем GPS и Network одновременно (таймаут 20 секунд)
        return withTimeoutOrNull(20000L) {
            suspendCancellableCoroutine { cont ->
                val listener = object : LocationListenerCompat {
                    override fun onLocationChanged(location: Location) {
                        Log.d("Location", "Получены новые координаты (${location.provider}): ${location.latitude}, ${location.longitude}")
                        if (cont.isActive) {
                            cont.resume(GeoLocation(location.latitude, location.longitude))
                        }
                    }
                    // Остальные методы (onStatusChanged и т.д.) уже реализованы по умолчанию в Compat-версии,
                    // поэтому их переопределять не нужно.
                }

                try {
                    // Создаём объект запроса с нужными параметрами
                    val locationRequest = LocationRequestCompat.Builder(0L) // интервал обновлений 0 мс (как можно чаще)
                        .setMinUpdateIntervalMillis(0L)       // минимальный интервал между обновлениями
                        .setMinUpdateDistanceMeters(0f)      // минимальное расстояние между обновлениями (0 = любое)
                        .setQuality(LocationRequestCompat.QUALITY_HIGH_ACCURACY) // высокоточный режим
                        .build()

                    // Запрашиваем у GPS (если включен)
                    if (isGpsEnabled) {
                        LocationManagerCompat.requestLocationUpdates(
                            locationManager,
                            LocationManager.GPS_PROVIDER,
                            locationRequest,
                            ContextCompat.getMainExecutor(context), // используем главный executor
                            listener
                        )
                    }
                    // Параллельно запрашиваем у Network (работает в помещении)
                    if (isNetworkEnabled) {
                        LocationManagerCompat.requestLocationUpdates(
                            locationManager,
                            LocationManager.NETWORK_PROVIDER,
                            locationRequest,
                            ContextCompat.getMainExecutor(context),
                            listener
                        )
                    }

                    // Отписываемся от обновлений, когда корутина завершится
                    cont.invokeOnCancellation {
                        LocationManagerCompat.removeUpdates(locationManager, listener)
                    }
                } catch (e: SecurityException) {
                    Log.e("Location", "ВЫХОД: Нет разрешения на геолокацию (SecurityException)")
                    cont.resume(null)
                } catch (e: Exception) {
                    Log.e("Location", "ВЫХОД: Ошибка ${e.message}")
                    cont.resume(null)
                }
            }
        } ?: run {
            Log.e("Location", "ВЫХОД: Таймаут 20 секунд истек, координаты не получены")
            null
        }
    }

    /** Ищет самую свежую координату в системном кэше среди всех провайдеров. */
    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(locationManager: LocationManager): Location? {
        return try {
            val locations = listOfNotNull(
                locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER),
                locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER),
                locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
            )
            // Возвращаем самое свежее по времени
            locations.maxByOrNull { it.time }
        } catch (e: SecurityException) {
            null
        }
    }
}
