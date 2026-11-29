package com.example.superstroy.domain.usecase

import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.repository.DefectRepository
import javax.inject.Inject

/** UseCase: обновление существующего дефекта. */
class UpdateDefectUseCase @Inject constructor(
    private val repository: DefectRepository
) {
    /** Обновляет дефект в репозитории.
     * @param defect Обьект модели дефекта.
     *
     * @return true при успехе. */
    suspend operator fun invoke(defect: Defect): Boolean {
        return try {
            repository.update(defect)
            true
        } catch (e: Exception) {
            false
        }
    }
}
