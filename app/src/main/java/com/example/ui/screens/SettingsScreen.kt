package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.launch

import com.example.viewmodel.dataStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController, viewModel: com.example.viewmodel.GameViewModel, context: android.content.Context) {
    val gameState by viewModel.gameState.collectAsState()
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            SettingSwitch(label = "Sound Effects", checked = gameState.isSoundEnabled, onCheckedChange = { 
                scope.launch { context.dataStore.edit { prefs -> prefs[viewModel.SOUND_ENABLED_KEY] = it } }
            })
            SettingSwitch(label = "Vibration", checked = gameState.isVibrationEnabled, onCheckedChange = { 
                scope.launch { context.dataStore.edit { prefs -> prefs[viewModel.VIBRATION_ENABLED_KEY] = it } }
            })
            
            Spacer(modifier = Modifier.height(16.dp))
            Text("Controls", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = gameState.isSwipeControls, 
                    onClick = { 
                        scope.launch { 
                            context.dataStore.edit { it[viewModel.SWIPE_CONTROLS_KEY] = true }
                        }
                    }
                )
                Text("Swipe", modifier = Modifier.padding(end = 16.dp))
                RadioButton(
                    selected = !gameState.isSwipeControls, 
                    onClick = { 
                        scope.launch { 
                            context.dataStore.edit { it[viewModel.SWIPE_CONTROLS_KEY] = false }
                        }
                    }
                )
                Text("D-Pad Buttons")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Theme", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = !gameState.isClassicTheme, 
                    onClick = { 
                        scope.launch { 
                            context.dataStore.edit { it[viewModel.CLASSIC_THEME_KEY] = false }
                        }
                    }
                )
                Text("Neo-Retro", modifier = Modifier.padding(end = 16.dp))
                RadioButton(
                    selected = gameState.isClassicTheme, 
                    onClick = { 
                        scope.launch { 
                            context.dataStore.edit { it[viewModel.CLASSIC_THEME_KEY] = true }
                        }
                    }
                )
                Text("Classic (Nokia Style)")
            }
        }
    }
}

@Composable
fun SettingSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
