package com.example.superstroy.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.model.DefectStatus
import com.example.superstroy.domain.repository.FakeDefectRepository
import com.example.superstroy.domain.repositoty.FakeLocationProvider
import com.example.superstroy.domain.repositoty.FakePhotoStorage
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
import java.time.format.DateTimeFormatter
import kotlin.test.assertEquals
import kotlin.test.fail

@OptIn(ExperimentalCoroutinesApi::class)
class NewDefectViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: NewDefectViewModel
    private val fakeLocation = FakeLocationProvider()
    private val fakePhotoStorage = FakePhotoStorage()
    private val fakeRepo = FakeDefectRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        val voiceJson = """{"rawText":"Трещина ответственный Иванов срок 20 мая"}"""
        val savedState = SavedStateHandle(mapOf("voiceJson" to voiceJson))

        viewModel = NewDefectViewModel(
            validateDefectUseCase = ValidateDefectUseCase(),
            createDefectUseCase = CreateDefectUseCase(
                repository = fakeRepo,
                photoStorage = fakePhotoStorage
            ),
            locationProvider = fakeLocation,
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

        val month = 5
        val year = if (month < LocalDate.now().monthValue) LocalDate.now().year + 1 else LocalDate.now().year
        val expected = LocalDate.of(year, month, 20)
            .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))

        assertEquals(expected, viewModel.term)
    }

    @Test
    fun `saveDefect with empty title sets error`() = runTest {
        viewModel.onTitleChange("")
        viewModel.saveDefect(onSuccess = { fail("Должна быть ошибка") })

        assertEquals("Название не может быть пустым", viewModel.errorMessage)
    }

    @Test
    fun `успешный вызов saveDefect вызывает onSuccess`() = runTest(testDispatcher) {
        var saved = false
        viewModel.saveDefect(onSuccess = { saved = true })
        advanceUntilIdle()
        assertTrue(saved)
    }

    @Test
    fun `saveDefectс валидными данными вызывающий onSuccess`() = runTest(testDispatcher) {
        val mockCreateUseCase = mockk<CreateDefectUseCase>()
        coEvery {
            mockCreateUseCase(any(), any(), any(), any(), any(), any())
        } returns createDefect()

        // Пересоздаем ViewModel с моком
        val vm = NewDefectViewModel(
            validateDefectUseCase = ValidateDefectUseCase(),
            createDefectUseCase = mockCreateUseCase,
            savedStateHandle = SavedStateHandle(
                mapOf("voiceJson" to """{"rawText":"Трещина ответственный Иванов срок 20 мая"}""")
            ),
            locationProvider = fakeLocation
        )

        var successCalled = false
        vm.saveDefect { successCalled = true }
        advanceUntilIdle()

        assertTrue(successCalled)
    }
}
