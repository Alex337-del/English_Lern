package com.example.english_lern.ui.practice

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.english_lern.ui.theme.English_LernTheme

@Composable
fun PracticeScreen(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Тренировка скоро появится",
            fontSize = 18.sp,
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PracticeScreenPreview() {
    English_LernTheme {
        PracticeScreen()
    }
}
