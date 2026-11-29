package com.example.superstroy.data.remote.dto

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * REST API для работы с таблицей defects в Supabase.
 * Все запросы требуют API-ключ в заголовке apikey.
 */
interface DefectApi {
    /** Получает список всех дефектов с сервера. */
    @GET("rest/v1/defects")
    suspend fun getDefects(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearerToken: String,
        @Query("select") select: String = "*"
    ): List<DefectDto>

    /** Создает новый дефект на сервере. */
    @POST("rest/v1/defects")
    suspend fun createDefect(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearerToken: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body defect: DefectDto
    ): List<DefectDto>

    /** Загрузка файла в Supabase Storage */
    @POST("storage/v1/object/defect-photos/{fileName}")
    suspend fun uploadPhoto(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearerToken: String,
        @Path("fileName") fileName: String,
        @Body file: okhttp3.RequestBody
    ): Response<Unit>

    /** Обновляет существующий дефект (id передается как "eq.UUID"). */
    @PATCH("rest/v1/defects")
    suspend fun updateDefect(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearerToken: String,
        @Query("id") id: String, // Передаем "eq.UUID"
        @Body defect: DefectDto
    ): List<DefectDto>

    /** Удаляет дефект по id. */
    @DELETE("rest/v1/defects")
    suspend fun deleteDefect(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearerToken: String,
        @Query("id") id: String
    )

    /** Отправляет аудио в Edge Function для распознавания речи. */
    @Multipart
    @POST("functions/v1/recognize-speech")
    suspend fun recognizeSpeech(
        @Header("Authorization") bearerToken: String,
        @Part audio: MultipartBody.Part
    ): SpeechResponse
}
