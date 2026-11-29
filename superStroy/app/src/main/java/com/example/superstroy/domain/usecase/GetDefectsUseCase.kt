package com.example.superstroy.domain.usecase

import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.repository.DefectRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * UseCase для получения списка дефектов.
 * Инкапсулирует бизнес-логику получения данных, делегируя вызов репозиторию.
 */
class GetDefectsUseCase@Inject constructor(
    private val repository: DefectRepository
) {
    /**
     * Запускает поток получения дефектов.
     * @return Flow со списком дефектов.
     */
    operator fun invoke(): Flow<List<Defect>>
    {
        return repository.getDefects()
    }
}
