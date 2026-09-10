package com.example.english_lern.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.english_lern.ui.addword.AddWordScreen
import com.example.english_lern.ui.practice.PracticeScreen
import com.example.english_lern.ui.settings.SettingsScreen
import com.example.english_lern.ui.words.WordsScreen
import com.example.english_lern.viewModels.NewWordViewModel
import com.example.english_lern.viewModels.PracticeViewModel
import com.example.english_lern.viewModels.TestViewModel

@Composable
fun EnglishLernApp(
    viewModel: NewWordViewModel = viewModel(),
    viewModelTest: TestViewModel = viewModel(),
    practiceViewModel: PracticeViewModel = viewModel(),
    navController: NavHostController = rememberNavController(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppDestination.bottomBarItems.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.title,
                            )
                        },
                        label = { Text(destination.title) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.AddWord.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(tween(220)) },
            exitTransition = { fadeOut(tween(220)) },
            popEnterTransition = { fadeIn(tween(220)) },
            popExitTransition = { fadeOut(tween(220)) },
        ) {
            composable(AppDestination.AddWord.route) {
                AddWordScreen(viewModel = viewModel)
            }
            composable(AppDestination.Practice.route) {
                PracticeScreen(viewModel = practiceViewModel)
            }
            composable(AppDestination.Words.route) {
                WordsScreen(
                    words = uiState.words,
                    onDelete = viewModel::deleteWord,
                )

            }
            composable(AppDestination.Settings.route) {
                SettingsScreen(viewModel = viewModelTest)
            }

        }
    }
}
