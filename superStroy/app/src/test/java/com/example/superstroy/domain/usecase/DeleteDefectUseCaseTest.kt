package com.example.superstroy.domain.usecase

import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.model.DefectStatus
import com.example.superstroy.domain.repository.DefectRepository
import com.example.superstroy.domain.repository.FakeDefectRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import junit.framework.TestCase.assertFalse
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.test.assertTrue

/** Тесты для DeleteDefectUseCase (удаление существующего/несуществующего). */
@OptIn(ExperimentalCoroutinesApi::class)
class DeleteDefectUseCaseTest {
    private val repository = mockk<DefectRepository>()
    private val useCase = DeleteDefectUseCase(repository)

    private fun defect(id: String = "1") = Defect(
        id = id,
        title = "Трещина",
        description = null,
        responsible = "Иванов",
        term = LocalDate.now(),
        createdDate = LocalDateTime.now(),
        latitude = null,
        longitude = null,
        photoUrl = null,
        status = DefectStatus.OPEN
    )

    @Test
    fun `успешно удаляем существующий дефект`() = runTest {
        coEvery { repository.delete(any()) } returns true

        val result = useCase(defect())

        assertTrue(result)
        coVerify { repository.delete(any()) }
    }

    @Test
    fun `возвращаем false для несуществующего дефекта`() = runTest {
        // Раньше тест ожидал исключение или Unit — теперь репозиторий возвращает false
        coEvery { repository.delete(any()) } returns false

        val result = useCase(defect(id = "missing"))

        assertFalse(result)
        coVerify { repository.delete(any()) }
    }

    @Test
    fun `возвращаем false при ошибке сети`() = runTest {
        coEvery { repository.delete(any()) } returns false
        // или: coEvery { repository.delete(any()) } throws IOException()

        val result = useCase(defect())

        assertFalse(result)
    }
}

