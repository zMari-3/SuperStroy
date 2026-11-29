package com.example.superstroy.domain.model

import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.uuid.ExperimentalUuidApi

/**
 * Доменная модель дефекта.
 *
 * Представляет собой запись о строительном дефекте с полной информацией.
 * Не зависит от Android SDK и используется во всех слоях приложения.
 *
 * @property id Уникальный идентификатор (UUID).
 * @property title Краткое название дефекта.
 * @property description Подробное описание (может быть null).
 * @property responsible ФИО ответственного за устранение.
 * @property term Плановый срок устранения.
 * @property createdDate Дата и время создания записи.
 * @property latitude Широта местоположения (может быть null, если GPS недоступен).
 * @property longitude Долгота местоположения (может быть null).
 * @property photoUrl Путь к локальному фото или URL в облаке.
 * @property status Текущий статус дефекта (OPEN / CLOSED).
 * @property isSynced Флаг синхронизации с сервером (true — отправлен, false — ожидает).
 */
data class Defect @OptIn(ExperimentalUuidApi::class) constructor(
    val id: String,
    val title: String,
    val description: String?,
    val responsible: String,
    val term: LocalDate,
    val createdDate: LocalDateTime,
    val latitude: Double?,
    val longitude: Double?,
    val photoUrl: String?,
    val status: DefectStatus,
    val isSynced: Boolean = false
)
/**
 * Перечисление статусов дефекта.
 */
enum class DefectStatus{
    OPEN,
    CLOSED
}
