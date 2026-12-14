package com.example.superstroy.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.usecase.DeleteDefectUseCase
import com.example.superstroy.domain.usecase.GetDefectByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** ViewModel экрана деталей дефекта. */
@HiltViewModel
class DefectDetailsViewModel @Inject constructor(
    private val getDefectByIdUseCase: GetDefectByIdUseCase,
    private val deleteDefectUseCase: DeleteDefectUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val defectId: String = savedStateHandle["defectId"] ?: ""
    var defect by mutableStateOf<Defect?>(null)
        private set

    init {
        viewModelScope.launch {
            defect = getDefectByIdUseCase(defectId)
        }
    }

    /** Удаляет дефект и вызывает onSuccess при успехе. */
    fun deleteDefect(onSuccess: () -> Unit) {
        val currentDefect = defect ?: return
        viewModelScope.launch {
            try {
                deleteDefectUseCase(currentDefect)
                onSuccess()
            } catch (e: Exception) {
                // удаление не удалось — оставляем дефект в списке
            }
        }
    }
}
