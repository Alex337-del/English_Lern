package com.example.english_lern.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.english_lern.data.TestData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update


data class TestUiState(
    val name: String = "",
    val items: List<TestData> = emptyList()
)

class TestViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(TestUiState())
    val uiState: StateFlow<TestUiState> = _uiState

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = value) }
    }

    fun addItem() {
        val name = _uiState.value.name.trim()
        if (name.isBlank()) return


        val item = TestData(
            id = +1,
            name = name
        )
        _uiState.update {
            it.copy(
                name = "",
                items = it.items + item
            )
        }
    }

}