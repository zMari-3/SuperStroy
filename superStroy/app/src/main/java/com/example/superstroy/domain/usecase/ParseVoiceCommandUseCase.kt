package com.example.superstroy.domain.usecase

import javax.inject.Inject

/**
 * Результат парсинга голосовой команды.
 * @property title Название дефекта.
 * @property responsible Ответственный.
 * @property term Срок.
 */
data class ParsedCommand(
    val title: String,
    val responsible: String,
    val term: String
)

/**
 * UseCase для парсинга текста, распознанного из голоса.
 * Разбивает строку формата "Название, Ответственный, Срок" на отдельные поля.
 */
class ParseVoiceCommandUseCase @Inject constructor()
{
    /**
     * @param text Строка, распознанная из голоса.
     * @return [ParsedCommand] или null, если строка пустая.
     */

    operator fun invoke(text: String): ParsedCommand?
    {
        if (text.isBlank()) return null
        //Парсим строку
        return try {
            val parts = text.split(",").map { it.trim() }

            val title = parts.getOrNull(0) ?: ""
            val responsible = parts.getOrNull(1) ?: ""
            val term = parts.getOrNull(2) ?: ""

            ParsedCommand(title, responsible, term)
        } catch (e: Exception) {
            null
        }

    }
}
