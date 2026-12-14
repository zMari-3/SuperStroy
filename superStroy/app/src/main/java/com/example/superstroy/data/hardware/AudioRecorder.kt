package com.example.superstroy.data.hardware

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject

/** Реализация записи аудио через MediaRecorder. */
class AudioRecorder @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var mediaRecorder: MediaRecorder? = null
    private var currentFile: File? = null

    /** Начинает запись в файл в кэш-папке приложения. */
    fun startRecording() {
        Log.d("AudioRecorder", "=== startRecording() ВЫЗВАН ===")
        try {
            val fileName = "voice_command_${System.currentTimeMillis()}.m4a"
            currentFile = File(context.cacheDir, fileName)
            Log.d("AudioRecorder", "Файл: ${currentFile?.absolutePath}")

            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(currentFile?.absolutePath)
                prepare()
                start()
            }
            Log.d("AudioRecorder", "=== ЗАПИСЬ НАЧАТА ===")
        } catch (e: Exception) {
            Log.e("AudioRecorder", "=== ОШИБКА ЗАПИСИ ===", e)
            throw e
        }
    }


    /** Останавливает запись и возвращает файл. При ошибке — null. */
    fun stopRecording(): File? {
        Log.d("AudioRecorder", "=== stopRecording() ===")
        try {
            mediaRecorder?.stop()
            Log.d("AudioRecorder", "Файл: ${currentFile?.length()} байт")
            return currentFile
        } catch (e: RuntimeException) {
            Log.e("AudioRecorder", "Ошибка MediaRecorder (слишком короткая запись?)", e)
            currentFile?.delete()
            return null
        } finally {
            mediaRecorder?.release()
            mediaRecorder = null
        }
    }
}
