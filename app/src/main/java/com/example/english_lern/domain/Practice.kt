package com.example.english_lern.domain

import com.example.english_lern.data.WordData
import kotlin.random.Random

enum class PracticeMode {
    LEARN,
    REVIEW,
}

enum class QuizDirection {
    EN_TO_RU,
    RU_TO_EN,
}

data class PracticeQuestion(
    val wordId: Long,
    val english: String,
    val russian: String,
    val prompt: String,
    val correctAnswer: String,
    val options: List<String>,
    val direction: QuizDirection,
)

data class QuestionResult(
    val wordId: Long,
    val english: String,
    val russian: String,
    val prompt: String,
    val correctAnswer: String,
    val givenAnswer: String,
    val isCorrect: Boolean,
)

object PracticeQuizFactory {
    fun build(
        words: List<WordData>,
        mode: PracticeMode,
        maxQuestions: Int = 10,
        random: Random = Random.Default,
    ): List<PracticeQuestion> {
        val pool = when (mode) {
            PracticeMode.LEARN -> words.filter { !it.isLearned }
            PracticeMode.REVIEW -> words
                .filter { it.isLearned }
                .sortedBy { it.lastPracticedAt ?: 0L }
        }
        if (pool.isEmpty()) return emptyList()

        val selected = when (mode) {
            PracticeMode.LEARN -> pool.shuffled(random).take(maxQuestions)
            PracticeMode.REVIEW -> pool.take(maxQuestions)
        }

        return selected.map { word -> createQuestion(word, words, random) }
    }

    private fun createQuestion(
        word: WordData,
        allWords: List<WordData>,
        random: Random,
    ): PracticeQuestion {
        val toEnglish = random.nextBoolean()
        val direction = if (toEnglish) QuizDirection.RU_TO_EN else QuizDirection.EN_TO_RU
        val prompt = if (toEnglish) word.translation else word.word
        val correctAnswer = if (toEnglish) word.word else word.translation

        val distractors = allWords
            .asSequence()
            .filter { it.id != word.id }
            .map { if (toEnglish) it.word else it.translation }
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.equals(correctAnswer, ignoreCase = true) }
            .distinctBy { it.lowercase() }
            .shuffled(random)
            .take(3)
            .toList()

        val options = if (distractors.isEmpty()) {
            emptyList()
        } else {
            (distractors + correctAnswer).shuffled(random)
        }

        return PracticeQuestion(
            wordId = word.id,
            english = word.word,
            russian = word.translation,
            prompt = prompt,
            correctAnswer = correctAnswer,
            options = options,
            direction = direction,
        )
    }
}

fun answersMatch(expected: String, actual: String): Boolean {
    return expected.trim().equals(actual.trim(), ignoreCase = true)
}
