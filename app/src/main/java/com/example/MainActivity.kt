package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val gameViewModel: GameViewModel = viewModel()
                val currentScreen by gameViewModel.currentScreen.collectAsState()
                val snackbarHostState = remember { SnackbarHostState() }

                // Listens for ViewModel toast alerts and streams them directly into custom material Snackbars!
                LaunchedEffect(Unit) {
                    gameViewModel.uiMessage.collectLatest { msg ->
                        snackbarHostState.showSnackbar(
                            message = msg,
                            duration = SnackbarDuration.Short
                        )
                    }
                }

                Scaffold(
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = ShadowColors.CardBackground,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                actionColor = ShadowColors.SoftCoral,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "screen_navigation"
                        ) { screen ->
                            when (screen) {
                                AppScreen.TITLE -> {
                                    WelcomeScreen(viewModel = gameViewModel)
                                }
                                AppScreen.CHARACTER_CREATOR -> {
                                    CharacterCreatorScreen(
                                        viewModel = gameViewModel,
                                        onBack = { gameViewModel.exitGameToMenu() }
                                    )
                                }
                                AppScreen.STORY -> {
                                    StoryScreen(
                                        viewModel = gameViewModel,
                                        onBack = { gameViewModel.exitGameToMenu() }
                                    )
                                }
                                AppScreen.GAMES -> {
                                    GamesScreen(
                                        viewModel = gameViewModel,
                                        onBack = { gameViewModel.exitGameToMenu() }
                                    )
                                }
                                AppScreen.GAME_MEMORY -> {
                                    MemoryMatchGame(
                                        viewModel = gameViewModel,
                                        onBack = { gameViewModel.navigateTo(AppScreen.GAMES) }
                                    )
                                }
                                AppScreen.GAME_TRIVIA -> {
                                    TriviaGame(
                                        viewModel = gameViewModel,
                                        onBack = { gameViewModel.navigateTo(AppScreen.GAMES) }
                                    )
                                }
                                AppScreen.DASHBOARD -> {
                                    DashboardScreen(
                                        viewModel = gameViewModel,
                                        onBack = { gameViewModel.exitGameToMenu() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
