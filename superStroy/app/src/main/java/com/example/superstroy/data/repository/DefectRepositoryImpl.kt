package com.example.superstroy.data.repository

import com.example.superstroy.data.local.DefectDao
import com.example.superstroy.data.mapper.toDomain
import com.example.superstroy.data.mapper.toDto
import com.example.superstroy.data.mapper.toEntity
import com.example.superstroy.data.remote.DefectRemoteDataSource
import com.example.superstroy.data.worker.SyncScheduler
import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.model.DefectStatus
import com.example.superstroy.domain.repository.DefectRepository
import com.example.superstroy.domain.repository.PhotoStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Реализация DefectRepository по паттерну Offline-first.
 *
 * Логика:
 * Чтение всегда идет из Room (UI работает даже без интернета).
 * При записи данные сохраняются локально и асинхронно отправляются на сервер.
 * Если сеть недоступна — SyncScheduler запускает WorkManager для повторной отправки.
 */
class DefectRepositoryImpl @Inject constructor(
    private val dao: DefectDao,
    private val remote: DefectRemoteDataSource,
    private val syncScheduler: SyncScheduler,
    private val externalScope: CoroutineScope,
    private val photoStorage: PhotoStorage
): DefectRepository {

    /** Возвращает Flow дефектов из Room и параллельно синхронизирует с сервером. */
    override fun getDefects(): Flow<List<Defect>> {
        syncFromNetwork()

        return dao.getDefects().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    /** Возвращает Flow дефектов с фильтром по статусу. */
    override fun getDefectByStatus(status: DefectStatus): Flow<List<Defect>> {
        return dao.getDefectsByStatus(status.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    /** Возвращает один дефект из локального кэша. */
    override suspend fun getDefectById(id: String): Defect? {
        return dao.getDefectById(id)?.toDomain()
    }

    /** Сохраняет дефект локально и асинхронно отправляет на сервер. */
    override suspend fun insert(defect: Defect) {
        //Сохраняем локально
        val entity = defect.toEntity(isSynced = false)
        dao.insertDefect(entity)

        //Пытаемся отправить на сервер
        externalScope.launch(Dispatchers.IO) {
            try {
                // Если есть локальный путь к фото, загружаем в облако
                val cloudPhotoUrl = if (!defect.photoUrl.isNullOrBlank()) {
                    photoStorage.savePhotoToCloud(defect.photoUrl)
                } else {
                    null
                }

                // Отправляем на сервер с облачной ссылкой
                val dto = defect.copy(photoUrl = cloudPhotoUrl ?: defect.photoUrl).toDto()
                remote.insertDefect(dto)

                // Обновляем Room: ставим галочку "Синхронизировано" и меняем локальный путь на облачный URL
                dao.updateDefect(entity.copy(isSynced = true, photoUrl = cloudPhotoUrl ?: entity.photoUrl))
            } catch (e: Exception) {
                android.util.Log.e("DefectRepository", "Remote insert failed, schedule sync", e)
                try {
                    syncScheduler.scheduleSync()
                } catch (e2: Exception) {
                    android.util.Log.e("DefectRepository", "scheduleSync failed", e2)
                }
            }
        }
    }

    /** Обновляет дефект локально и на сервере. */
    override suspend fun update(defect: Defect) {
        val entity = defect.toEntity(isSynced = false)
        dao.updateDefect(entity)
        externalScope.launch(Dispatchers.IO) {
            try {
                remote.updateDefect(defect.id, defect.toDto())
                dao.updateDefect(entity.copy(isSynced = true))
            } catch (e: Exception) {
                syncScheduler.scheduleSync()
            }
        }
    }

    /** Удаляет дефект локально и на сервере. */
    override suspend fun delete(defect: Defect): Boolean {
        return try {
            // Сначала удаляем на сервере, чтобы sync не вернул дефект обратно
            remote.deleteDefect(defect.id)
            dao.deleteDefectById(defect.id)
            true
        } catch (e: Exception) {
            android.util.Log.e("DefectRepository", "Remote delete failed", e)
            // Если сети нет — можно удалить локально и запланировать синхронизацию,
            // но тогда нужно помечать запись как удалённую, чтобы sync её не вернул.
            // Для простоты: оставляем локально и возвращаем false.
            false
        }
    }

    /** Сохраняет фото локально (заглушка, будет заменено на реальное сохранение). */
    override suspend fun addCoverImage(
        defectId: String,
        sourceUri: String
    ): String {
        return "local/path/to/photo.jpg"
    }

    /** Меняет статус дефекта в Room и отправляет на сервер. */
    override suspend fun changeStatus(
        defectId: String,
        status: DefectStatus
    ) {
        val existingEntity = dao.getDefectById(defectId)
        if (existingEntity != null) {
            val updatedEntity = existingEntity.copy(status = status, isSynced = false)
            dao.updateDefect(updatedEntity)

            // Пытаемся отправить на сервер
            externalScope.launch(Dispatchers.IO) {
                try {
                    remote.updateDefect(defectId, updatedEntity.toDomain().toDto())
                    dao.updateDefect(updatedEntity.copy(isSynced = true))
                } catch (e: Exception) {
                    syncScheduler.scheduleSync() // Если нет сети, отправим позже
                }
            }
        }
    }

    /** Поиск дефектов через Room. */
    override fun searchDefects(query: String): Flow<List<Defect>> {
        return dao.searchDefects(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    private fun syncFromNetwork() {
        externalScope.launch(Dispatchers.IO) {
            try {
                //Получаем данные с сервера
                val remoteDefects = remote.fetchDefects()

                // Маппим DTO -> Entity и сохраняем в Room
                // isSynced = true, так как эти данные пришли с сервера
                val entities = remoteDefects.map {
                    it.toDomain().toEntity(isSynced = true)
                }
                dao.insertDefects(entities)

            } catch (e: Exception) {
                // Если сети нет, ничего не делаем (данные останутся из кэша Room)
            }
        }
    }

    /** Синхронизирует все несинхронизированные дефекты с сервером. */
    override suspend fun syncPendingDefects() {
        val unsynced = dao.getUnsyncedDefects()
        for (entity in unsynced) {
            try {
                remote.insertDefect(entity.toDomain().toDto())
                dao.updateDefect(entity.copy(isSynced = true))
            } catch (e: Exception) {
                // Если не удалось, оставляем в базе
            }
        }
    }

}
