package com.example.superstroy.domain.repository

/**
 * Интерфейс для работы с фотографиями.
 * Разделяет сохранение во внутреннюю память и загрузку в облако.
 */
interface PhotoStorage {
    /** Сохраняет фото из временного URI в приватную папку приложения. */
    suspend fun savePhotoToLocal(uri: String): String

    /** Загружает фото в облачное хранилище (Supabase Storage). */
    suspend fun savePhotoToCloud(path: String): String?
}
