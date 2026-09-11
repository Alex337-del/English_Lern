package com.example.english_lern.translation

import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await

class MlKitTextTranslator {
    private val mutex = Mutex()
    private val translator: Translator = Translation.getClient(
        TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.ENGLISH)
            .setTargetLanguage(TranslateLanguage.RUSSIAN)
            .build(),
    )
    @Volatile
    private var ready = false

    suspend fun ensureReady() {
        mutex.withLock {
            if (ready) return
            translator.downloadModelIfNeeded().await()
            ready = true
        }
    }

    suspend fun translate(text: String): String {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return ""
        ensureReady()
        return translator.translate(trimmed).await()
    }

    fun close() {
        translator.close()
    }
}
