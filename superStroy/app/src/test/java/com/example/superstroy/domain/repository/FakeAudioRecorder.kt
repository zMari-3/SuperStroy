package com.example.superstroy.domain.repository

/** Фейковая реализация AudioRecorder для тестов (без использования микрофона). */
class FakeAudioRecorder : AudioRecorder {
    private var isRecording = false
    override fun startRecording() {  isRecording = true }
    override fun stopRecording(): String = "fake_audio_path.mp3"
}
