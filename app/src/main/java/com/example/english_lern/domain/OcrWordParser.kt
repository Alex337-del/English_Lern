package com.example.english_lern.domain

/**
 * Достаёт из OCR-фрагмента слово, которое можно учить.
 * Отбрасывает пунктуацию, цифры и слишком короткие токены.
 */
object OcrWordParser {
    private val tokenRegex = Regex("[A-Za-z]+(?:['’][A-Za-z]+)?")

    fun extractStudyWord(raw: String): String? {
        val match = tokenRegex.find(raw.trim()) ?: return null
        val word = match.value.replace('’', '\'')
        if (word.length < 2) return null
        return word.lowercase()
    }

    fun selectionKey(word: String): String = word.lowercase()
}
