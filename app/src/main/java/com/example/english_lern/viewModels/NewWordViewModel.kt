package com.example.english_lern.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.english_lern.data.WordData
import com.example.english_lern.repositories.WordsRepository
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddWordUiState(
    val word: String = "",
    val translation: String = "",
    val wordError: String? = null,
    val translationError: String? = null,
    val words: List<WordData> = emptyList(),
)

sealed interface AddWordEvent {
    data class ShowMessage(val message: String) : AddWordEvent
}

class NewWordViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WordsRepository(application)

    private val _uiState = MutableStateFlow(
        AddWordUiState(words = repository.loadPrefs())
    )

    val uiState: StateFlow<AddWordUiState> = _uiState.asStateFlow()


    private val _events = MutableSharedFlow<AddWordEvent>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    val events: SharedFlow<AddWordEvent> = _events.asSharedFlow()

    private var nextId = (_uiState.value.words.maxOfOrNull { it.id } ?: 0L) + 1L

    // получаем настройки
    fun onWordChange(value: String) {
        _uiState.update { it.copy(word = value, wordError = null) }
    }

    fun onTranslationChange(value: String) {
        _uiState.update { it.copy(translation = value, translationError = null) }
    }

    fun addWord() {
        val current = _uiState.value
        val word = current.word.trim()
        val translation = current.translation.trim()

        val wordError = if (word.isBlank()) "Введите слово" else null
        val translationError = if (translation.isBlank()) "Введите перевод" else null

        if (wordError != null || translationError != null) {
            _uiState.update {
                it.copy(wordError = wordError, translationError = translationError)
            }
            return
        }

        val isDuplicate = current.words.any { saved ->
            saved.word.equals(word, ignoreCase = true)
        }
        if (isDuplicate) {
            _events.tryEmit(AddWordEvent.ShowMessage("Такое слово уже есть"))
            return
        }

        val newWord = WordData(
            id = nextId++,
            word = word,
            translation = translation,
        )
        _uiState.update {
            it.copy(
                word = "",
                translation = "",
                words = it.words + newWord,
            )
        }
        repository.savePrefs(_uiState.value.words)
        viewModelScope.launch {
            _events.emit(AddWordEvent.ShowMessage("Слово добавлено"))
        }
    }

}
