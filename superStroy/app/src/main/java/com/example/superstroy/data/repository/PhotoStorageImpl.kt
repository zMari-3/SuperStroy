package com.example.superstroy.data.repository

import android.content.Context
import android.net.Uri
import com.example.superstroy.data.di.NetworkModule.API_KEY
import com.example.superstroy.data.remote.dto.DefectApi
import com.example.superstroy.domain.repository.PhotoStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.util.UUID
import javax.inject.Inject

/** Реализация PhotoStorage через FileProvider + файловую систему. */
class PhotoStorageImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: DefectApi
): PhotoStorage {

    /** Копирует фото из URI в приватную папку приложения и возвращает путь. */
    override suspend fun savePhotoToLocal(uri: String): String = withContext(Dispatchers.IO) {
        // Возвращаем путь (или сохраняем копию)

        val sourceUri = Uri.parse(uri)
        val fileName = "defect_photo_${UUID.randomUUID()}.jpg"
        val destinationFile = File(context.filesDir, fileName)

        try {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destinationFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            destinationFile.absolutePath
        } catch (e: Exception) {
            // Если не удалось скопировать, возвращаем исходный путь
            uri
        }
    }

    /** Загружает фото в облако ( Supabase Storage). */
    override suspend fun savePhotoToCloud(path: String): String = withContext(Dispatchers.IO) {
        try {
            val file = File(path)
            if (!file.exists()) return@withContext ""

            val fileName = file.name
            val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())

            // Отправляем файл в Supabase Storage
            val response = api.uploadPhoto(
                apiKey = API_KEY,
                bearerToken = "Bearer $API_KEY",
                fileName = fileName,
                file = requestBody
            )

            if (response.isSuccessful) {
                // Возвращаем публичный URL фото
                val projectUrl = "https://aqmvyfkpbvyrukuxniup.supabase.co"
                "$projectUrl/storage/v1/object/public/defect-photos/$fileName"
            } else {
                "Ошибка загрузки"
            }
        } catch (e: Exception) {
            "Ошибка сети или файла"
        }
    }
}




