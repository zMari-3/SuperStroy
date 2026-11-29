package com.example.superstroy

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/** Класс Application с @HiltAndroidApp и настройкой WorkManager. */
@HiltAndroidApp
class SuperStroyApplication : Application(), Configuration.Provider {

    /** Фабрика воркеров WorkManager, внедряемая через Hilt. */
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    /** Конфигурация WorkManager с использованием HiltWorkerFactory. */
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
