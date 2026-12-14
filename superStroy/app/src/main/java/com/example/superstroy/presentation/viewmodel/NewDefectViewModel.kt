package com.example.superstroy.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superstroy.data.remote.dto.SpeechResponse
import com.example.superstroy.domain.usecase.CreateDefectUseCase
import java.util.Locale
import com.example.superstroy.domain.repository.LocationProvider
import com.example.superstroy.domain.repository.GeoLocation
import com.example.superstroy.domain.usecase.ValidateDefectUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/**
 * ViewModel для экрана создания дефекта.
 * Принимает распознанный из голоса текст, парсит его и заполняет поля формы.
 */
@HiltViewModel
class NewDefectViewModel @Inject constructor(
    private val validateDefectUseCase: ValidateDefectUseCase,
    private val createDefectUseCase: CreateDefectUseCase,
    private val locationProvider: LocationProvider,
    savedStateHandle: SavedStateHandle // Получаем аргументы навигации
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

        if (photoUri.isNotBlank()) {
            tempPhotoUri = photoUri
        }

        if (voiceJson.isNotBlank()) {
            try {
                val response = Json.decodeFromString<SpeechResponse>(voiceJson)
                if (response.rawText.isNotBlank()) {
                    parseVoiceText(response.rawText)
                }
            } catch (e: Exception) {
                errorMessage = "Не удалось разобрать данные"
            }
        }
        fetchLocation()
    }
   fun fetchLocation() {
       viewModelScope.launch {
           try {
               android.util.Log.d("Location", "Запрос геолокации...")
               val location = locationProvider.getCurrentLocation()

               if (location != null) {
                   latitude = location.latitude
                   longitude = location.longitude
                   geolocation = "${location.latitude}, ${location.longitude}"
                   android.util.Log.d("Location", "Координаты получены: $geolocation")
               } else {
                   android.util.Log.e("Location", "Координаты не получены (null)")
               }
           } catch (e: Exception) {
               android.util.Log.e("Location", "Ошибка геолокации", e)
           }
       }
   }

    /** Локальный парсинг сырого текста из голосового ввода. */
    private fun parseVoiceText(text: String) {
        var workingText = text.trim()

        // Ищем название месяца, чтобы точнее определить дату
        val termRegex = Regex("""(?:срок\w*|до|на)?\s*(\d{1,2})\s+(января|февраля|марта|апреля|мая|июня|июля|августа|сентября|октября|ноября|декабря)""", RegexOption.IGNORE_CASE)
        val termMatch = termRegex.find(workingText)

        if (termMatch != null) {
            val day = termMatch.groupValues[1].toIntOrNull()
            val monthStr = termMatch.groupValues[2].lowercase(java.util.Locale.getDefault())

            val month = when {
                monthStr.startsWith("янв") -> 1
                monthStr.startsWith("фев") -> 2
                monthStr.startsWith("мар") -> 3
                monthStr.startsWith("апр") -> 4
                monthStr.startsWith("ма") -> 5
                monthStr.startsWith("июн") -> 6
                monthStr.startsWith("июл") -> 7
                monthStr.startsWith("авг") -> 8
                monthStr.startsWith("сен") -> 9
                monthStr.startsWith("окт") -> 10
                monthStr.startsWith("ноя") -> 11
                monthStr.startsWith("дек") -> 12
                else -> 0
            }

            if (day != null && month != 0) {
                val currentYear = LocalDate.now().year
                val currentMonth = LocalDate.now().monthValue

                // Если месяц уже прошел в этом году, ставим следующий год
                val year = if (month < currentMonth) currentYear + 1 else currentYear

                try {
                    val date = LocalDate.of(year, month, day)
                    term = date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                } catch (e: Exception) {
                    // Если дата некорректная
                }
            }
            // Удаляем найденную дату из текста, чтобы она не попала в другие поля
            workingText = workingText.replace(termMatch.value, "")
        }

        //  \b (граница слова) в конце, чтобы не захватывать лишние слова
        val respRegex = Regex("""(?:ответственн\w*)[:\s—\-]+([А-ЯЁ][а-яё]+(?:\s+[А-ЯЁ][а-яё]+)?)\b""", RegexOption.IGNORE_CASE)
        val respMatch = respRegex.find(workingText)
        if (respMatch != null) {
            responsible = respMatch.groupValues[1].trim()
            // Удаляем фразу про ответственного из текста
            workingText = workingText.replace(respMatch.value, "")
        }

        // Всё остальное очищаем и ставим в название
        title = workingText
            .replace(Regex("""[,\s—\-]+"""), " ") // Убираем лишние запятые и тире
            .trim()
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }
    }

    fun onTitleChange(newTitle: String) { title = newTitle; errorMessage = null }
    fun onDescriptionChange(newDesc: String) { description = newDesc }
    fun onResponsibleChange(newResp: String) { responsible = newResp; errorMessage = null }
    fun onTermChange(newTerm: String) { term = newTerm; errorMessage = null }

    /** Удаляет выбранное фото из формы. */
    fun removePhoto() {
        tempPhotoUri = null
    }
    fun saveDefect(onSuccess: () -> Unit) {
        val validationResult = validateDefectUseCase(title, responsible, term)
        if (validationResult.isFailure) {
            errorMessage = validationResult.exceptionOrNull()?.message
            return
        }

        viewModelScope.launch {
            isSaving = true
            val parsedDate = try {
                LocalDate.parse(term, DateTimeFormatter.ofPattern("dd.MM.yyyy"))
            } catch (e: Exception) {
                LocalDate.now().plusDays(7) // По умолчанию неделя
            }

            val result = createDefectUseCase(
                title = title,
                responsible = responsible,
                term = parsedDate,
                tempPhotoUri = tempPhotoUri,
                latitude = latitude,
                longitude = longitude
            )

            isSaving = false
            if (result != null) {
                onSuccess()
            } else {
                errorMessage = "Не удалось сохранить дефект"
            }
        }
    }
}

