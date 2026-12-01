package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun MainMenuScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "SNAKE",
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.padding(bottom = 48.dp)
        )

        Button(
            onClick = { navController.navigate("game") },
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .padding(bottom = 16.dp)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Play Game", style = MaterialTheme.typography.titleMedium)
        }

        OutlinedButton(
            onClick = { navController.navigate("highscore") },
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .padding(bottom = 16.dp)
                .height(48.dp)
        ) {
            Text("High Score")
        }

        OutlinedButton(
            onClick = { navController.navigate("settings") },
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .padding(bottom = 16.dp)
                .height(48.dp)
        ) {
            Text("Settings")
        }

        OutlinedButton(
            onClick = { navController.navigate("about") },
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(48.dp)
        ) {
            Text("About")
        }
    }
}
