package com.example.english_lern.domain

import com.example.english_lern.data.WordData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PracticeQuizFactoryTest {
    @Test
    fun learnModeUsesOnlyNewWords() {
        val words = listOf(
            WordData(1, "cat", "кот"),
            WordData(2, "dog", "собака", isLearned = true),
            WordData(3, "sun", "солнце"),
        )
        val questions = PracticeQuizFactory.build(words, PracticeMode.LEARN, random = Random(1))
        assertEquals(setOf(1L, 3L), questions.map { it.wordId }.toSet())
    }

    @Test
    fun reviewModeUsesOldestLearnedWordsFirst() {
        val words = listOf(
            WordData(1, "new", "новый"),
            WordData(2, "old", "старый", isLearned = true, lastPracticedAt = 10),
            WordData(3, "older", "ещё старше", isLearned = true, lastPracticedAt = 1),
        )
        val questions = PracticeQuizFactory.build(words, PracticeMode.REVIEW, maxQuestions = 1)
        assertEquals(3L, questions.single().wordId)
    }

    @Test
    fun answersMatchIgnoresCaseAndSpaces() {
        assertTrue(answersMatch("Apple", " apple "))
        assertFalse(answersMatch("apple", "aple"))
    }
}
