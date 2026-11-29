package com.example.superstroy.domain.repository

/**
 * Координаты местоположения.
 * @property latitude Широта.
 * @property longitude Долгота.
 */
data class GeoLocation(
    val latitude: Double,
    val longitude: Double,
)

/**
 * Интерфейс для получения геолокации.
 * Скрывает детали работы с GPS за абстракцией, чтобы можно было подменить в тестах.
 */
interface LocationProvider {
    /**
     * Возвращает текущие координаты устройства.
     * @return [GeoLocation] или null, если GPS недоступен / нет разрешения.
     */
    suspend fun getCurrentLocation(): GeoLocation?
}
