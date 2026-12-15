package com.example.superstroy.presentation.ui.util

import android.net.Uri
import java.io.File

/**
 * Преобразует строку с путём/URL фото в модель, которую понимает Coil.
 * - http/https → оставляем строкой (Coil сам скачает)
 * - content:// → Uri (галерея, FileProvider)
 * - /data/... → File (локальный файл из filesDir)
 * - пусто или мусор → null
 */
fun String?.toImageModel(): Any? = when {
    this.isNullOrBlank() -> null
    startsWith("http://") || startsWith("https://") -> this
    startsWith("content://") -> Uri.parse(this)
    startsWith("/") -> File(this)
    else -> null
}
