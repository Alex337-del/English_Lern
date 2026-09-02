package com.example.english_lern.ui.navigation

import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.School
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.english_lern.R

sealed class AppDestination(
    val route: String,
    val title: String,
    @param:DrawableRes val iconRes: Int,
) {
    data object AddWord : AppDestination(
        route = "add_word",
        title = "Главная ",
        iconRes = R.drawable.baseline_home_24,
    )

    data object Practice : AppDestination(
        route = "practice",
        title = "Играть",
        iconRes = R.drawable.outline_box_24,
    )

    data object Words : AppDestination(
        route = "words",
        title = "Все слова",
        iconRes = R.drawable.outline_adb_24,
    )
    data object Test : AppDestination(
        route = "test",
        title = "Проверка",
        iconRes =  R.drawable.baseline_home_24,
    )
    companion object {
        val bottomBarItems: List<AppDestination> = listOf(AddWord, Practice, Words, Test)
    }
}
