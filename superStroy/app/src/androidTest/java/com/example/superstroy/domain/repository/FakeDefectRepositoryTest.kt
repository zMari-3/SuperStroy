package com.example.superstroy.domain.repository

import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.model.DefectStatus
import com.example.superstroy.domain.repository.FakeDefectRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class FakeDefectRepositoryTest {

    private fun createDefect(id: String, status: DefectStatus) = Defect(
        id = id, title = "Тест", description = null, responsible = "Иванов",
        term = LocalDate.now(), createdDate = LocalDateTime.now(),
        latitude = null, longitude = null, photoUrl = null, status = status
    )

    @Test
    fun `getDefectByStatusКорректнаяФильтрация`() = runTest {
        val repo = FakeDefectRepository()
        repo.setDefects(listOf(
            createDefect("1", DefectStatus.OPEN),
            createDefect("2", DefectStatus.CLOSED)
        ))

        val result = repo.getDefectByStatus(DefectStatus.CLOSED).first()
        assertEquals(1, result.size)
        assertEquals("2", result[0].id)
    }

    @Test
    fun `updateReplacesСуществующийДефект`() = runTest {
        val repo = FakeDefectRepository()
        val original = createDefect("1", DefectStatus.OPEN)
        repo.setDefects(listOf(original))

        val updated = original.copy(title = "Новое название")
        repo.update(updated)

        assertEquals("Новое название", repo.getDefectById("1")?.title)
    }

    @Test
    fun `deleteRemovesDefect`() = runTest {
        val repo = FakeDefectRepository()
        val defect = createDefect("1", DefectStatus.OPEN)
        repo.setDefects(listOf(defect))

        repo.delete(defect)

        assertEquals(0, repo.getDefects().first().size)
    }

    @Test
    fun `changeStatusОбновляетПотокДефкетов`() = runTest {
        val repo = FakeDefectRepository()
        val defect = Defect("1",
            "Т",
            null,
            "И",
            LocalDate.now(),
            LocalDateTime.now(),
            null, null,
            null,
            DefectStatus.OPEN)
        repo.setDefects(listOf(defect))

        repo.changeStatus("1", DefectStatus.CLOSED)

        assertEquals(DefectStatus.CLOSED, repo.getDefectById("1")?.status)
    }

    @Test
    fun `addCoverImageВозвращаетПуть`() = runTest {
        val repo = FakeDefectRepository()
        val path = repo.addCoverImage("1", "uri")
        assertEquals("fake_local_path_1.jpg", path)
    }
}
