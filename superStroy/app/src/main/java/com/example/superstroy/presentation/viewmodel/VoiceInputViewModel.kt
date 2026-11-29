package com.example.superstroy.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superstroy.data.hardware.AudioRecorder
import com.example.superstroy.data.remote.DefectRemoteDataSource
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
        data class Success(val text: String) : VoiceState()

        /** Ошибка записи или распознавания с текстом. */
        data class Error(val message: String) : VoiceState()
    }
    /** Начинает запись звука через микрофон. */
    fun startRecording() {
        try {
            audioRecorder.startRecording()
            _uiState.value = VoiceState.Recording
        } catch (e: Exception) {
            _uiState.value = VoiceState.Error("Ошибка начала записи: ${e.message}")
        }
    }
    /** Останавливает запись и отправляет аудио на Supabase для распознавания. */
    fun stopRecordingAndProcess() {
        val file = audioRecorder.stopRecording()
        if (file == null || file.length() == 0L) {
            _uiState.value = VoiceState.Error("Запись не удалась или пуста")
            return
        }

        _uiState.value = VoiceState.Processing

        viewModelScope.launch {
            try {
                val recognizedText = remoteDataSource.recognizeSpeech(file)
                if (recognizedText.isBlank()) {
                    _uiState.value = VoiceState.Error("Речь не распознана. Попробуйте снова.")
                } else {
                    _uiState.value = VoiceState.Success(recognizedText)
                }
            } catch (e: Exception) {
                _uiState.value = VoiceState.Error("Ошибка сети: ${e.message}")
            } finally {
                file.delete() // Удаляем временный файл после отправки
            }
        }
    }

    /** Сбрасывает состояние в Idle (после перехода на другой экран). */
    fun resetState() {
        _uiState.value = VoiceState.Idle
    }
}
