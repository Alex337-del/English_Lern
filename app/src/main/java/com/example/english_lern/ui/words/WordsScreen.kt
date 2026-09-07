package com.example.english_lern.ui.words

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.english_lern.data.WordData
import com.example.english_lern.ui.theme.CorrectGreenSoft
import com.example.english_lern.ui.theme.English_LernTheme

private enum class WordsFilter {
    ALL,
    LEARNING,
    LEARNED,
}

@Composable
fun WordsScreen(
    words: List<WordData>,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by rememberSaveable { mutableStateOf(WordsFilter.ALL) }
    val learningCount = words.count { !it.isLearned }
    val learnedCount = words.count { it.isLearned }
    val visibleWords = when (filter) {
        WordsFilter.ALL -> words
        WordsFilter.LEARNING -> words.filter { !it.isLearned }
        WordsFilter.LEARNED -> words.filter { it.isLearned }
    }.sortedByDescending { it.id }

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Мои списки 📚",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = filter == WordsFilter.ALL,
                onClick = { filter = WordsFilter.ALL },
                label = { Text("Все · ${words.size}") },
            )
            FilterChip(
                selected = filter == WordsFilter.LEARNING,
                onClick = { filter = WordsFilter.LEARNING },
                label = { Text("🌱 Учу · $learningCount") },
            )
            FilterChip(
                selected = filter == WordsFilter.LEARNED,
                onClick = { filter = WordsFilter.LEARNED },
                label = { Text("⭐ Выучены · $learnedCount") },
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        if (visibleWords.isEmpty()) {
            EmptyState(
                filter = filter,
                dictionaryEmpty = words.isEmpty(),
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(visibleWords, key = { it.id }) { item ->
                    WordCard(word = item, onDelete = { onDelete(item.id) })
                }
            }
        }
    }
}

@Composable
private fun WordCard(
    word: WordData,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (word.isLearned) "⭐" else "🌱",
                fontSize = 26.sp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = word.word,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = word.translation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StatusChip(isLearned = word.isLearned)
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Удалить ${word.word}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StatusChip(isLearned: Boolean) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isLearned) {
            CorrectGreenSoft
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
    ) {
        Text(
            text = if (isLearned) "Выучено" else "Учу",
            style = MaterialTheme.typography.labelMedium,
            color = if (isLearned) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            },
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun EmptyState(
    filter: WordsFilter,
    dictionaryEmpty: Boolean,
    modifier: Modifier = Modifier,
) {
    val (emoji, message) = when {
        dictionaryEmpty -> "📭" to "Пока здесь пусто.\nДобавьте первые слова на вкладке «Добавить»!"
        filter == WordsFilter.LEARNED -> "🌱" to "Выученных слов пока нет.\nСыграйте в игру — и они появятся здесь со звёздочкой!"
        filter == WordsFilter.LEARNING -> "🎉" to "Все слова выучены!\nЗагляните в «Повторение», чтобы не забыть."
        else -> "📭" to "Пока здесь пусто."
    }
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(32.dp),
        ) {
            Text(text = emoji, fontSize = 56.sp)
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WordsScreenPreview() {
    English_LernTheme {
        WordsScreen(
            words = listOf(
                WordData(id = 1, word = "apple", translation = "яблоко", isLearned = true),
                WordData(id = 2, word = "cat", translation = "кот"),
            ),
            onDelete = {},
        )
    }
}
