package com.example.superstroy.domain.usecase

import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.model.DefectStatus
import com.example.superstroy.domain.repository.DefectRepository
import com.example.superstroy.domain.repository.LocationProvider
import com.example.superstroy.domain.repository.PhotoStorage
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID
import javax.inject.Inject

/**
 * UseCase для создания нового дефекта.
 * Объединяет данные: сохраняет фото локально, получает GPS и формирует модель Defect.
 */
class CreateDefectUseCase @Inject constructor(
    private val repository: DefectRepository,
    private val locationProvider: LocationProvider,
    private val photoStorage: PhotoStorage
)
{
    /**
     * Создает и сохраняет новый дефект.
     *
     * @param title Название дефекта.
     * @param responsible ФИО ответственного.
     * @param term Срок устранения.
     * @param tempPhotoUri Временный URI фото (или null).
     * @return Созданный [Defect] или null при ошибке.
     */
    suspend operator fun invoke(
        title: String,
        responsible: String,
        term: LocalDate,
        tempPhotoUri: String?,
        latitude: Double?,
        longitude: Double?
    ): Defect?
    {
        return try {
            val localPhotoPath = if (!tempPhotoUri.isNullOrBlank()) {
                photoStorage.savePhotoToLocal(tempPhotoUri)
            } else {
                null
            }
            val location = locationProvider.getCurrentLocation()
            val defect = Defect(
                id = UUID.randomUUID().toString(),
                title = title,
                description = "",
                responsible = responsible,
                term = term,
                createdDate = LocalDateTime.now(),
                latitude = latitude,
                longitude = longitude,
                photoUrl = localPhotoPath,
                status = DefectStatus.OPEN
            )
            repository.insert(defect)
            defect
        }catch (e: Exception){
            null
        }
    }
}
