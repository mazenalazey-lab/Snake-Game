package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CrashReportScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HighScoreScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs = getSharedPreferences("crash_prefs", Context.MODE_PRIVATE)
            var hasCrash by remember { mutableStateOf(prefs.getBoolean("has_crash", false)) }

            if (hasCrash) {
                val crashClass = prefs.getString("crash_class", "") ?: ""
                val crashMessage = prefs.getString("crash_message", "") ?: ""
                val stackTrace = prefs.getString("crash_stack_trace", "") ?: ""
                
                MyApplicationTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        CrashReportScreen(
                            crashClass = crashClass,
                            crashMessage = crashMessage,
                            stackTrace = stackTrace,
                            onClear = {
                                prefs.edit().clear().apply()
                                hasCrash = false
                            }
                        )
                    }
                }
            } else {
                val navController = rememberNavController()
                val gameViewModel: GameViewModel = viewModel()
                val gameState by gameViewModel.gameState.collectAsState()

                MyApplicationTheme(isClassicTheme = gameState.isClassicTheme) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        NavHost(navController = navController, startDestination = "main_menu") {
                            composable("main_menu") {
                                MainMenuScreen(navController)
                            }
                            composable("game") {
                                // Automatically start game when entering screen for now
                                androidx.compose.runtime.LaunchedEffect(Unit) {
                                    gameViewModel.startGame()
                                }
                                GameScreen(navController, gameViewModel)
                            }
                            composable("highscore") {
                                HighScoreScreen(navController, gameViewModel)
                            }
                            composable("settings") {
                                SettingsScreen(navController, gameViewModel, androidx.compose.ui.platform.LocalContext.current)
                            }
                            composable("about") {
                                AboutScreen(navController)
                            }
                        }
                    }
                }
            }
        }
    }
}
