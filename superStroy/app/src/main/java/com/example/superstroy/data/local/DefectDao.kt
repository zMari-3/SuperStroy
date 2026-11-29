package com.example.superstroy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO для работы с таблицей defects в Room.
 * Возвращает Flow для реактивного обновления UI.
 */
@Dao
interface DefectDao {

    /** Поток всех дефектов, отсортированных по дате создания (новые сверху). */
    @Query("SELECT * FROM defects ORDER BY created_date DESC")
    fun getDefects(): Flow<List<DefectEntity>>

    /** Поток дефектов с указанным статусом. */
    @Query("SELECT * FROM defects WHERE status = :status ORDER BY created_date DESC")
    fun getDefectsByStatus(status: String): Flow<List<DefectEntity>>

    /** Один дефект по id. */
    @Query("SELECT * FROM defects WHERE id = :id")
    suspend fun getDefectById(id: String): DefectEntity?

    /** Поиск дефектов по названию или описанию (LIKE). */
    @Query("SELECT * FROM defects WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    fun searchDefects(query: String): Flow<List<DefectEntity>>

    /** Вставляет или заменяет один дефект. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDefect(defect: DefectEntity)

    /** Вставляет список дефектов (используется при синхронизации с сервера). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDefects(defects: List<DefectEntity>) // Для сохранения списка с сервера

    /** Обновляет существующий дефект. */
    @Update
    suspend fun updateDefect(defect: DefectEntity)

    /** Удаляет дефект по id. */
    @Query("DELETE FROM defects WHERE id = :id")
    suspend fun deleteDefectById(id: String)

    /** Возвращает все несинхронизированные дефекты (для отправки через WorkManager). */
    @Query("SELECT * FROM defects WHERE isSynced = 0")
    suspend fun getUnsyncedDefects(): List<DefectEntity>
}
