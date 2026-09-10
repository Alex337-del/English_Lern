package com.example.english_lern.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector

sealed class AppDestination(
    val route: String,
    val title: String,
    val icon: ImageVector,
) {
    data object AddWord : AppDestination(
        route = "add_word",
        title = "Добавить",
        icon = Icons.Default.Add,
    )

    data object Practice : AppDestination(
        route = "practice",
        title = "Игра",
        icon = Icons.Default.SportsEsports,
    )

    data object Words : AppDestination(
        route = "words",
        title = "Списки",
        icon = Icons.AutoMirrored.Filled.MenuBook,
    )

    data object Settings : AppDestination(
        route = "settings",
        title = "Настройки",
        icon = Icons.Default.Settings,
    )

    companion object {
        val bottomBarItems: List<AppDestination> = listOf(AddWord, Practice, Words, Settings)
    }
}
