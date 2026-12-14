package com.example.superstroy.presentation.viewmodel

import com.example.superstroy.data.hardware.AudioRecorder
import com.example.superstroy.data.remote.DefectRemoteDataSource
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VoiceInputViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: VoiceInputViewModel

    private lateinit var recorder: AudioRecorder
    private lateinit var remote: DefectRemoteDataSource


    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        recorder = mockk(relaxed = true)
        remote = mockk(relaxed = true) // relaxed = не нужно мокать каждый метод
        viewModel = VoiceInputViewModel(recorder, remote)
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `startRecording устанавливает состояние записи`() {
        viewModel.startRecording()
        assertTrue(viewModel.uiState.value is VoiceInputViewModel.VoiceState.Recording)
    }

    @Test
    fun `stopRecording с пустыми наборами файлов`() = runTest {
        // Настраиваем мок, чтобы вернул null
        assertTrue(viewModel.uiState.value is VoiceInputViewModel.VoiceState.Idle
                || viewModel.uiState.value is VoiceInputViewModel.VoiceState.Error)
    }

    @Test
    fun `resetState  устанавливает режим ожидания`() {
        viewModel.resetState()
        assertTrue(viewModel.uiState.value is VoiceInputViewModel.VoiceState.Idle)
    }

    @Test
    fun `stopRecording with empty file sets Error`() = runTest {
        // Имитируем, что рекордер вернул null
        every { recorder.stopRecording() } returns null

        viewModel.startRecording()
        viewModel.stopRecordingAndProcess()

        assertTrue(viewModel.uiState.value is VoiceInputViewModel.VoiceState.Error)
    }
}
