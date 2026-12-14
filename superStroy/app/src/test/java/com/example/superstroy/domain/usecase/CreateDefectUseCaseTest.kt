package com.example.superstroy.domain.usecase

import com.example.superstroy.domain.repository.DefectRepository
import com.example.superstroy.domain.repository.FakeDefectRepository
import com.example.superstroy.domain.repository.GeoLocation
import com.example.superstroy.domain.repository.LocationProvider
import com.example.superstroy.domain.repository.PhotoStorage
import com.example.superstroy.domain.repositoty.FakePhotoStorage
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers.any
import java.time.LocalDate
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** Тесты для CreateDefectUseCase (успех, ошибка GPS, null-фото). */
class CreateDefectUseCaseTest {
    private val repository = mockk<DefectRepository>(relaxed = true)
    private val photoStorage = mockk<PhotoStorage>(relaxed = true)
    private val locationProvider = mockk<LocationProvider>(relaxed = true)
    private lateinit var useCase: CreateDefectUseCase

    //Выполняем каждый раз, с новым состоянием для каждого теста
    @Before
    fun setUp() {
        coEvery { photoStorage.savePhotoToLocal(any()) } returns "/fake/path.jpg"
        coEvery { repository.insert(any()) } just Runs
        useCase = CreateDefectUseCase(repository, photoStorage)
    }

    @Test
    fun `Обьеденяем данные и создаём дефект`() = runTest {
        coEvery { photoStorage.savePhotoToLocal("temp_uri") } returns "local_path"
        coEvery { locationProvider.getCurrentLocation() } returns GeoLocation(55.75, 37.61)

        val result = useCase(
            "Трещина",
            "Иванов",
            LocalDate.now(),
            "temp_uri",
            latitude = null,
            longitude = null
        )

        assertNotNull(result)
        coVerify(exactly = 1) { repository.insert(any()) }
    }

    @Test
    fun `Возвращаем null при исключении`() = runTest {
        coEvery { photoStorage.savePhotoToLocal(any()) } throws RuntimeException("boom")

        val result = useCase(
            title = "Трещина",
            responsible = "Иванов",
            term = LocalDate.now(),
            tempPhotoUri = "content://photo", // ВАЖНО: не null, иначе savePhotoToLocal не вызовется
            latitude = null,
            longitude = null
        )

        assertNull(result)
    }
    }
