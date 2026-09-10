package com.example.english_lern.ui.settings


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.english_lern.viewModels.TestViewModel
import org.intellij.lang.annotations.JdkConstants


@Composable
fun SettingsScreen(viewModel: TestViewModel) {
    val items by viewModel.item.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Экран настроек")
        Button(onClick = viewModel::addItem) { }
            LazyColumn() {
                items(items) { person ->
                    Text("${person.name} ${person.lastName}")
                }
            }
    }

}


@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SettingsContentPreview() {

}