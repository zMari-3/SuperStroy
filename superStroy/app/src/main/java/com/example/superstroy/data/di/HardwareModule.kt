package com.example.superstroy.data.di

import com.example.superstroy.data.repository.LocationProviderImpl
import com.example.superstroy.data.repository.PhotoStorageImpl
import com.example.superstroy.domain.repository.LocationProvider
import com.example.superstroy.domain.repository.PhotoStorage
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Hilt-модуль для аппаратных интерфейсов (GPS, фото). */
@Module
@InstallIn(SingletonComponent::class)
abstract class HardwareModule {

    /** Привязывает интерфейс LocationProvider к реализации. */
    @Binds
    @Singleton
    abstract fun bindLocationProvider(impl: LocationProviderImpl): LocationProvider

    /** Привязывает интерфейс PhotoStorage к реализации. */
    @Binds
    @Singleton
    abstract fun bindPhotoStorage(impl: PhotoStorageImpl): PhotoStorage
}
