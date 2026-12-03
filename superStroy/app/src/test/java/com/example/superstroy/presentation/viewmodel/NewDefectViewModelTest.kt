package com.example.superstroy.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.model.DefectStatus
import com.example.superstroy.domain.repository.FakeDefectRepository
import com.example.superstroy.domain.repository.FakeLocationProvider
import com.example.superstroy.domain.repository.FakePhotoStorage
import com.example.superstroy.domain.usecase.CreateDefectUseCase
import com.example.superstroy.domain.usecase.ParseVoiceCommandUseCase
import com.example.superstroy.domain.usecase.ValidateDefectUseCase
import io.mockk.coEvery
import io.mockk.mockk
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.fail

@OptIn(ExperimentalCoroutinesApi::class)
class NewDefectViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: NewDefectViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        val fakeRepo = FakeDefectRepository()
        val fakeLocation = FakeLocationProvider()
        val fakePhotoStorage = FakePhotoStorage()

        val savedState = SavedStateHandle(mapOf("voiceText" to "Трещина, Иванов, 20.05.2026"))

        viewModel = NewDefectViewModel(
            parseVoiceCommandUseCase = ParseVoiceCommandUseCase(),
            validateDefectUseCase = ValidateDefectUseCase(),
            createDefectUseCase = CreateDefectUseCase(
                repository = fakeRepo,
                locationProvider = fakeLocation,
                photoStorage = fakePhotoStorage
            ),
            savedStateHandle = savedState
        )
    }


    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun createDefect(
        id: String = "1",
        title: String = "Трещина",
        status: DefectStatus = DefectStatus.OPEN
    ) = Defect(
        id = id, title = title, description = null,
        responsible = "Иванов", term = LocalDate.now(),
        createdDate = LocalDateTime.now(),
        latitude = null, longitude = null, photoUrl = null,
        status = status
    )

    @Test
    fun `init разбирает голосовой текст на поля`() {
        assertEquals("Трещина", viewModel.title)
        assertEquals("Иванов", viewModel.responsible)
        assertEquals("20.05.2026", viewModel.term)
    }

    @Test
    fun `saveDefect with empty title sets error`() = runTest {
        viewModel.onTitleChange("")
        viewModel.saveDefect(onSuccess = { fail("Должно быть ошибка") })

        assertEquals("Название не может быть пустым", viewModel.errorMessage)
    }

    @Test
    fun `успешный вызов saveDefect вызывает onSuccess`() = runTest {
        var saved = false
        viewModel.saveDefect(onSuccess = { saved = true })
        advanceUntilIdle()
        assertTrue(saved)
    }

    @Test
    fun `saveDefectс валидными данными вызывающий onSuccess`() = runTest {
        val mockCreateUseCase = mockk<CreateDefectUseCase>()
        coEvery { mockCreateUseCase(any(), any(), any(), any()) } returns createDefect()

        // Пересоздаем ViewModel с моком
        val vm = NewDefectViewModel(
            parseVoiceCommandUseCase = ParseVoiceCommandUseCase(),
            validateDefectUseCase = ValidateDefectUseCase(),
            createDefectUseCase = mockCreateUseCase,
            savedStateHandle = SavedStateHandle(mapOf("voiceText" to "Трещина, Иванов, 20.05.2026"))
        )

        var successCalled = false
        vm.saveDefect { successCalled = true }
        advanceUntilIdle()

        assertTrue(successCalled)
    }
}
