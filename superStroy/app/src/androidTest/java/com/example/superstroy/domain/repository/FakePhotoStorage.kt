package com.example.superstroy.domain.repository

import com.example.superstroy.domain.repository.PhotoStorage

/** Фейковая реализация PhotoStorage для тестов. */
class FakePhotoStorage : PhotoStorage {
    var shouldReturnError = false

    override suspend fun savePhotoToLocal(uri: String): String {
        if (shouldReturnError) error("Photo save error")
        return "fake_local_$uri"
    }

    override suspend fun savePhotoToCloud(path: String): String {
        if (shouldReturnError) error("Cloud upload error")
        return "fake_cloud_$path"
    }
}
