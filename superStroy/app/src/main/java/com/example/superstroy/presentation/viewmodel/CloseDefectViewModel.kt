package com.example.superstroy.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.usecase.CloseDefectUseCase
import com.example.superstroy.domain.usecase.GetDefectByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** ViewModel экрана закрытия дефекта. */
@HiltViewModel
class CloseDefectViewModel @Inject constructor(
    private val closeDefectUseCase: CloseDefectUseCase,
    private val getDefectByIdUseCase: GetDefectByIdUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val defectId: String = savedStateHandle["defectId"] ?: ""

    /** Загруженный дефект (для отображения фото). */
    var defect by mutableStateOf<Defect?>(null)
        private set

    init {
        viewModelScope.launch {
            defect = getDefectByIdUseCase(defectId)
        }
    }


    /** Закрывает дефект (статус CLOSED) и вызывает onSuccess при успехе. */
    fun closeDefect(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val isSuccess = closeDefectUseCase(defectId)
            if (isSuccess) onSuccess()
        }
    }
}
