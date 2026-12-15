package com.example.superstroy.presentation.screens

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import com.example.superstroy.domain.repository.FakeDefectRepository
import com.example.superstroy.domain.usecase.CloseDefectUseCase
import com.example.superstroy.presentation.viewmodel.CloseDefectViewModel
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test

class CloseDefectScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `closeButtonTriggersConfirmation`() {
        val viewModel = CloseDefectViewModel(
            closeDefectUseCase = mockk(relaxed = true),
            getDefectByIdUseCase = mockk(relaxed = true), // <-- добавить
            savedStateHandle = SavedStateHandle(mapOf("defectId" to "1"))
        )

        var closed = false
        composeRule.setContent {
            CloseDefectScreen(
                onBackClick = {},
                onCloseSuccess = { closed = true },
                viewModel = viewModel // ✅ Передаём ViewModel явно
            )
        }
        composeRule.onNodeWithText("Дефект устранен?").assertExists()
        composeRule.onNodeWithText("Закрыть дефект").performClick()
    }
}
