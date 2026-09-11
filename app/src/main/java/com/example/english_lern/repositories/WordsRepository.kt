package com.example.english_lern.repositories

import android.content.Context
import androidx.core.content.edit
import com.example.english_lern.data.WordData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject

/**
 * Контракт между Vocabulary и Practice: единый источник правды по словам.
 */
class WordsRepository private constructor(context: Context) {
    private val prefs =
        context.applicationContext.getSharedPreferences("words_prefs", Context.MODE_PRIVATE)

    private val _words = MutableStateFlow(loadFromDisk())
    val words: StateFlow<List<WordData>> = _words.asStateFlow()

    fun exists(word: String): Boolean {
        return _words.value.any { it.word.equals(word.trim(), ignoreCase = true) }
    }

    fun add(english: String, russian: String): WordData {
        val item = WordData(
            id = nextId(),
            word = english.trim().lowercase(),
            translation = russian.trim(),
        )
        _words.update { it + item }
        persist()
        return item
    }

    fun delete(id: Long) {
        _words.update { list -> list.filterNot { it.id == id } }
        persist()
    }

    fun applyAnswer(wordId: Long, isCorrect: Boolean) {
        val now = System.currentTimeMillis()
        _words.update { list ->
            list.map { word ->
                if (word.id != wordId) {
                    word
                } else {
                    word.copy(
                        isLearned = isCorrect,
                        correctCount = word.correctCount + if (isCorrect) 1 else 0,
                        wrongCount = word.wrongCount + if (isCorrect) 0 else 1,
                        lastPracticedAt = now,
                    )
                }
            }
        }
        persist()
    }

    private fun nextId(): Long = (_words.value.maxOfOrNull { it.id } ?: 0L) + 1L

    private fun loadFromDisk(): List<WordData> {
        val json = prefs.getString(KEY_WORDS, null) ?: return emptyList()
        val array = JSONArray(json)
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    WordData(
                        id = obj.getLong("id"),
                        word = obj.getString("word"),
                        translation = obj.getString("translation"),
                        isLearned = obj.optBoolean("isLearned", false),
                        correctCount = obj.optInt("correctCount", 0),
                        wrongCount = obj.optInt("wrongCount", 0),
                        lastPracticedAt = obj.optionalLong("lastPracticedAt"),
                        createdAt = obj.optLong("createdAt", 0L),
                    )
                )
            }
        }
    }

    private fun persist() {
        val array = JSONArray()
        _words.value.forEach { word ->
            array.put(
                JSONObject().apply {
                    put("id", word.id)
                    put("word", word.word)
                    put("translation", word.translation)
                    put("isLearned", word.isLearned)
                    put("correctCount", word.correctCount)
                    put("wrongCount", word.wrongCount)
                    put("lastPracticedAt", word.lastPracticedAt ?: JSONObject.NULL)
                    put("createdAt", word.createdAt)
                }
            )
        }
        prefs.edit {
            putString(KEY_WORDS, array.toString())
        }
    }

    private fun JSONObject.optionalLong(key: String): Long? {
        if (!has(key) || isNull(key)) return null
        return optLong(key)
    }

    companion object {
        private const val KEY_WORDS = "words"

        @Volatile
        private var instance: WordsRepository? = null

        fun getInstance(context: Context): WordsRepository {
            return instance ?: synchronized(this) {
                instance ?: WordsRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
