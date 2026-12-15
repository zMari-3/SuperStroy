package com.example.superstroy.domain.repository

import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.model.DefectStatus
import kotlinx.coroutines.flow.Flow

/**
 * Интерфейс репозитория для работы с дефектами.
 * Скрывает детали реализации хранения данных (локальная БД, сеть) от слоя Domain.
 */
interface DefectRepository {
    /**
     * Возвращает поток всех дефектов из локального кэша.
     * При каждом вызове инициирует фоновую синхронизацию с сервером.
     *
     * @return Flow со списком доменных моделей Defect.
     */
    fun getDefects(): Flow<List<Defect>>
    /** Возвращает поток дефектов, отфильтрованных по статусу.
     * @param status Статус дефекта.
     *
     * @return Flow со списком доменных моделей Defect.
     */
    fun getDefectByStatus(status: DefectStatus): Flow<List<Defect>>
    /** Возвращает один дефект по его id или null, если не найден.
     * @param id ID дефекта.
     *
     * @return Defect Обьект модели Defect.
     */
    suspend fun getDefectById(id: String): Defect?
    /**
     * Сохраняет новый дефект локально и пытается отправить на сервер.
     * @param defect Объект дефекта для сохранения.
     */
    suspend fun insert(defect: Defect)
    /**
     * Обновляет существующий дефект.
     * @param defect Объект дефекта для сохранения.
     */
    suspend fun update(defect: Defect)
    /**
     * Удаляет дефект локально и с сервера.
     * @param defect Объект дефекта для сохранения.
     */
    suspend fun delete(defect: Defect): Boolean
    /** Сохраняет фото и возвращает путь к нему.
     * @param defectId ID дефекта, для которого добавляем фото.
     * @param sourceUri Uri фотографии.
     *
     * @return String путь к изображению.
     * */
    suspend fun addCoverImage(defectId: String, sourceUri: String): String
    /** Меняет статус дефекта на указанный.
     * @param defectId ID дефекта, статус которого надо поменять.
     * @param status Статус дефекта, на которой нужно поменять.
     * */
    suspend fun changeStatus(defectId: String, status: DefectStatus)
    /** Выполняет поиск дефектов по названию или описанию.
     *  @param query значение введеннаое в поисковую строку.
     *
     *  @return Flow со списком доменных моделей Defect.
     *  */
    fun searchDefects(query: String): Flow<List<Defect>>
    /** Отправляет все несинхронизированные дефекты на сервер. */
    suspend fun syncPendingDefects()
}
