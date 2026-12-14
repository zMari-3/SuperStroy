package com.example.superstroy.data.repository

import androidx.lifecycle.SavedStateHandle
import com.example.superstroy.data.di.NetworkError
import com.example.superstroy.data.local.DefectDao
import com.example.superstroy.data.local.DefectEntity
import com.example.superstroy.data.remote.DefectRemoteDataSource
import com.example.superstroy.data.worker.SyncScheduler
import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.model.DefectStatus
import com.example.superstroy.domain.repositoty.FakePhotoStorage
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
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

@OptIn(ExperimentalCoroutinesApi::class)
class DefectRepositoryImplTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var dao: DefectDao
    private lateinit var remote: DefectRemoteDataSource
    private lateinit var syncScheduler: SyncScheduler
    private lateinit var repository: DefectRepositoryImpl

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        dao = mockk(relaxed = true)
        remote = mockk(relaxed = true)
        syncScheduler = mockk(relaxed = true)
        repository = DefectRepositoryImpl(
            dao = dao,
            remote = remote,
            syncScheduler = syncScheduler,
            externalScope = CoroutineScope(testDispatcher),
            photoStorage = FakePhotoStorage()
        )
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun createDefect(id: String = "1"): Defect = Defect(
        id = id, title = "Трещина", description = null,
        responsible = "Иванов", term = LocalDate.now(),
        createdDate = LocalDateTime.now(),
        latitude = null, longitude = null, photoUrl = null,
        status = DefectStatus.OPEN
    )

    private fun createEntity(id: String = "1"): DefectEntity = DefectEntity(
        id = id, title = "Трещина", description = null,
        responsible = "Иванов", term = LocalDate.now(),
        createdDate = LocalDateTime.now(),
        latitude = null, longitude = null, photoUrl = null,
        status = DefectStatus.OPEN,
        isSynced = false
    )

    @Test
    fun `insert save local`() = runTest {
        val defect = createDefect()

        repository.insert(defect)
        advanceUntilIdle()

        coVerify { dao.insertDefect(any()) }
    }

    @Test
    fun `insert в сеть ошибка синхранизации`() = runTest {
        coEvery { remote.insertDefect(any()) } throws NetworkError.NoConnection

        repository.insert(createDefect())
        advanceUntilIdle()

        coVerify { syncScheduler.scheduleSync() }
    }

    @Test
    fun `успешный insert помечает как синхронизированный`() = runTest {
        coEvery { remote.insertDefect(any()) } returns mockk()

        repository.insert(createDefect())
        advanceUntilIdle()

        coVerify { dao.updateDefect(match { it.isSynced }) }
    }

    @Test
    fun `changeStatus обновляет объект и отправляет его на сервер`() = runTest {
        coEvery { dao.getDefectById("1") } returns createEntity()
        coEvery { remote.updateDefect(any(), any()) } returns Unit

        repository.changeStatus("1", DefectStatus.CLOSED)
        advanceUntilIdle()

        coVerify {
            dao.updateDefect(match { it.status == DefectStatus.CLOSED })
            remote.updateDefect("1", any())
        }
    }
}
