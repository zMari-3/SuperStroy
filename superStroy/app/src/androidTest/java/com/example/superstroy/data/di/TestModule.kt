package com.example.superstroy.data.di

import com.example.superstroy.domain.repository.*
import com.example.superstroy.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/**
 * Тестовый DI-модуль подменяет реальные репозитории и аппаратные модули на фейки.
 * Заменяет [RepositoryModule] и [HardwareModule] из main.
 */
@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [RepositoryModule::class, HardwareModule::class]
)
object TestModule {

    @Provides
    @Singleton
    fun provideDefectRepository(): DefectRepository = FakeDefectRepository()

    @Provides
    @Singleton
    fun provideLocationProvider(): LocationProvider = FakeLocationProvider()

    @Provides
    @Singleton
    fun providePhotoStorage(): PhotoStorage = FakePhotoStorage()
}
