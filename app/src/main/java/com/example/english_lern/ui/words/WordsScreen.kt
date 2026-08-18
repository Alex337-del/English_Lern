package com.example.english_lern.ui.words

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.R
import com.example.english_lern.data.WordData
import com.example.english_lern.ui.theme.English_LernTheme

@Composable
fun WordsScreen(
    words: List<WordData>,
    modifier: Modifier = Modifier,
) {
    if (words.isEmpty()) {

        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Пока нет сохранённых слов",
                fontSize = 18.sp,
            )
        }
        return
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Слово",
                modifier = Modifier.padding(end = 10.dp, start = 10.dp)
            )
            Text(
                text = "Перевод",
                modifier = Modifier.padding(start = 10.dp)
                )
        }
        LazyColumn(modifier = modifier.fillMaxSize()) {
            items(words, key = { it.id }) { item ->
                ListItem(
                    headlineContent = {
                        Text(
                            item.translation,
                            modifier = Modifier.padding(start = 10.dp)
                        )
                    },
                    leadingContent = {
                        Text(
                            item.word,
                            modifier = Modifier.padding(end = 10.dp)
                        )
                    },
                )
                HorizontalDivider(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WordsScreenPreview() {
    English_LernTheme {
        WordsScreen(
            words = listOf(
                WordData(id = 1, word = "apple", translation = "яблоко"),
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}
