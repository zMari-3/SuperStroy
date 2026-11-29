package com.example.superstroy.data.di

import com.example.superstroy.data.repository.DefectRepositoryImpl
import com.example.superstroy.domain.repository.DefectRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Hilt-модуль для привязки интерфейсов к реализациям (@Binds). */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    /** Привязывает интерфейс DefectRepository к его реализации. */
    @Binds
    @Singleton
    abstract fun bindDefectRepository(impl: DefectRepositoryImpl): DefectRepository
}
