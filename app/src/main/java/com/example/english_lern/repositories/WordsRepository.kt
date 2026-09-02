package com.example.english_lern.repositories

import android.content.Context
import androidx.core.content.edit
import com.example.english_lern.data.WordData
import org.json.JSONArray
import org.json.JSONObject

class WordsRepository(context: Context) {


    private val prefs =
        context.applicationContext.getSharedPreferences("words_prefs", Context.MODE_PRIVATE)

    fun loadPrefs(): List<WordData> {
        val json = prefs.getString(KEY_WORDS, null) ?: return emptyList()
        val array = JSONArray(json)
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    WordData(
                        id = obj.getLong("id"),
                        word = obj.getString("word"),
                        translation = obj.getString("translation")
                    )
                )
            }
        }
    }



    fun savePrefs(words: List<WordData>) {
        val array = JSONArray()
        words.forEach { word ->
            array.put(
                JSONObject().apply {
                    put("id", word.id)
                    put("word", word.word)
                    put("translation", word.translation)
                }
            )
        }
        prefs.edit {
            putString(KEY_WORDS, array.toString())
        }
    }

    private companion object {
        const val KEY_WORDS = "words"
    }

}