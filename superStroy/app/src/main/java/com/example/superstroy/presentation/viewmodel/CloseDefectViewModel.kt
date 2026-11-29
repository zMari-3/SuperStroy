package com.example.superstroy.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superstroy.domain.usecase.CloseDefectUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** ViewModel экрана закрытия дефекта. */
@HiltViewModel
class CloseDefectViewModel @Inject constructor(
    private val closeDefectUseCase: CloseDefectUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val defectId: String = savedStateHandle["defectId"] ?: ""

    /** Закрывает дефект (статус CLOSED) и вызывает onSuccess при успехе. */
    fun closeDefect(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val isSuccess = closeDefectUseCase(defectId)
            if (isSuccess) onSuccess()
        }
    }
}
