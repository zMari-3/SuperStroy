package com.example.superstroy.domain.usecase

import com.example.superstroy.domain.model.DefectStatus
import com.example.superstroy.domain.repository.DefectRepository
import javax.inject.Inject

/** UseCase: смена статуса на CLOSED. */
class CloseDefectUseCase @Inject constructor(
    private val repository: DefectRepository
) {
    /** Меняет статус дефекта на CLOSED.
     * @param defectId ID дефекта.
     *
     * @return true при успехе. */
    suspend operator fun invoke(defectId: String): Boolean
    {
        return try {
            repository.changeStatus(defectId, DefectStatus.CLOSED)
            true
        } catch (e: Exception) {
            false
        }
    }
}
