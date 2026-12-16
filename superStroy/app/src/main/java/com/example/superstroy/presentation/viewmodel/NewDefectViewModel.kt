package com.example.superstroy.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superstroy.data.remote.dto.SpeechResponse
import com.example.superstroy.domain.repository.LocationProvider
import com.example.superstroy.domain.usecase.CreateDefectUseCase
import com.example.superstroy.domain.usecase.ValidateDefectUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

/**
 * ViewModel экрана создания дефекта.
 * Принимает распознанный голосом текст (в формате JSON SpeechResponse),
 * разбирает его на поля title / responsible / term / description
 * и сохраняет дефект через [CreateDefectUseCase].
 */
@HiltViewModel
class NewDefectViewModel @Inject constructor(
    private val validateDefectUseCase: ValidateDefectUseCase,
    private val createDefectUseCase: CreateDefectUseCase,
    private val locationProvider: LocationProvider,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    var title by mutableStateOf("")
    var description by mutableStateOf("")
    var responsible by mutableStateOf("")
    var term by mutableStateOf("")
    private var latitude: Double? = null
    private var longitude: Double? = null
    var geolocation by mutableStateOf("0.0, 0.0")
    var errorMessage by mutableStateOf<String?>(null)
    var isSaving by mutableStateOf(false)

    var tempPhotoUri by mutableStateOf<String?>(null)
        private set

    init {
        val voiceJson = savedStateHandle.get<String>("voiceJson") ?: ""
        val photoUri = savedStateHandle.get<String>("photoUri") ?: ""
        android.util.Log.d("NewDefectViewModel", "voiceJson=$voiceJson")
        if (photoUri.isNotBlank()) tempPhotoUri = photoUri
        if (voiceJson.isNotBlank()) {
            try {
                val response = Json.decodeFromString<SpeechResponse>(voiceJson)
                android.util.Log.d("NewDefectViewModel", "rawText=${response.rawText}")
                if (response.rawText.isNotBlank()) parseVoiceText(response.rawText)
                android.util.Log.d(
                    "NewDefectViewModel",
                    "title=$title, responsible=$responsible, term=$term"
                )
            } catch (e: Exception) {
                android.util.Log.e("NewDefectViewModel", "Ошибка разбора JSON", e)
                errorMessage = "Не удалось разобрать данные"
            }
        }
        fetchLocation()
    }

    /** Запрашивает геолокацию устройства для сохранения координат дефекта. */
    fun fetchLocation() {
        viewModelScope.launch {
            try {
                val location = locationProvider.getCurrentLocation()
                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude
                    geolocation = "${location.latitude}, ${location.longitude}"
                }
            } catch (e: Exception) {
                android.util.Log.e("Location", "Ошибка геолокации", e)
            }
        }
    }

    /** Разбирает сырой текст из голосового ввода на поля формы. */
    private fun parseVoiceText(text: String) {
        var working = text.trim()
        working = extractTerm(working)
        working = extractResponsible(working)
        title = cleanTitle(working)
    }

    /** Извлекает срок из текста и возвращает остаток строки. */
    private fun extractTerm(text: String): String {
        val regex = Regex(
            """(?:срок[а-яё]*|до|на)?\s*(\d{1,2})\s+""" +
                    """(января|февраля|марта|апреля|мая|июня|июля|""" +
                    """августа|сентября|октября|ноября|декабря)""",
            RegexOption.IGNORE_CASE
        )
        val match = regex.find(text) ?: return text
        val day = match.groupValues[1].toIntOrNull()
        val month = monthNumber(match.groupValues[2].lowercase(Locale.getDefault()))
        if (day != null && month != 0) term = formatTerm(day, month)
        return text.replace(match.value, "")
    }

    /** Возвращает номер месяца по его названию или 0, если не распознан. */
    private fun monthNumber(name: String): Int = when {
        name.startsWith("янв") -> 1
        name.startsWith("фев") -> 2
        name.startsWith("мар") -> 3
        name.startsWith("апр") -> 4
        name.startsWith("ма") -> 5
        name.startsWith("июн") -> 6
        name.startsWith("июл") -> 7
        name.startsWith("авг") -> 8
        name.startsWith("сен") -> 9
        name.startsWith("окт") -> 10
        name.startsWith("ноя") -> 11
        name.startsWith("дек") -> 12
        else -> 0
    }

    /** Форматирует дату dd.MM.yyyy с учётом перехода года. */
    private fun formatTerm(day: Int, month: Int): String {
        val currentYear = LocalDate.now().year
        val year = if (month < LocalDate.now().monthValue) currentYear + 1 else currentYear
        return try {
            LocalDate.of(year, month, day)
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
        } catch (e: Exception) {
            ""
        }
    }

    /** Извлекает ответственного из текста и возвращает остаток строки. */
    private fun extractResponsible(text: String): String {
        val regex = Regex(
            """(?:ответственн[а-яё]*)[:\s—\-]+""" +
                    """([А-ЯЁ][а-яё]+(?:\s+[А-ЯЁ][а-яё]+)?)(?=\s|$|[.,;])""",
            RegexOption.IGNORE_CASE
        )
        val match = regex.find(text) ?: return text
        responsible = match.groupValues[1].trim()
        return text.replace(match.value, "")
    }

    /** Очищает остаток текста и возвращает название дефекта. */
    private fun cleanTitle(text: String): String =
        text.replace(Regex("""[,\s—\-]+"""), " ")
            .trim()
            .replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
            }

    /** Изменяет название дефекта и сбрасывает сообщение об ошибке. */
    fun onTitleChange(newTitle: String) {
        title = newTitle
        errorMessage = null
    }

    /** Изменяет описание дефекта. */
    fun onDescriptionChange(newDesc: String) {
        description = newDesc
    }

    /** Изменяет ответственного и сбрасывает сообщение об ошибке. */
    fun onResponsibleChange(newResp: String) {
        responsible = newResp
        errorMessage = null
    }

    /** Изменяет срок устранения и сбрасывает сообщение об ошибке. */
    fun onTermChange(newTerm: String) {
        term = newTerm
        errorMessage = null
    }

    /** Удаляет выбранное фото из формы. */
    fun removePhoto() {
        tempPhotoUri = null
    }

    /** Валидирует поля и сохраняет дефект. При успехе вызывает onSuccess. */
    fun saveDefect(onSuccess: () -> Unit) {
        val validationResult = validateDefectUseCase(title, responsible, term)
        if (validationResult.isFailure) {
            errorMessage = validationResult.exceptionOrNull()?.message
            return
        }
        viewModelScope.launch {
            isSaving = true
            val result =  try {
                createDefectUseCase(
                    title = title,
                    responsible = responsible,
                    term = parseDate(term),
                    tempPhotoUri = tempPhotoUri,
                    latitude = latitude,
                    longitude = longitude
                )
            } catch (e: Exception) {
                android.util.Log.e("NewDefect", "save failed", e)
                null
            }
            isSaving = false
            if (result != null) onSuccess() else errorMessage = "Не удалось сохранить дефект"
        }
    }

    /** Парсит дату dd.MM.yyyy или возвращает дату через неделю. */
    private fun parseDate(value: String): LocalDate =
        try {
            LocalDate.parse(value, DateTimeFormatter.ofPattern("dd.MM.yyyy"))
        } catch (e: Exception) {
            LocalDate.now().plusDays(7)
        }
}
