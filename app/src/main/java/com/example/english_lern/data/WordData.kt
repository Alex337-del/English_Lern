package com.example.english_lern.data

/**
 * Слово словаря (bounded context: Vocabulary).
 *
 * Lifecycle:
 * New → Learned — верный ответ в игре
 * Learned → New — ошибка в режиме повторения старых слов
 */
data class WordData(
    val id: Long,
    val word: String,
    val translation: String,
    val isLearned: Boolean = false,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val lastPracticedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
)
