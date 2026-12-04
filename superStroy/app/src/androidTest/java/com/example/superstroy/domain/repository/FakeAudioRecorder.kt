package com.example.superstroy.domain.repository

import com.example.superstroy.domain.repository.AudioRecorder

/** Фейковая реализация AudioRecorder для тестов (без использования микрофона). */
class FakeAudioRecorder : AudioRecorder {
    private var isRecording = false
    override fun startRecording() {  isRecording = true }
    override fun stopRecording(): String = "fake_audio_path.mp3"
}
