package com.example.superstroy.domain.usecase

import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.model.DefectStatus
import com.example.superstroy.domain.repository.DefectRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** UseCase: получение дефектов с фильтром по статусу. */
class GetDefectsByStatusUseCase @Inject constructor(
    private val repository: DefectRepository
){
    /** Запускает поток получения дефектов с указанным статусом.
     * @param status Статутс дефекта.
     *
     * @return Flow со списком дефектов.
     */
    operator fun invoke(status: DefectStatus): Flow<List<Defect>>
    {
        return repository.getDefectByStatus(status)
    }
}
