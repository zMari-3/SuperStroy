package com.example.superstroy.data.di

import android.util.Log
import com.example.superstroy.BuildConfig
import com.example.superstroy.data.remote.dto.DefectApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Hilt-модуль для настройки Retrofit и OkHttp.
 * Добавляет перехватчик для API-ключа Supabase, логирование и таймауты.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val BASE_URL = "https://aqmvyfkpbvyrukuxniup.supabase.co/"
    const val API_KEY = "sb_publishable_Jc5pMDHzZI7iTY-3VW3L8w_vO6cF_6W"

    /** Настраивает OkHttp с авторизацией и логгером. */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }

        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("apikey", API_KEY)
                    .header("Authorization", "Bearer $API_KEY")
                    .build()

                // выводим Content-Type
                Log.d("HTTP", "URL: ${request.url}")
                Log.d("HTTP", "Content-Type: ${request.body?.contentType()}")

                chain.proceed(request)
            }
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    /** Создает Retrofit с JSON-конвертером и клиентом OkHttp. */
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        val json = Json { ignoreUnknownKeys = true }
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    /** Создает реализацию DefectApi из Retrofit. */
    @Provides
    @Singleton
    fun provideDefectApi(retrofit: Retrofit): DefectApi {
        return retrofit.create(DefectApi::class.java)
    }
}

