package com.example.superstroy.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superstroy.data.hardware.AudioRecorder
import com.example.superstroy.data.remote.DefectRemoteDataSource
import com.example.superstroy.data.remote.dto.SpeechResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для экрана голосового ввода.
 * Управляет записью аудио и отправкой его на сервер для распознавания.
 */
@HiltViewModel
class VoiceInputViewModel @Inject constructor(
    private val audioRecorder: AudioRecorder,
    private val remoteDataSource: DefectRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow<VoiceState>(VoiceState.Idle)
    val uiState: StateFlow<VoiceState> = _uiState.asStateFlow()

    /** Состояния экрана: Idle, Recording, Processing, Success, Error. */
    sealed class VoiceState {
        /** Ожидание: запись не начата. */
        object Idle : VoiceState()

        /** Идет запись с микрофона. */
        object Recording : VoiceState()

        /** Запись завершена, идет отправка на сервер и распознавание. */
        object Processing : VoiceState()

        /** Успешное распознавание, текст готов к передаче на форму. */
        data class Success(val speechResult: SpeechResponse) : VoiceState()

        /** Ошибка записи или распознавания с текстом. */
        data class Error(val message: String) : VoiceState()
    }
    /** Начинает запись звука через микрофон. */
    fun startRecording() {
        Log.d("VoiceInput", "=== startRecording() ВЫЗВАН ===")
        try {
            audioRecorder.startRecording()
            _uiState.value = VoiceState.Recording
            Log.d("VoiceInput", "Состояние: Recording")
        } catch (e: Exception) {
            Log.e("VoiceInput", "Ошибка старта: ${e.message}", e)
            _uiState.value = VoiceState.Error("Не удалось начать запись: ${e.message}")
        }
    }
    /** Останавливает запись и отправляет аудио на Supabase для распознавания. */
    fun stopRecordingAndProcess() {
        Log.d("VoiceInput", "=== stopRecordingAndProcess() ВЫЗВАН ===")
        val file = audioRecorder.stopRecording()
        if (file == null || file.length() == 0L) {
            Log.e("VoiceInput", "Файл пуст или не создан")
            _uiState.value = VoiceState.Error("Запись не удалась")
            return
        }
        Log.d("VoiceInput", "Файл готов: ${file.absolutePath}, ${file.length()} байт")
        _uiState.value = VoiceState.Processing

        viewModelScope.launch {
            try {
                Log.d("VoiceInput", "Отправка в Supabase...")

                // Получаем SpeechResponse
                val response = remoteDataSource.recognizeSpeech(file)
                Log.d("VoiceInput", "Ответ от сервера: $response")

                // Проверяем, что текст распознан
                if (response.rawText.isBlank() && response.title.isBlank()) {
                    _uiState.value = VoiceState.Error("Речь не распознана")
                } else {
                    _uiState.value = VoiceState.Success(response)
                }
            } catch (e: Exception) {
                Log.e("VoiceInput", "ПОЛНАЯ ОШИБКА", e)
                val msg = when (e) {
                    is retrofit2.HttpException ->
                        "Не удалось получить данные.\nПроверьте соединение и\nпопробуйте ещё раз."
                    is java.io.IOException ->
                        "Не удалось получить данные.\nПроверьте соединение и\nпопробуйте ещё раз."
                    else ->
                        "Не удалось получить данные.\nПроверьте соединение и\nпопробуйте ещё раз."

                }
                _uiState.value = VoiceState.Error(msg)
            } finally {
                file.delete()
            }
        }
    }

    /** Сбрасывает состояние в Idle (после перехода на другой экран). */
    fun resetState() {
        _uiState.value = VoiceState.Idle
    }
}
