package com.example.superstroy.presentation.mapper

import com.example.superstroy.data.di.NetworkError
import org.junit.Assert.assertEquals
import org.junit.Test

class ErrorMapperTest {

    @Test
    fun `NoConnection с корректным сообщением`() {
        assertEquals(
            "Нет подключения к интернету. Проверьте сеть и попробуйте снова.",
            NetworkError.NoConnection.toUserMessage()
        )
    }

    @Test
    fun `Timeout с корректным сообщением`() {
        assertEquals(
            "Сервер не отвечает. Попробуйте позже.",
            NetworkError.Timeout.toUserMessage()
        )
    }

    @Test
    fun `ServerError с корректным сообщением`() {
        assertEquals(
            "Ошибка на сервере (500). Мы уже работаем над этим.",
            NetworkError.ServerError(500, null).toUserMessage()
        )
    }

    @Test
    fun `ClientError с корректным сообщением`() {
        assertEquals(
            "Ошибка запроса (400). Проверьте введенные данные.",
            NetworkError.ClientError(400, null).toUserMessage()
        )
    }

    @Test
    fun `Unknown с корректным сообщением`() {
        assertEquals(
            "Произошла неизвестная ошибка. Попробуйте еще раз.",
            NetworkError.Unknown(Exception()).toUserMessage()
        )
    }
}
