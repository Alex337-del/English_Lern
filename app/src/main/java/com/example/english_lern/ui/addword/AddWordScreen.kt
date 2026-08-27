package com.example.english_lern.ui.addword

import android.content.Context.MODE_PRIVATE
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.english_lern.ui.theme.English_LernTheme
import com.example.english_lern.viewModels.AddWordEvent
import com.example.english_lern.viewModels.AddWordUiState
import com.example.english_lern.viewModels.NewWordViewModel

@Composable
fun AddWordScreen(
    viewModel: NewWordViewModel,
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
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Headers("Добавление новых слов")
        Spacer(modifier = Modifier.height(200.dp))
        EditableWord(
            word = uiState.word,
            translation = uiState.translation,
            wordError = uiState.wordError,
            translationError = uiState.translationError,
            onWordChange = onWordChange,
            onTranslationChange = onTranslationChange,
        )
        Spacer(
            modifier = Modifier.height(24.dp)
        )
        NewWord(onClick = onAddClick)
    }
}

@Composable
fun Headers(string: String) {
    Text(
        text = string,
        fontSize = 26.sp,
    )
}

@Composable
fun EditableWord(
    word: String,
    translation: String,
    wordError: String?,
    translationError: String?,
    onWordChange: (String) -> Unit,
    onTranslationChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = word,
            onValueChange = onWordChange,
            label = { Text("Новое слово на английском") },
            isError = wordError != null,
            supportingText = wordError?.let { { Text(it) } },
            singleLine = true,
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
            value = translation,
            onValueChange = onTranslationChange,
            label = { Text("Новый перевод") },
            isError = translationError != null,
            supportingText = translationError?.let { { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                autoCorrectEnabled = true,
                imeAction = ImeAction.Done,
                hintLocales = LocaleList(Locale("ru")),
            ),
            modifier = Modifier.fillMaxWidth(),

        )
    }
}

@Composable
fun NewWord(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(text = "Добавить новое слово")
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
        )
    }
}
