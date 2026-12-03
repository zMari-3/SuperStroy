package com.example.superstroy.presentation.viewmodel

import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.model.DefectStatus
import com.example.superstroy.domain.repository.FakeDefectRepository
import com.example.superstroy.domain.usecase.GetDefectsUseCase
import com.example.superstroy.domain.usecase.SearchDefectsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class DefectViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeDefectRepository
    private lateinit var viewModel: DefectViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeDefectRepository()
        viewModel = DefectViewModel(
            getDefectsUseCase = GetDefectsUseCase(fakeRepository),
            searchDefectsUseCase = SearchDefectsUseCase(fakeRepository)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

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
    fun `loadDefects приводит к выбросу содержимого`() = runTest {
        fakeRepository.setDefects(listOf(createDefect()))
        advanceUntilIdle() //ждем завершения всех корутин

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(1, state.defects.size)
    }

    @Test
    fun `Появляется ли сообщение при пустом списке`() = runTest {
        fakeRepository.setDefects(emptyList())
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.emptyMessage)
    }

    @Test
    fun `сетевая ошибка с errorMessage`() = runTest {
        fakeRepository.shouldReturnError = true
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.errorMessage)
    }

    @Test
    fun `фильтр OPEN показывает только открытые дефекты`() = runTest {
        fakeRepository.setDefects(listOf(
            createDefect("1", "Открытый", DefectStatus.OPEN),
            createDefect("2", "Закрытый", DefectStatus.CLOSED)
        ))
        advanceUntilIdle()

        viewModel.onFilterSelected("Открытые")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.defects.size)
        assertEquals(DefectStatus.OPEN, state.defects[0].status)
    }

    @Test
    fun `дефекты фильтров поисковых запросов`() = runTest {
        fakeRepository.setDefects(listOf(
            createDefect("1", "Трещина в стене"),
            createDefect("2", "Протечка крыши")
        ))
        advanceUntilIdle()

        viewModel.onSearchQueryChange("Трещина")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.defects.size)
        assertTrue(state.defects[0].title.contains("Трещина"))
    }


}
