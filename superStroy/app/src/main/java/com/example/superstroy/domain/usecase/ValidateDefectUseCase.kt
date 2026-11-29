package com.example.superstroy.domain.usecase

import javax.inject.Inject

/**
 * UseCase для валидации полей дефекта перед сохранением.
 * Проверяет, что обязательные поля не пустые.
 */
class ValidateDefectUseCase @Inject constructor() {
    /**
     * @return Result.success(Unit) если валидация прошла, иначе Result.failure с описанием ошибки.
     */
    operator fun invoke(title: String, responsible: String, term: String): Result<Unit> {
        return when {
            title.isBlank() -> Result.failure(IllegalArgumentException("Название не может быть пустым"))
            responsible.isBlank() -> Result.failure(IllegalArgumentException("Укажите ответственного"))
            term.isBlank() -> Result.failure(IllegalArgumentException("Укажите срок устранения"))
            else -> Result.success(Unit)
        }
    }
}
