package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.example.R
import com.example.model.Direction
import com.example.model.GameState
import com.example.model.GameStatus
import com.example.model.FoodType
import com.example.model.PowerUpType
import com.example.viewmodel.GameViewModel
import kotlin.math.abs

import androidx.compose.ui.platform.LocalContext
import com.example.audio.RetroSoundManager
import com.example.audio.HapticManager
import com.example.model.GameEvent
import androidx.compose.animation.core.animateFloat

@Composable
fun GameScreen(
    navController: NavController,
    viewModel: GameViewModel
) {
    val gameState by viewModel.gameState.collectAsState()
    val context = LocalContext.current
    
    val soundManager = remember { RetroSoundManager() }
    val hapticManager = remember { HapticManager(context) }

    DisposableEffect(Unit) {
        onDispose {
            soundManager.release()
            if (viewModel.gameState.value.status == GameStatus.PLAYING) {
                viewModel.pauseGame()
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.gameEvent.collect { event: GameEvent ->
            when (event) {
                is GameEvent.EatNormal -> {
                    if (gameState.isSoundEnabled) soundManager.playEatNormal()
                    if (gameState.isVibrationEnabled) hapticManager.vibrateEatNormal()
                }
                is GameEvent.EatGolden -> {
                    if (gameState.isSoundEnabled) soundManager.playEatGolden()
                    if (gameState.isVibrationEnabled) hapticManager.vibrateEatGolden()
                }
                is GameEvent.EatRare -> {
                    if (gameState.isSoundEnabled) soundManager.playEatRare()
                    if (gameState.isVibrationEnabled) hapticManager.vibrateEatRare()
                }
                is GameEvent.PickUpPowerUp -> {
                    if (gameState.isSoundEnabled) soundManager.playPowerUp()
                    if (gameState.isVibrationEnabled) hapticManager.vibratePowerUp()
                }
                is GameEvent.LevelUp -> {
                    if (gameState.isSoundEnabled) soundManager.playLevelUp()
                    if (gameState.isVibrationEnabled) hapticManager.vibrateLevelUp()
                }
                is GameEvent.GameOver -> {
                    if (gameState.isSoundEnabled) soundManager.playGameOver()
                    if (gameState.isVibrationEnabled) hapticManager.vibrateGameOver()
                }
            }
        }
    }
    
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                if (viewModel.gameState.value.status == GameStatus.PLAYING) {
                    viewModel.pauseGame()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(Unit) {
                if (gameState.isSwipeControls && gameState.status == GameStatus.PLAYING) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val (x, y) = dragAmount
                        if (abs(x) > abs(y)) {
                            if (x > 0) viewModel.changeDirection(Direction.RIGHT)
                            else viewModel.changeDirection(Direction.LEFT)
                        } else {
                            if (y > 0) viewModel.changeDirection(Direction.DOWN)
                            else viewModel.changeDirection(Direction.UP)
                        }
                    }
                }
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(gameState, onPauseClick = { viewModel.pauseGame() })
            
            if (gameState.activePowerUp != null) {
                val pName = when(gameState.activePowerUp) {
                    PowerUpType.SPEED -> "⚡ SPEED BOOST"
                    PowerUpType.SLOW -> "🐢 SLOW TIME"
                    PowerUpType.MULTIPLIER -> "⭐ DOUBLE SCORE"
                    else -> ""
                }
                val timeStr = String.format("%.1f s", gameState.powerUpTimeLeft / 1000f)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$pName ($timeStr)", 
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                GameBoard(gameState)
            }

            if (!gameState.isSwipeControls) {
                DPadControls(onDirectionChange = { viewModel.changeDirection(it) })
            } else {
                Spacer(modifier = Modifier.height(64.dp)) 
            }
        }

        if (gameState.status == GameStatus.PAUSED) {
            PauseOverlay(
                onResume = { viewModel.resumeGame() },
                onRestart = { viewModel.startGame() },
                onMenu = {
                    viewModel.stopGame()
                    navController.popBackStack()
                }
            )
        } else if (gameState.status == GameStatus.GAME_OVER) {
            GameOverOverlay(
                gameState = gameState,
                onRestart = { viewModel.startGame() },
                onMenu = {
                    viewModel.stopGame()
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
fun GameTopBar(gameState: GameState, onPauseClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("SCORE: ${gameState.score}", style = MaterialTheme.typography.titleMedium)
            Text("BEST: ${gameState.highScore}", style = MaterialTheme.typography.bodyMedium)
        }
        Text("LVL ${gameState.level}", style = MaterialTheme.typography.titleLarge)
        IconButton(onClick = onPauseClick, enabled = gameState.status == GameStatus.PLAYING) {
            Icon(Icons.Default.Pause, contentDescription = "Pause", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun GameBoard(gameState: GameState) {
    val snakeColor = MaterialTheme.colorScheme.primary
    val foodColor = MaterialTheme.colorScheme.tertiary
    val boardBg = MaterialTheme.colorScheme.surface
    val headPainter = painterResource(id = R.drawable.ic_snake_head)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .aspectRatio(gameState.boardWidth.toFloat() / gameState.boardHeight.toFloat())
            .background(boardBg, RoundedCornerShape(8.dp))
            .padding(4.dp)
    ) {
        val cellSize = maxWidth / gameState.boardWidth
        
        if (cellSize > 0.dp) {
            val obstacleColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        val foodNormalColor = MaterialTheme.colorScheme.tertiary
        val foodGoldenColor = Color(0xFFFFC107)
        val foodRareColor = Color(0xFF9C27B0)

        val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition()
        val pulseScale by infiniteTransition.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.05f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable<Float>(
                animation = androidx.compose.animation.core.tween(600),
                repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
            ),
            label = "pulse"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            
            // Draw Obstacles
            gameState.obstacles.forEach { point ->
                drawRoundRect(
                    color = obstacleColor,
                    topLeft = Offset(point.x * cellSize.toPx(), point.y * cellSize.toPx()),
                    size = Size(cellSize.toPx() * 0.95f, cellSize.toPx() * 0.95f),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }

            // Draw Board PowerUp
            gameState.boardPowerUp?.let { pUp ->
                val pUpColor = when(gameState.boardPowerUpType) {
                    PowerUpType.SPEED -> Color(0xFF00BCD4)
                    PowerUpType.SLOW -> Color(0xFF2196F3)
                    PowerUpType.MULTIPLIER -> Color(0xFFFF9800)
                    null -> Color.White
                }
                drawCircle(
                    color = pUpColor,
                    center = Offset(pUp.x * cellSize.toPx() + cellSize.toPx() * 0.5f, pUp.y * cellSize.toPx() + cellSize.toPx() * 0.5f),
                    radius = cellSize.toPx() * 0.4f * pulseScale
                )
            }

            // Draw Food
            val actualFoodColor = when(gameState.foodType) {
                FoodType.NORMAL -> foodNormalColor
                FoodType.GOLDEN -> foodGoldenColor
                FoodType.RARE -> foodRareColor
            }
            val currentFoodScale = if (gameState.foodType == FoodType.NORMAL) 0.9f else 0.9f * pulseScale
            val foodOffsetPx = (1f - currentFoodScale) / 2f * cellSize.toPx()
            
            drawRoundRect(
                color = actualFoodColor,
                topLeft = Offset(gameState.food.x * cellSize.toPx() + foodOffsetPx, gameState.food.y * cellSize.toPx() + foodOffsetPx),
                size = Size(cellSize.toPx() * currentFoodScale, cellSize.toPx() * currentFoodScale),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )

            // Draw Snake
            gameState.snakeBody.forEachIndexed { index, point ->
                if (index == 0) {
                    translate(left = point.x * cellSize.toPx(), top = point.y * cellSize.toPx()) {
                        with(headPainter) {
                            draw(size = Size(cellSize.toPx() * 0.95f, cellSize.toPx() * 0.95f))
                        }
                    }
                } else {
                    drawRoundRect(
                        color = snakeColor,
                        topLeft = Offset(point.x * cellSize.toPx(), point.y * cellSize.toPx()),
                        size = Size(cellSize.toPx() * 0.95f, cellSize.toPx() * 0.95f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }
        }
        }

        androidx.compose.animation.AnimatedVisibility(
            visible = gameState.showLevelUpMessage,
            modifier = Modifier.align(Alignment.Center),
            enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.scaleIn(),
            exit = androidx.compose.animation.fadeOut()
        ) {
            Text(
                text = "LEVEL ${gameState.level}",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun DPadControls(onDirectionChange: (Direction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = { onDirectionChange(Direction.UP) }) { Text("UP") }
        Row(
            modifier = Modifier.fillMaxWidth(0.6f),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = { onDirectionChange(Direction.LEFT) }) { Text("LEFT") }
            Button(onClick = { onDirectionChange(Direction.RIGHT) }) { Text("RIGHT") }
        }
        Button(onClick = { onDirectionChange(Direction.DOWN) }) { Text("DOWN") }
    }
}

@Composable
fun PauseOverlay(onResume: () -> Unit, onRestart: () -> Unit, onMenu: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                .padding(32.dp)
        ) {
            Text("PAUSED", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onResume, modifier = Modifier.fillMaxWidth()) { Text("Resume") }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onRestart, modifier = Modifier.fillMaxWidth()) { Text("Restart") }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onMenu, modifier = Modifier.fillMaxWidth()) { Text("Main Menu") }
        }
    }
}

@Composable
fun GameOverOverlay(gameState: GameState, onRestart: () -> Unit, onMenu: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                .padding(32.dp)
        ) {
            Text("GAME OVER", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.tertiary)
            if (gameState.isNewRecord) {
                Text("🏆 New Record!", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 8.dp))
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("Score: ${gameState.score}", style = MaterialTheme.typography.titleLarge)
            Text("Best: ${gameState.highScore}", style = MaterialTheme.typography.bodyLarge)
            Text("Food Eaten: ${gameState.foodEaten}", style = MaterialTheme.typography.bodyMedium)
            Text("Level: ${gameState.level}", style = MaterialTheme.typography.bodyMedium)
            
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onRestart, modifier = Modifier.fillMaxWidth()) { Text("Play Again") }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onMenu, modifier = Modifier.fillMaxWidth()) { Text("Main Menu") }
        }
    }
}
