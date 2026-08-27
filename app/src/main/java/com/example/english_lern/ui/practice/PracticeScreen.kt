package com.example.english_lern.ui.practice

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.english_lern.data.WordData
import com.example.english_lern.ui.theme.English_LernTheme
import com.example.english_lern.viewModels.NewWordViewModel
import androidx.compose.runtime.collectAsState

@Composable
fun PracticeScreen(
    viewModel: NewWordViewModel = viewModel(),
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        if (viewModel.uiState.collectAsState().value.words.isEmpty()) {
            Text("Список пока пуст")
        }
        ItemList(viewModel.uiState.collectAsState().value.words)
    }
}


@Composable
fun PracticeWords() {
    Column(
    ) {
        Text(text = "Первое слово", modifier = Modifier.padding(40.dp))
        Text(text = "Второе слово")
        Text(text = "Третье слово")
        Text(text = "Четвертое слово")
    }
}

@Composable
fun ItemList(langs: List<WordData>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(){
            Text("Слова")
        }
        items(langs) { item ->
            Text(item.word, fontSize = 24.sp)
            Text(item.translation, fontSize = 24.sp)
        }

    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PracticeScreenPreview() {
    English_LernTheme {
        PracticeScreen()
    }
}
