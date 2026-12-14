package com.example.superstroy.data.remote

import com.example.superstroy.data.di.NetworkModule.API_KEY
import com.example.superstroy.data.di.toNetworkError
import com.example.superstroy.data.remote.dto.DefectApi
import com.example.superstroy.data.remote.dto.DefectDto
import com.example.superstroy.data.remote.dto.SpeechResponse
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

/** Сетевой источник данных: оборачивает DefectApi и превращает ошибки в NetworkError. */
class DefectRemoteDataSource @Inject constructor(
    private val api: DefectApi
) {

    /** Загружает список дефектов с сервера. Бросает NetworkError при ошибке. */
    suspend fun fetchDefects(): List<DefectDto> {
        return try {
            api.getDefects()
        } catch (e: Exception) {
            throw e.toNetworkError()
        }
    }

    /** Создает дефект на сервере. @return созданный DTO. */
    suspend fun insertDefect(defect: DefectDto): DefectDto {
        return try {
            api.createDefect(defect = defect).first()
        } catch (e: Exception) {
            throw e.toNetworkError()
        }
    }

    /** Обновляет дефект на сервере по id. */
    suspend fun updateDefect(id: String, defect: DefectDto) {
        try {
            api.updateDefect( id = "eq.$id", defect = defect)
        } catch (e: Exception) {
            throw e.toNetworkError()
        }
    }

    /** Удаляет дефект на сервере по id. */
    suspend fun deleteDefect(id: String) {
        try {
            api.deleteDefect( id = "eq.$id")
        } catch (e: Exception) {
            throw e.toNetworkError()
        }
    }

    /** Отправляет аудио в Edge Function и возвращает распознанный текст. */
    suspend fun recognizeSpeech(file: File): SpeechResponse {
        val requestBody = file.asRequestBody("audio/mp4".toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("audio", file.name, requestBody)
        val response = api.recognizeSpeech(part)
        if (response.isSuccessful) {
            return response.body() ?: throw SpeechRecognitionException("Пустой ответ сервера")
        }
        val errorBody = response.errorBody()?.string() ?: "Пустой ответ"
        throw SpeechRecognitionException("Ошибка сервера ${response.code()}: $errorBody")
    }

}

/** Исключение при ошибке распознавания речи. */
class SpeechRecognitionException(message: String) : Exception(message)
