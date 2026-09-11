package com.example.english_lern.viewModels

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.english_lern.data.OcrWordBox
import com.example.english_lern.data.SelectedStudyWord
import com.example.english_lern.domain.CaptureViewfinder
import com.example.english_lern.domain.ImageCoordinateMapper
import com.example.english_lern.domain.NormalizedRect
import com.example.english_lern.domain.OcrWordParser
import com.example.english_lern.ocr.BitmapCrop
import com.example.english_lern.ocr.StillImageOcr
import com.example.english_lern.repositories.WordsRepository
import com.example.english_lern.translation.MlKitTextTranslator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CameraTranslateUiState(
    val translatorStatus: TranslatorStatus = TranslatorStatus.Loading,
    val translatorError: String? = null,
    val snapshot: Bitmap? = null,
    val isRecognizing: Boolean = false,
    val recognizedText: String = "",
    val translatedText: String = "",
    val isTranslatingFullText: Boolean = false,
    val words: List<OcrWordBox> = emptyList(),
    val textBox: NormalizedRect? = null,
    val imageAspect: Float = 16f / 9f,
    val selected: List<SelectedStudyWord> = emptyList(),
    val dictionaryKeys: Set<String> = emptySet(),
) {
    val hasSnapshot: Boolean get() = snapshot != null
}

enum class TranslatorStatus {
    Loading,
    Ready,
    Unavailable,
}

sealed interface CameraTranslateEvent {
    data class ShowMessage(val message: String) : CameraTranslateEvent
}

class CameraTranslateViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WordsRepository.getInstance(application)
    private val translator = MlKitTextTranslator()
    private val ocr = StillImageOcr()

    private val _uiState = MutableStateFlow(CameraTranslateUiState())
    val uiState: StateFlow<CameraTranslateUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CameraTranslateEvent>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val events: SharedFlow<CameraTranslateEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.words.collect { words ->
                val keys = words.map { OcrWordParser.selectionKey(it.word) }.toSet()
                _uiState.update { state ->
                    state.copy(
                        dictionaryKeys = keys,
                        selected = state.selected.map { word ->
                            word.copy(alreadyInDictionary = word.selectionKey in keys)
                        },
                    )
                }
            }
        }
        viewModelScope.launch {
            runCatching { translator.ensureReady() }
                .onSuccess {
                    _uiState.update {
                        it.copy(translatorStatus = TranslatorStatus.Ready, translatorError = null)
                    }
                    translatePendingSelected()
                    translateFullTextIfNeeded()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            translatorStatus = TranslatorStatus.Unavailable,
                            translatorError = error.message
                                ?: "Не удалось подготовить переводчик",
                        )
                    }
                }
        }
    }

    fun retryTranslator() {
        _uiState.update {
            it.copy(translatorStatus = TranslatorStatus.Loading, translatorError = null)
        }
        viewModelScope.launch {
            runCatching { translator.ensureReady() }
                .onSuccess {
                    _uiState.update {
                        it.copy(translatorStatus = TranslatorStatus.Ready, translatorError = null)
                    }
                    translatePendingSelected()
                    translateFullTextIfNeeded()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            translatorStatus = TranslatorStatus.Unavailable,
                            translatorError = error.message
                                ?: "Не удалось подготовить переводчик",
                        )
                    }
                }
        }
    }

    fun onCaptureUnavailable() {
        _events.tryEmit(CameraTranslateEvent.ShowMessage("Камера ещё не готова. Подождите секунду."))
    }

    fun beginCapture() {
        _uiState.update { it.copy(isRecognizing = true) }
    }

    fun abortCapture() {
        _uiState.update { it.copy(isRecognizing = false) }
    }

    fun recognizeSnapshot(bitmap: Bitmap, viewWidth: Int, viewHeight: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRecognizing = true) }
            val cropped = runCatching {
                withContext(Dispatchers.Default) {
                    val cropRect = ImageCoordinateMapper.viewfinderToImageRect(
                        viewfinder = CaptureViewfinder.OCR_RECT,
                        imageWidth = bitmap.width,
                        imageHeight = bitmap.height,
                        viewWidth = viewWidth.toFloat(),
                        viewHeight = viewHeight.toFloat(),
                    )
                    BitmapCrop.crop(bitmap, cropRect)
                }
            }.getOrElse {
                _uiState.update { it.copy(isRecognizing = false) }
                _events.emit(CameraTranslateEvent.ShowMessage("Не удалось сделать снимок. Попробуйте ещё раз."))
                return@launch
            }
            val result = runCatching { ocr.recognize(cropped) }
            result.fold(
                onSuccess = { frame ->
                    if (frame.fullText.isBlank()) {
                        _uiState.update { it.copy(isRecognizing = false) }
                        _events.emit(
                            CameraTranslateEvent.ShowMessage(
                                "В рамке нет текста. Поместите слово в квадрат и снимите ещё раз.",
                            ),
                        )
                    } else {
                        _uiState.update {
                            it.copy(
                                snapshot = cropped,
                                isRecognizing = false,
                                recognizedText = frame.fullText,
                                translatedText = "",
                                isTranslatingFullText = true,
                                words = frame.words,
                                textBox = frame.textBox,
                                imageAspect = frame.imageAspect,
                                selected = emptyList(),
                            )
                        }
                        translateFullText(frame.fullText)
                        if (frame.words.size == 1) {
                            autoSelectWord(frame.words.first())
                        }
                    }
                },
                onFailure = {
                    _uiState.update { it.copy(isRecognizing = false) }
                    _events.emit(
                        CameraTranslateEvent.ShowMessage("Не удалось распознать текст. Попробуйте ещё раз."),
                    )
                },
            )
        }
    }

    fun retake() {
        _uiState.update {
            it.copy(
                snapshot = null,
                isRecognizing = false,
                recognizedText = "",
                translatedText = "",
                isTranslatingFullText = false,
                words = emptyList(),
                textBox = null,
                selected = emptyList(),
            )
        }
    }

    fun onWordTapped(boxId: Int) {
        if (!_uiState.value.hasSnapshot) return
        val visible = _uiState.value.words.firstOrNull { it.id == boxId } ?: return
        val existing = _uiState.value.selected.firstOrNull { it.boxId == boxId }
        if (existing != null) {
            _uiState.update { state ->
                state.copy(selected = state.selected.filterNot { it.boxId == boxId })
            }
            return
        }
        if (_uiState.value.selected.any { it.selectionKey == visible.selectionKey }) {
            _events.tryEmit(CameraTranslateEvent.ShowMessage("Это слово уже выбрано"))
            return
        }
        val alreadyInDictionary = repository.exists(visible.studyWord)
        val item = SelectedStudyWord(
            boxId = boxId,
            english = visible.studyWord,
            selectionKey = visible.selectionKey,
            alreadyInDictionary = alreadyInDictionary,
            isTranslating = !alreadyInDictionary,
        )
        _uiState.update { it.copy(selected = it.selected + item) }
        if (alreadyInDictionary) return
        translateWord(item.selectionKey, item.english)
    }

    fun removeSelected(selectionKey: String) {
        _uiState.update { state ->
            state.copy(selected = state.selected.filterNot { it.selectionKey == selectionKey })
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selected = emptyList()) }
    }

    fun addSelected() {
        val ready = _uiState.value.selected.filter {
            !it.alreadyInDictionary && it.translation.isNotBlank()
        }
        if (ready.isEmpty()) {
            _events.tryEmit(CameraTranslateEvent.ShowMessage("Выберите слова и дождитесь перевода"))
            return
        }
        var added = 0
        var skipped = 0
        ready.forEach { word ->
            if (repository.exists(word.english)) {
                skipped += 1
            } else {
                repository.add(english = word.english, russian = word.translation)
                added += 1
            }
        }
        val addedKeys = ready.map { it.selectionKey }.toSet()
        _uiState.update { state ->
            state.copy(
                selected = state.selected.map { word ->
                    if (word.selectionKey in addedKeys) {
                        word.copy(alreadyInDictionary = true, isTranslating = false)
                    } else {
                        word
                    }
                },
            )
        }
        val message = buildString {
            if (added > 0) append("Добавлено: $added")
            if (skipped > 0) {
                if (isNotEmpty()) append(". ")
                append("Уже в словаре: $skipped")
            }
        }
        _events.tryEmit(CameraTranslateEvent.ShowMessage(message.ifBlank { "Ничего не добавлено" }))
    }

    override fun onCleared() {
        translator.close()
        ocr.close()
        super.onCleared()
    }

    private fun autoSelectWord(visible: OcrWordBox) {
        if (_uiState.value.selected.any { it.selectionKey == visible.selectionKey }) return
        val alreadyInDictionary = repository.exists(visible.studyWord)
        val item = SelectedStudyWord(
            boxId = visible.id,
            english = visible.studyWord,
            selectionKey = visible.selectionKey,
            alreadyInDictionary = alreadyInDictionary,
            isTranslating = !alreadyInDictionary,
        )
        _uiState.update { it.copy(selected = it.selected + item) }
        if (!alreadyInDictionary) {
            translateWord(item.selectionKey, item.english)
        }
    }

    private fun translatePendingSelected() {
        _uiState.value.selected
            .filter { !it.alreadyInDictionary && it.translation.isBlank() }
            .forEach { translateWord(it.selectionKey, it.english) }
    }

    private fun translateFullTextIfNeeded() {
        val text = _uiState.value.recognizedText
        if (text.isNotBlank() && _uiState.value.translatedText.isBlank()) {
            translateFullText(text)
        }
    }

    private fun translateFullText(text: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isTranslatingFullText = true) }
            val translated = runCatching {
                translator.translate(text.take(MAX_TRANSLATE_CHARS))
            }.getOrDefault("")
            _uiState.update { state ->
                if (state.recognizedText != text) {
                    state
                } else {
                    state.copy(
                        translatedText = translated,
                        isTranslatingFullText = false,
                    )
                }
            }
        }
    }

    private fun translateWord(selectionKey: String, english: String) {
        viewModelScope.launch {
            val translation = runCatching { translator.translate(english) }.getOrDefault("")
            _uiState.update { state ->
                state.copy(
                    selected = state.selected.map { word ->
                        if (word.selectionKey != selectionKey) {
                            word
                        } else {
                            word.copy(translation = translation, isTranslating = false)
                        }
                    },
                )
            }
        }
    }

    companion object {
        private const val MAX_TRANSLATE_CHARS = 5000
    }
}
