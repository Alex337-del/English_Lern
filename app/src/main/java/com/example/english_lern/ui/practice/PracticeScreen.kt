package com.example.english_lern.ui.practice

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.english_lern.domain.PracticeMode
import com.example.english_lern.domain.PracticeQuestion
import com.example.english_lern.domain.QuestionResult
import com.example.english_lern.domain.QuizDirection
import com.example.english_lern.ui.theme.CorrectGreen
import com.example.english_lern.ui.theme.CorrectGreenSoft
import com.example.english_lern.ui.theme.English_LernTheme
import com.example.english_lern.ui.theme.ErrorRed
import com.example.english_lern.ui.theme.ErrorRedSoft
import com.example.english_lern.viewModels.PracticeUiState
import com.example.english_lern.viewModels.PracticeViewModel

private val praises = listOf(
    "Отлично! 🎉",
    "Супер! ⭐",
    "Так держать! 💪",
    "Верно! 🌟",
    "Здорово! 🚀",
)

private val encouragements = listOf(
    "Ничего страшного 💙",
    "Почти получилось! 🌱",
    "Запомним вместе 🤝",
    "В следующий раз точно выйдет! 🍀",
)

@Composable
fun PracticeScreen(
    viewModel: PracticeViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PracticeContent(
        uiState = uiState,
        onStartLearn = { viewModel.start(PracticeMode.LEARN) },
        onStartReview = { viewModel.start(PracticeMode.REVIEW) },
        onSelectAnswer = viewModel::selectAnswer,
        onTypedChange = viewModel::onTypedChange,
        onCheckTyped = viewModel::checkTyped,
        onNext = viewModel::next,
        onBackToMenu = viewModel::backToMenu,
        modifier = modifier,
    )
}

@Composable
fun PracticeContent(
    uiState: PracticeUiState,
    onStartLearn: () -> Unit,
    onStartReview: () -> Unit,
    onSelectAnswer: (String) -> Unit,
    onTypedChange: (String) -> Unit,
    onCheckTyped: () -> Unit,
    onNext: () -> Unit,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val question = uiState.currentQuestion
    when {
        uiState.showResult -> ResultContent(
            results = uiState.results,
            onBackToMenu = onBackToMenu,
            onPlayAgain = {
                when (uiState.mode) {
                    PracticeMode.LEARN -> onStartLearn()
                    PracticeMode.REVIEW -> onStartReview()
                    null -> onBackToMenu()
                }
            },
            modifier = modifier,
        )
        question != null -> QuestionContent(
            uiState = uiState,
            question = question,
            onSelectAnswer = onSelectAnswer,
            onTypedChange = onTypedChange,
            onCheckTyped = onCheckTyped,
            onNext = onNext,
            onBackToMenu = onBackToMenu,
            modifier = modifier,
        )
        else -> ModeSelectContent(
            uiState = uiState,
            onStartLearn = onStartLearn,
            onStartReview = onStartReview,
            modifier = modifier,
        )
    }
}

@Composable
private fun ModeSelectContent(
    uiState: PracticeUiState,
    onStartLearn: () -> Unit,
    onStartReview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Время игры! 🎮",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "Отвечайте верно — и слово получит звёздочку «выучено». Ошиблись? Не беда, слово вернётся в изучение.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ModeCard(
            emoji = "🌱",
            title = "Новые слова",
            description = "Викторина по словам, которые вы ещё учите.",
            countLabel = "${uiState.newCount} к изучению",
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            enabled = uiState.newCount > 0,
            onClick = onStartLearn,
        )
        ModeCard(
            emoji = "🔁",
            title = "Повторение",
            description = "Сначала слова, которые повторяли давно, — чтобы не забыть.",
            countLabel = "${uiState.learnedCount} выученных",
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            enabled = uiState.learnedCount > 0,
            onClick = onStartReview,
        )
        uiState.statusMessage?.let { message ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    text = "💡 $message",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun ModeCard(
    emoji: String,
    title: String,
    description: String,
    countLabel: String,
    containerColor: Color,
    contentColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(text = emoji, fontSize = 36.sp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = contentColor,
                    )
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor.copy(alpha = 0.8f),
                    )
                }
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor.copy(alpha = 0.85f),
            )
            Button(
                onClick = onClick,
                enabled = enabled,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (enabled) "Поехали! 🚀" else "Пока нечего играть")
            }
        }
    }
}

@Composable
private fun QuestionContent(
    uiState: PracticeUiState,
    question: PracticeQuestion,
    onSelectAnswer: (String) -> Unit,
    onTypedChange: (String) -> Unit,
    onCheckTyped: () -> Unit,
    onNext: () -> Unit,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val promptHint = when (question.direction) {
        QuizDirection.RU_TO_EN -> "Как это будет по-английски? 🇬🇧"
        QuizDirection.EN_TO_RU -> "Как это будет по-русски? 🇷🇺"
    }
    val modeTitle = when (uiState.mode) {
        PracticeMode.LEARN -> "🌱 Новые слова"
        PracticeMode.REVIEW -> "🔁 Повторение"
        null -> "Игра"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = modeTitle, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${uiState.currentIndex + 1} из ${uiState.questions.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { uiState.progress },
            modifier = Modifier.fillMaxWidth(),
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp, horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = promptHint,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }

        if (question.options.isEmpty()) {
            OutlinedTextField(
                value = uiState.typedAnswer,
                onValueChange = onTypedChange,
                label = { Text("Ваш ответ ✍️") },
                enabled = !uiState.isChecked,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onCheckTyped() }),
                modifier = Modifier.fillMaxWidth(),
            )
            if (!uiState.isChecked) {
                Button(
                    onClick = onCheckTyped,
                    enabled = uiState.typedAnswer.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text("Проверить", fontSize = 16.sp)
                }
            }
        } else {
            question.options.forEach { option ->
                val colors = optionButtonColors(
                    option = option,
                    correctAnswer = question.correctAnswer,
                    selectedAnswer = uiState.selectedAnswer,
                    isChecked = uiState.isChecked,
                )
                Button(
                    onClick = { onSelectAnswer(option) },
                    enabled = !uiState.isChecked,
                    colors = colors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text(option, fontSize = 16.sp)
                }
            }
        }

        AnimatedVisibility(
            visible = uiState.isChecked,
            enter = fadeIn() + slideInVertically { it / 2 },
        ) {
            val isCorrect = uiState.isCorrect == true
            val message = if (isCorrect) {
                praises[(question.wordId % praises.size).toInt()]
            } else {
                encouragements[(question.wordId % encouragements.size).toInt()]
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCorrect) CorrectGreenSoft else ErrorRedSoft,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isCorrect) CorrectGreen else ErrorRed,
                    )
                    Text(
                        text = if (isCorrect) {
                            "Слово получило звёздочку «выучено» ⭐"
                        } else {
                            "Правильный ответ: ${question.correctAnswer}. Слово вернётся в изучение."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (uiState.isChecked) {
            Button(
                onClick = onNext,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(
                    text = if (uiState.isLastQuestion) "К результату 🏁" else "Дальше ➜",
                    fontSize = 16.sp,
                )
            }
        } else {
            OutlinedButton(
                onClick = onBackToMenu,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("К выбору режима")
            }
        }
    }
}

@Composable
private fun optionButtonColors(
    option: String,
    correctAnswer: String,
    selectedAnswer: String?,
    isChecked: Boolean,
) = when {
    isChecked && option.equals(correctAnswer, ignoreCase = true) -> {
        ButtonDefaults.buttonColors(
            containerColor = CorrectGreen,
            contentColor = Color.White,
            disabledContainerColor = CorrectGreen,
            disabledContentColor = Color.White,
        )
    }
    isChecked && option.equals(selectedAnswer, ignoreCase = true) -> {
        ButtonDefaults.buttonColors(
            containerColor = ErrorRed,
            contentColor = Color.White,
            disabledContainerColor = ErrorRed,
            disabledContentColor = Color.White,
        )
    }
    else -> ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun ResultContent(
    results: List<QuestionResult>,
    onBackToMenu: () -> Unit,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val correctCount = results.count { it.isCorrect }
    val trophy = when {
        results.isEmpty() -> "🎯"
        correctCount == results.size -> "🏆"
        correctCount >= results.size / 2 -> "🎉"
        else -> "🌱"
    }
    val headline = when {
        results.isEmpty() -> "Результат"
        correctCount == results.size -> "Идеально!"
        correctCount >= results.size / 2 -> "Хорошая работа!"
        else -> "Продолжаем тренироваться!"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = trophy, fontSize = 64.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = headline,
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = "$correctCount из ${results.size} верно",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        results.forEach { result ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (result.isCorrect) {
                        CorrectGreenSoft
                    } else {
                        ErrorRedSoft
                    },
                ),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = if (result.isCorrect) "✅" else "🔁",
                        fontSize = 24.sp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${result.english} — ${result.russian}",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = if (result.isCorrect) {
                                "Выучено ⭐"
                            } else {
                                "Вернётся в изучение · ваш ответ: ${result.givenAnswer}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = onPlayAgain,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text("Играть ещё 🔁", fontSize = 16.sp)
        }
        OutlinedButton(
            onClick = onBackToMenu,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("К выбору режима")
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PracticeScreenPreview() {
    English_LernTheme {
        PracticeContent(
            uiState = PracticeUiState(),
            onStartLearn = {},
            onStartReview = {},
            onSelectAnswer = {},
            onTypedChange = {},
            onCheckTyped = {},
            onNext = {},
            onBackToMenu = {},
        )
    }
}
