package com.example.english_lern.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OcrWordParserTest {
    @Test
    fun stripsPunctuation() {
        assertEquals("hello", OcrWordParser.extractStudyWord("Hello,"))
        assertEquals("world", OcrWordParser.extractStudyWord("world!"))
        assertEquals("book", OcrWordParser.extractStudyWord("«book»"))
    }

    @Test
    fun keepsContractions() {
        assertEquals("don't", OcrWordParser.extractStudyWord("don't"))
        assertEquals("don't", OcrWordParser.extractStudyWord("don’t"))
    }

    @Test
    fun rejectsShortAndNonEnglish() {
        assertNull(OcrWordParser.extractStudyWord("a"))
        assertNull(OcrWordParser.extractStudyWord("I"))
        assertNull(OcrWordParser.extractStudyWord("123"))
        assertNull(OcrWordParser.extractStudyWord("кот"))
        assertNull(OcrWordParser.extractStudyWord(""))
    }

    @Test
    fun storesStudyWordInLowercase() {
        assertEquals("soup", OcrWordParser.extractStudyWord("Soup"))
        assertEquals("soup", OcrWordParser.extractStudyWord("SOUP"))
    }

    @Test
    fun selectionKeyIsCaseInsensitive() {
        assertEquals("apple", OcrWordParser.selectionKey("Apple"))
        assertEquals("apple", OcrWordParser.selectionKey("APPLE"))
    }
}
