package com.example.english_lern.data

import com.example.english_lern.domain.NormalizedRect

data class OcrWordBox(
    val id: Int,
    val text: String,
    val studyWord: String,
    val selectionKey: String,
    val box: NormalizedRect,
)

data class OcrFrameResult(
    val fullText: String,
    val words: List<OcrWordBox>,
    val imageAspect: Float,
    val textBox: NormalizedRect? = null,
)

data class SelectedStudyWord(
    val boxId: Int,
    val english: String,
    val selectionKey: String,
    val translation: String = "",
    val alreadyInDictionary: Boolean = false,
    val isTranslating: Boolean = false,
)
