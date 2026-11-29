package com.example.superstroy.data.di

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Sealed-класс сетевых ошибок.
 * Позволяет типизировать ошибки сети, чтобы UI показывал разный текст.
 */
sealed class NetworkError : Exception() {

    /** Нет подключения к интернету (UnknownHostException или IOException). */
    data object NoConnection : NetworkError()

    /** Таймаут запроса (SocketTimeoutException). */
    data object Timeout : NetworkError()

    /** Ошибка клиента (HTTP 4xx). Например, неверные данные или нет прав. */
    data class ClientError(val code: Int, override val message: String?) : NetworkError()

    /** Ошибка сервера (HTTP 5xx). Сервер недоступен или упал. */
    data class ServerError(val code: Int, override val message: String?) : NetworkError()

    /** Неизвестная ошибка (не подошла ни под одну категорию). */
    data class Unknown(override val cause: Throwable) : NetworkError()
}

/** Функция-расширение для преобразования любого исключения в NetworkError. */
fun Throwable.toNetworkError(): NetworkError = when (this) {
    is UnknownHostException -> NetworkError.NoConnection
    is SocketTimeoutException -> NetworkError.Timeout
    is HttpException -> {
        val code = code()
        val errorBody = response()?.errorBody()?.string()
        if (code in 400..499) NetworkError.ClientError(code, errorBody)
        else NetworkError.ServerError(code, errorBody)
    }
    is IOException -> NetworkError.NoConnection // Другие проблемы с сетью
    else -> NetworkError.Unknown(this)
}
