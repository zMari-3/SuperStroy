package com.example.superstroy.presentation.navigation

import android.net.Uri

/** Маршруты навигации. */
sealed class Screen(val route: String) {

    /** Приветственный экран (стартовый). */
    data object Splash : Screen("splash")

    /** Главный экран со списком дефектов. */
    data object Main : Screen("main")

    /** Экран создания фото (камера + галерея). */
    data object CreatePhoto : Screen("create_photo")

    /** Экран голосового ввода. */
    data object VoiceInput : Screen("voice_input?photoUri={photoUri}") {

        /** Формирует маршрут с параметром photoUri. */
        fun createRoute(photoUri: String) = "voice_input?photoUri=${Uri.encode(photoUri)}"
    }

    /** Экран формы создания дефекта. */
    data object NewDefect : Screen("new_defect?voiceJson={voiceJson}&photoUri={photoUri}") {
        /** Формирует маршрут с параметрами voiceJson (сериализованный SpeechResponse) и photoUri. */
        fun createRoute(voiceJson: String = "", photoUri: String = "") =
            "new_defect?voiceJson=${Uri.encode(voiceJson)}&photoUri=${Uri.encode(photoUri)}"
    }

    /** Экран деталей дефекта. */
    data object DefectDetails : Screen("details/{defectId}") {

        /** Формирует маршрут с ID дефекта. */
        fun createRoute(defectId: String) = "details/$defectId"
    }

    /** Экран редактирования дефекта. */
    data object EditDefect : Screen("edit/{defectId}") {

        /** Формирует маршрут с ID дефекта. */
        fun createRoute(defectId: String) = "edit/$defectId"
    }

    /** Экран закрытия дефекта. */
    data object CloseDefect : Screen("close/{defectId}") {

        /** Формирует маршрут с ID дефекта. */
        fun createRoute(defectId: String) = "close/$defectId"
    }
    /** Экран синхронизации. */
    data object Sync : Screen("sync")
    /** Экран настроек. */
    data object Settings : Screen("settings")
}
