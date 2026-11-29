package com.example.superstroy.domain.usecase

import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.repository.DefectRepository
import javax.inject.Inject

/** UseCase: получение одного дефекта по ID. */
class GetDefectByIdUseCase @Inject constructor(
    private val repository: DefectRepository
) {
    /** Получает дефект по id или null, если не найден. */
    suspend operator fun invoke(id: String): Defect?
    {
        return try{
            repository.getDefectById(id)
        }catch (e: Exception){
            null
        }
    }
}
