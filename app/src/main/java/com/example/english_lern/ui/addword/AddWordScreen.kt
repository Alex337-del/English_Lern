package com.example.english_lern.ui.addword

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.english_lern.ui.theme.English_LernTheme
import com.example.english_lern.viewModels.AddWordEvent
import com.example.english_lern.viewModels.AddWordUiState
import com.example.english_lern.viewModels.NewWordViewModel

@Composable
fun AddWordScreen(
    viewModel: NewWordViewModel,
    onOpenCamera: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is AddWordEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        AddWordContent(
            uiState = uiState,
            onWordChange = viewModel::onWordChange,
            onTranslationChange = viewModel::onTranslationChange,
            onAddClick = viewModel::addWord,
            onOpenCamera = onOpenCamera,
            modifier = Modifier.padding(padding),
        )
    }
}

@Composable
fun AddWordContent(
    uiState: AddWordUiState,
    onWordChange: (String) -> Unit,
    onTranslationChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onOpenCamera: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val learned = uiState.words.count { it.isLearned }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Привет! 👋",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "Пополним словарь? Добавьте слово на английском и его перевод.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatCard(
                emoji = "📖",
                title = "В словаре",
                value = uiState.words.size.toString(),
                modifier = Modifier.weight(1f),
            )
            StatCard(
                emoji = "⭐",
                title = "Выучено",
                value = learned.toString(),
                modifier = Modifier.weight(1f),
            )
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OutlinedTextField(
                    value = uiState.word,
                    onValueChange = onWordChange,
                    label = { Text("Слово на английском 🇬🇧") },
                    placeholder = { Text("например, apple") },
                    isError = uiState.wordError != null,
                    supportingText = uiState.wordError?.let { { Text(it) } },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.None,
                        autoCorrectEnabled = true,
                        imeAction = ImeAction.Next,
                        hintLocales = LocaleList(Locale("en")),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = uiState.translation,
                    onValueChange = onTranslationChange,
                    label = { Text("Перевод на русском 🇷🇺") },
                    placeholder = { Text("например, яблоко") },
                    isError = uiState.translationError != null,
                    supportingText = uiState.translationError?.let { { Text(it) } },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        autoCorrectEnabled = true,
                        imeAction = ImeAction.Done,
                        hintLocales = LocaleList(Locale("ru")),
                    ),
                    keyboardActions = KeyboardActions(onDone = { onAddClick() }),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text("Добавить слово ✚", fontSize = 16.sp)
                }
                OutlinedButton(
                    onClick = onOpenCamera,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text("Сканировать камерой 📷", fontSize = 16.sp)
                }
            }
        }
        Text(
            text = "💡 Совет: наведите камеру на английский текст, выберите слова и сразу отправьте их в игру.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun StatCard(
    emoji: String,
    title: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(text = emoji, fontSize = 22.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AddWordScreenPreview() {
    English_LernTheme {
        AddWordContent(
            uiState = AddWordUiState(),
            onWordChange = {},
            onTranslationChange = {},
            onAddClick = {},
            onOpenCamera = {},
        )
    }
}
