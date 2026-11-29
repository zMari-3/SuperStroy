package com.example.superstroy.data.remote

import com.example.superstroy.data.di.NetworkModule.API_KEY
import com.example.superstroy.data.di.toNetworkError
import com.example.superstroy.data.remote.dto.DefectApi
import com.example.superstroy.data.remote.dto.DefectDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

/** Сетевой источник данных: оборачивает DefectApi и превращает ошибки в NetworkError. */
class DefectRemoteDataSource @Inject constructor(
    private val api: DefectApi
) {
    private val authHeader = "Bearer $API_KEY"

    /** Загружает список дефектов с сервера. Бросает NetworkError при ошибке. */
    suspend fun fetchDefects(): List<DefectDto> {
        return try {
            api.getDefects(API_KEY, authHeader)
        } catch (e: Exception) {
            throw e.toNetworkError()
        }
    }

    /** Создает дефект на сервере. @return созданный DTO. */
    suspend fun insertDefect(defect: DefectDto): DefectDto {
        return try {
            api.createDefect(API_KEY, authHeader, defect = defect).first()
        } catch (e: Exception) {
            throw e.toNetworkError()
        }
    }

    /** Обновляет дефект на сервере по id. */
    suspend fun updateDefect(id: String, defect: DefectDto) {
        try {
            api.updateDefect(API_KEY, authHeader, id = "eq.$id", defect = defect)
        } catch (e: Exception) {
            throw e.toNetworkError()
        }
    }

    /** Удаляет дефект на сервере по id. */
    suspend fun deleteDefect(id: String) {
        try {
            api.deleteDefect(API_KEY, authHeader, id = "eq.$id")
        } catch (e: Exception) {
            throw e.toNetworkError()
        }
    }

    /** Отправляет аудио в Edge Function и возвращает распознанный текст. */
    suspend fun recognizeSpeech(file: File): String {
        return try {
            val requestBody = file.asRequestBody("audio/m4a".toMediaType())
            val part = MultipartBody.Part.createFormData("audio", file.name, requestBody)
            val response = api.recognizeSpeech(authHeader, part)
            response.text
        } catch (e: Exception) {
            throw e.toNetworkError()
        }
    }
}
