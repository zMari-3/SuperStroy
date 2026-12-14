package com.example.superstroy.runner

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import dagger.hilt.android.testing.HiltTestApplication

/**
 * Кастомный JUnitRunner, который использует [HiltTestApplication]
 * вместо реального [com.example.superstroy.SuperStroyApplication].
 * Нужен, чтобы Hilt подставлял тестовые модули.
 */
class HiltTestRunner : AndroidJUnitRunner() {
    override fun newApplication(
        cl: ClassLoader?,
        className: String?,
        context: Context?
    ): Application {
        return super.newApplication(cl, HiltTestApplication::class.java.name, context)
    }
}
