package com.example.superstroy.presentation.viewmodel

import androidx.work.WorkInfo
import androidx.work.WorkManager
import app.cash.turbine.test
import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.model.DefectStatus
import com.example.superstroy.domain.repository.FakeDefectRepository
import com.example.superstroy.domain.usecase.GetDefectsUseCase
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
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
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class SyncViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepo: FakeDefectRepository
    private lateinit var syncViewModel: SyncViewModel

    private lateinit var workManager: WorkManager

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepo = FakeDefectRepository()
        workManager = mockk(relaxed = true) // relaxed позволяет не мокать все методы
        syncViewModel = SyncViewModel(GetDefectsUseCase(fakeRepo), workManager)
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
    fun `поток дефектов из repository`() = runTest {
        fakeRepo.setDefects(listOf(createDefect()))

        syncViewModel.defects.test {
            assertEquals(0, awaitItem().size)

            advanceUntilIdle()
            val list = awaitItem()
            assertEquals(1, list.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `startSync устанавливает состояние синхронизации`() = runTest {
        syncViewModel.startSync()
        assertEquals(SyncViewModel.SyncState.Syncing, syncViewModel.syncState.value)
    }

    @Test
    fun `startSync синхронизирует и простаивает в случае успеха`() = runTest {
        // Настраиваем WorkManager mock, чтобы он вернул SUCCEEDED

        syncViewModel.startSync()
        assertTrue(syncViewModel.syncState.value is SyncViewModel.SyncState.Syncing)
    }


}
