package com.example.english_lern.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OcrTextFilterTest {
    @Test
    fun picksLargestCenteredBlock() {
        val noise = OcrBlockCandidate(text = "x", left = 0, top = 0, right = 8, bottom = 8)
        val word = OcrBlockCandidate(text = "apple", left = 40, top = 40, right = 160, bottom = 90)
        val picked = OcrTextFilter.pickPrimaryBlock(
            blocks = listOf(noise, word),
            imageWidth = 200,
            imageHeight = 120,
        )
        assertEquals("apple", picked?.text)
    }

    @Test
    fun prefersBlockCloserToCenterWhenSizesSimilar() {
        val left = OcrBlockCandidate(text = "lefty", left = 0, top = 40, right = 50, bottom = 80)
        val center = OcrBlockCandidate(text = "hello", left = 75, top = 40, right = 125, bottom = 80)
        val picked = OcrTextFilter.pickPrimaryBlock(
            blocks = listOf(left, center),
            imageWidth = 200,
            imageHeight = 120,
        )
        assertEquals("hello", picked?.text)
    }

    @Test
    fun emptyBlocksReturnNull() {
        assertNull(OcrTextFilter.pickPrimaryBlock(emptyList(), 100, 100))
    }

    @Test
    fun focusedCaptureKeepsSingleCenteredWord() {
        val noise = OcrElementCandidate(
            rawText = "rn",
            studyWord = "rn",
            left = 2,
            top = 2,
            right = 18,
            bottom = 14,
        )
        val word = OcrElementCandidate(
            rawText = "apple",
            studyWord = "apple",
            left = 70,
            top = 40,
            right = 140,
            bottom = 90,
        )
        val focused = OcrTextFilter.pickFocusedCapture(
            elements = listOf(noise, word),
            imageWidth = 200,
            imageHeight = 120,
        )
        assertEquals("apple", focused?.text)
        assertEquals(1, focused?.elements?.size)
    }

    @Test
    fun focusedCaptureKeepsWholeLineWhenWordsAreSimilar() {
        val left = OcrElementCandidate(
            rawText = "good",
            studyWord = "good",
            left = 20,
            top = 40,
            right = 80,
            bottom = 80,
        )
        val right = OcrElementCandidate(
            rawText = "morning",
            studyWord = "morning",
            left = 90,
            top = 42,
            right = 180,
            bottom = 82,
        )
        val focused = OcrTextFilter.pickFocusedCapture(
            elements = listOf(left, right),
            imageWidth = 200,
            imageHeight = 120,
        )
        assertEquals("good morning", focused?.text)
        assertEquals(2, focused?.elements?.size)
    }
}
