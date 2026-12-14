package com.example.superstroy.presentation.screens

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import com.example.superstroy.domain.repository.FakeDefectRepository
import com.example.superstroy.domain.repository.FakeLocationProvider
import com.example.superstroy.domain.repository.FakePhotoStorage
import com.example.superstroy.domain.usecase.CreateDefectUseCase
import com.example.superstroy.domain.usecase.ParseVoiceCommandUseCase
import com.example.superstroy.domain.usecase.ValidateDefectUseCase
import com.example.superstroy.presentation.viewmodel.NewDefectViewModel
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class NewDefectScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createViewModel(): NewDefectViewModel {
        return NewDefectViewModel(
            parseVoiceCommandUseCase = ParseVoiceCommandUseCase(),
            validateDefectUseCase = ValidateDefectUseCase(),
            createDefectUseCase = CreateDefectUseCase(
                repository = FakeDefectRepository(),
                locationProvider = FakeLocationProvider(),
                photoStorage = FakePhotoStorage()
            ),
            savedStateHandle = SavedStateHandle(mapOf("voiceText" to ""))
        )
    }

    @Test
    fun newDefectShowsAllFields() {
        val vm = createViewModel()
        composeRule.setContent {
            NewDefectScreen(onBackClick = {}, onSaveClick = {}, viewModel = vm)
        }
        composeRule.onNodeWithText("Название").assertExists()
        composeRule.onNodeWithText("Ответственный").assertExists()
    }

    @Test
    fun `saveWithEmptyTitleShowsError`() {
        val vm = createViewModel()
        composeRule.setContent {
            NewDefectScreen(
                onBackClick = {},
                onSaveClick = {},
                viewModel = vm
            )
        }

        composeRule.onNodeWithText("Сохранить").performClick()
        composeRule.waitForIdle()

        assertEquals("Название не может быть пустым", vm.errorMessage)

    }
}
