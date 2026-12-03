package com.example.superstroy.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.model.DefectStatus
import com.example.superstroy.domain.usecase.GetDefectByIdUseCase
import com.example.superstroy.domain.usecase.UpdateDefectUseCase
import com.example.superstroy.domain.usecase.ValidateDefectUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class EditDefectViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var getUseCase: GetDefectByIdUseCase
    private lateinit var updateUseCase: UpdateDefectUseCase
    private lateinit var viewModel: EditDefectViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getUseCase = mockk()
        updateUseCase = mockk(relaxed = true)

        val defect = Defect("1",
            "Трещина",
            null,
            "Иванов",
            LocalDate.now(),
            LocalDateTime.now(),
            null,
            null,
            null,
            DefectStatus.OPEN)
        coEvery { getUseCase("1") } returns defect

        viewModel = EditDefectViewModel(
            getDefectByIdUseCase = getUseCase,
            updateDefectUseCase = updateUseCase,
            validateDefectUseCase = ValidateDefectUseCase(),
            savedStateHandle = SavedStateHandle(mapOf("defectId" to "1"))
        )
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `загржаем дефект в init`() = runTest {
        advanceUntilIdle()
        assertEquals("Трещина", viewModel.title)
    }

    @Test
    fun `сохранение изменений и вызов onSuccess`() = runTest {
        advanceUntilIdle()
        viewModel.onTitleChange("Новая трещина")
        coEvery { updateUseCase(any()) } returns true

        var success = false
        viewModel.saveChanges { success = true }
        advanceUntilIdle()

        assert(success)
        coVerify { updateUseCase(any()) }
    }

    @Test
    fun `saveChanges ошибка пустого названия`() = runTest {
        advanceUntilIdle()
        viewModel.onTitleChange("") // Очищаем название

        var success = false
        viewModel.saveChanges { success = true }
        advanceUntilIdle()

        assert(!success)
        assertEquals("Название не может быть пустым", viewModel.errorMessage)
    }
}
