package com.example.superstroy.domain.repository

/** Интерфейс записи аудио. */
interface AudioRecorder {
    /** Начинает запись звука через микрофон. */
    fun startRecording()
    /** Останавливает запись и возвращает файл или null при ошибке. */
    fun stopRecording(): String
}
