package com.example.english_lern.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.english_lern.data.WordData
import com.example.english_lern.domain.PracticeMode
import com.example.english_lern.domain.PracticeQuestion
import com.example.english_lern.domain.PracticeQuizFactory
import com.example.english_lern.domain.QuestionResult
import com.example.english_lern.domain.answersMatch
import com.example.english_lern.repositories.WordsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PracticeUiState(
    val words: List<WordData> = emptyList(),
    val mode: PracticeMode? = null,
    val questions: List<PracticeQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswer: String? = null,
    val typedAnswer: String = "",
    val isChecked: Boolean = false,
    val isCorrect: Boolean? = null,
    val results: List<QuestionResult> = emptyList(),
    val showResult: Boolean = false,
    val statusMessage: String? = null,
) {
    val newCount: Int get() = words.count { !it.isLearned }
    val learnedCount: Int get() = words.count { it.isLearned }
    val currentQuestion: PracticeQuestion? get() = questions.getOrNull(currentIndex)
    val isLastQuestion: Boolean get() = currentIndex >= questions.lastIndex
    val progress: Float
        get() = if (questions.isEmpty()) 0f else (currentIndex + 1f) / questions.size
}

class PracticeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WordsRepository.getInstance(application)

    private val _uiState = MutableStateFlow(PracticeUiState())
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.words.collect { words ->
                _uiState.update { it.copy(words = words) }
            }
        }
    }

    fun start(mode: PracticeMode) {
        val questions = PracticeQuizFactory.build(_uiState.value.words, mode)
        if (questions.isEmpty()) {
            val message = when (mode) {
                PracticeMode.LEARN -> "Сначала добавьте слова на вкладке «Добавить»"
                PracticeMode.REVIEW -> "Пока нет выученных слов. Пройдите игру с новыми словами"
            }
            _uiState.update { it.copy(statusMessage = message) }
            return
        }

        _uiState.update {
            it.copy(
                mode = mode,
                questions = questions,
                currentIndex = 0,
                selectedAnswer = null,
                typedAnswer = "",
                isChecked = false,
                isCorrect = null,
                results = emptyList(),
                showResult = false,
                statusMessage = null,
            )
        }
    }

    fun onTypedChange(value: String) {
        if (_uiState.value.isChecked) return
        _uiState.update { it.copy(typedAnswer = value) }
    }

    fun selectAnswer(answer: String) {
        val state = _uiState.value
        if (state.isChecked) return
        val question = state.currentQuestion ?: return
        checkAnswer(question, answer)
    }

    fun checkTyped() {
        val state = _uiState.value
        if (state.isChecked) return
        val question = state.currentQuestion ?: return
        val answer = state.typedAnswer.trim()
        if (answer.isBlank()) return
        checkAnswer(question, answer)
    }

    fun next() {
        val state = _uiState.value
        if (!state.isChecked) return
        if (state.isLastQuestion) {
            _uiState.update { it.copy(showResult = true) }
            return
        }
        _uiState.update {
            it.copy(
                currentIndex = it.currentIndex + 1,
                selectedAnswer = null,
                typedAnswer = "",
                isChecked = false,
                isCorrect = null,
            )
        }
    }

    fun backToMenu() {
        _uiState.update {
            it.copy(
                mode = null,
                questions = emptyList(),
                currentIndex = 0,
                selectedAnswer = null,
                typedAnswer = "",
                isChecked = false,
                isCorrect = null,
                results = emptyList(),
                showResult = false,
                statusMessage = null,
            )
        }
    }

    private fun checkAnswer(question: PracticeQuestion, answer: String) {
        val isCorrect = answersMatch(question.correctAnswer, answer)
        repository.applyAnswer(question.wordId, isCorrect)
        val result = QuestionResult(
            wordId = question.wordId,
            english = question.english,
            russian = question.russian,
            prompt = question.prompt,
            correctAnswer = question.correctAnswer,
            givenAnswer = answer,
            isCorrect = isCorrect,
        )
        _uiState.update {
            it.copy(
                selectedAnswer = answer,
                isChecked = true,
                isCorrect = isCorrect,
                results = it.results + result,
            )
        }
    }
}
