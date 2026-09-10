package com.example.english_lern.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.english_lern.data.TestData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class TestViewModel(application: Application) : AndroidViewModel(application) {

    private val _item = MutableStateFlow<List<TestData>>(emptyList())
    val item: StateFlow<List<TestData>> = _item
    val name: String = ""
    val lastName: String = ""

    val itemsListTest = listOf(
        TestData("Sasha", "Saroka"),
        TestData("Sasha", "Saroka"),
        TestData("Sasha", "Saroka"),
        TestData("Sasha", "Saroka"),

        )

    fun addItem() {
        _item.update { items ->
            items + itemsListTest
        }
    }

    fun addNewName() {

    }
    fun addNewLastName(value: String){

    }

}
