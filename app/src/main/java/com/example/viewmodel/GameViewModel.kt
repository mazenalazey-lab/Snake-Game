package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Direction
import com.example.model.GameState
import com.example.model.GameStatus
import com.example.model.Point
import com.example.model.LevelManager
import com.example.model.FoodType
import com.example.model.PowerUpType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

val Context.dataStore by preferencesDataStore(name = "snake_prefs")

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private var gameJob: Job? = null
    private val HIGH_SCORE_KEY = intPreferencesKey("high_score")
    private val context = application.applicationContext

    private var lastProcessedDirection: Direction = Direction.UP
    
    val SWIPE_CONTROLS_KEY = booleanPreferencesKey("swipe_controls")
    val CLASSIC_THEME_KEY = booleanPreferencesKey("classic_theme")
    val SOUND_ENABLED_KEY = booleanPreferencesKey("sound_enabled")
    val VIBRATION_ENABLED_KEY = booleanPreferencesKey("vibration_enabled")

    private val _gameEvent = kotlinx.coroutines.flow.MutableSharedFlow<com.example.model.GameEvent>(extraBufferCapacity = 1)
    val gameEvent = _gameEvent.asSharedFlow()

    init {
        // Load high score and settings
        viewModelScope.launch {
            context.dataStore.data.collect { preferences ->
                _gameState.update { 
                    it.copy(
                        highScore = preferences[HIGH_SCORE_KEY] ?: 0,
                        isSwipeControls = preferences[SWIPE_CONTROLS_KEY] ?: true,
                        isClassicTheme = preferences[CLASSIC_THEME_KEY] ?: false,
                        isSoundEnabled = preferences[SOUND_ENABLED_KEY] ?: true,
                        isVibrationEnabled = preferences[VIBRATION_ENABLED_KEY] ?: true
                    ) 
                }
            }
        }
    }

    fun startGame() {
        val initialBody = listOf(Point(10, 10), Point(10, 11), Point(10, 12))
        val initialObstacles = emptyList<Point>() // Level 1 has 0
        val initialFood = generateFood(initialBody, initialObstacles, null, 20, 25)
        _gameState.update {
            it.copy(
                status = GameStatus.PLAYING,
                snakeBody = initialBody,
                direction = Direction.UP,
                score = 0,
                foodEaten = 0,
                level = 1,
                obstacles = initialObstacles,
                isNewRecord = false,
                showLevelUpMessage = false,
                food = initialFood.first,
                foodType = initialFood.second,
                boardPowerUp = null,
                boardPowerUpType = null,
                activePowerUp = null,
                powerUpTimeLeft = 0L
            )
        }
        lastProcessedDirection = Direction.UP
        startGameLoop()
    }

    fun pauseGame() {
        _gameState.update { it.copy(status = GameStatus.PAUSED) }
        gameJob?.cancel()
    }

    fun resumeGame() {
        _gameState.update { it.copy(status = GameStatus.PLAYING) }
        startGameLoop()
    }

    fun stopGame() {
        _gameState.update { it.copy(status = GameStatus.IDLE) }
        gameJob?.cancel()
    }

    private fun gameOver() {
        gameJob?.cancel()
        _gameEvent.tryEmit(com.example.model.GameEvent.GameOver)
        val currentScore = _gameState.value.score
        val currentHighScore = _gameState.value.highScore
        val isNewRecord = currentScore > currentHighScore

        if (isNewRecord) {
            viewModelScope.launch {
                context.dataStore.edit { preferences ->
                    preferences[HIGH_SCORE_KEY] = currentScore
                }
            }
        }

        _gameState.update {
            it.copy(
                status = GameStatus.GAME_OVER,
                isNewRecord = isNewRecord,
                highScore = if (isNewRecord) currentScore else currentHighScore
            )
        }
    }

    fun changeDirection(newDirection: Direction) {
        val currentDirection = _gameState.value.direction
        // Prevent reversing direction directly, use lastProcessedDirection to avoid double-swipe bug
        val isValid = when (newDirection) {
            Direction.UP -> lastProcessedDirection != Direction.DOWN
            Direction.DOWN -> lastProcessedDirection != Direction.UP
            Direction.LEFT -> lastProcessedDirection != Direction.RIGHT
            Direction.RIGHT -> lastProcessedDirection != Direction.LEFT
        }
        if (isValid) {
            _gameState.update { it.copy(direction = newDirection) }
        }
    }

    private fun startGameLoop() {
        gameJob?.cancel()
        gameJob = viewModelScope.launch {
            while (true) {
                // Calculate delay dynamically based on current level and powerups
                val currentDelay = calculateActualDelay(_gameState.value)
                delay(currentDelay)
                tick(currentDelay)
            }
        }
    }

    private fun calculateActualDelay(state: GameState): Long {
        val baseDelay = LevelManager.calculateDelay(state.level)
        return when(state.activePowerUp) {
            PowerUpType.SPEED -> maxOf(30L, (baseDelay * 0.6).toLong())
            PowerUpType.SLOW -> minOf(400L, (baseDelay * 1.5).toLong())
            else -> baseDelay
        }
    }

    private fun tick(timeElapsed: Long) {
        if (_gameState.value.status != GameStatus.PLAYING) return

        val state = _gameState.value
        val head = state.snakeBody.first()

        lastProcessedDirection = state.direction
        val newHead = when (state.direction) {
            Direction.UP -> Point(head.x, head.y - 1)
            Direction.DOWN -> Point(head.x, head.y + 1)
            Direction.LEFT -> Point(head.x - 1, head.y)
            Direction.RIGHT -> Point(head.x + 1, head.y)
        }

        // Check Wall Collision
        if (newHead.x < 0 || newHead.x >= state.boardWidth || newHead.y < 0 || newHead.y >= state.boardHeight) {
            gameOver()
            return
        }

        // Check Obstacle Collision
        if (state.obstacles.contains(newHead)) {
            gameOver()
            return
        }

        // Check Self Collision
        if (state.snakeBody.contains(newHead)) {
            gameOver()
            return
        }

        val newBody = state.snakeBody.toMutableList()
        newBody.add(0, newHead)

        var newPowerUpTimeLeft = state.powerUpTimeLeft - timeElapsed
        var newActivePowerUp = state.activePowerUp
        if (newPowerUpTimeLeft <= 0) {
            newActivePowerUp = null
            newPowerUpTimeLeft = 0
        }

        var newBoardPowerUp = state.boardPowerUp
        var newBoardPowerUpType = state.boardPowerUpType

        // Check PowerUp Collision
        if (newBoardPowerUp != null && newHead == newBoardPowerUp) {
            newActivePowerUp = newBoardPowerUpType
            newPowerUpTimeLeft = 6000L // 6 seconds duration
            newBoardPowerUp = null
            newBoardPowerUpType = null
            _gameEvent.tryEmit(com.example.model.GameEvent.PickUpPowerUp)
        }

        var newScore = state.score
        var newFoodEaten = state.foodEaten
        var newLevel = state.level
        var newFood = state.food
        var newFoodType = state.foodType
        var newObstacles = state.obstacles
        var leveledUp = false

        // Check Food Collision
        if (newHead == state.food) {
            when (state.foodType) {
                FoodType.NORMAL -> _gameEvent.tryEmit(com.example.model.GameEvent.EatNormal)
                FoodType.GOLDEN -> _gameEvent.tryEmit(com.example.model.GameEvent.EatGolden)
                FoodType.RARE -> _gameEvent.tryEmit(com.example.model.GameEvent.EatRare)
            }
            val multiplier = if (newActivePowerUp == PowerUpType.MULTIPLIER) 2 else 1
            newScore += state.foodType.baseValue * multiplier
            newFoodEaten += 1
            if (newFoodEaten % LevelManager.FOOD_TO_LEVEL_UP == 0) {
                newLevel += 1
                leveledUp = true
                _gameEvent.tryEmit(com.example.model.GameEvent.LevelUp)
                
                // Add obstacles for new level
                val targetObstacleCount = LevelManager.getObstacleCount(newLevel)
                if (targetObstacleCount > state.obstacles.size) {
                    newObstacles = generateObstacles(
                        currentObstacles = state.obstacles,
                        snakeBody = newBody,
                        food = state.food,
                        targetCount = targetObstacleCount,
                        width = state.boardWidth,
                        height = state.boardHeight
                    )
                }
            }
            val generated = generateFood(newBody, newObstacles, newBoardPowerUp, state.boardWidth, state.boardHeight)
            newFood = generated.first
            newFoodType = generated.second

            // Spawn powerup occasionally if none exists
            if (newBoardPowerUp == null && newActivePowerUp == null && Random.nextInt(100) < 15) {
                newBoardPowerUp = generateValidPoint(newBody, newObstacles, newFood, state.boardWidth, state.boardHeight)
                newBoardPowerUpType = PowerUpType.entries.random()
            }
        } else {
            // Remove tail if no food eaten
            if (newBody.isNotEmpty()) {
                newBody.removeAt(newBody.size - 1)
            }
        }

        _gameState.update {
            it.copy(
                snakeBody = newBody,
                score = newScore,
                foodEaten = newFoodEaten,
                level = newLevel,
                food = newFood,
                foodType = newFoodType,
                obstacles = newObstacles,
                boardPowerUp = newBoardPowerUp,
                boardPowerUpType = newBoardPowerUpType,
                activePowerUp = newActivePowerUp,
                powerUpTimeLeft = newPowerUpTimeLeft,
                showLevelUpMessage = leveledUp || it.showLevelUpMessage
            )
        }

        if (leveledUp) {
            viewModelScope.launch {
                delay(1500)
                _gameState.update { it.copy(showLevelUpMessage = false) }
            }
        }
    }

    private fun generateFood(snakeBody: List<Point>, obstacles: List<Point>, powerUp: Point?, width: Int, height: Int): Pair<Point, FoodType> {
        val p = generateValidPoint(snakeBody, obstacles, powerUp, width, height)
        val rand = Random.nextInt(100)
        val type = when {
            rand < 10 -> FoodType.RARE
            rand < 30 -> FoodType.GOLDEN
            else -> FoodType.NORMAL
        }
        return Pair(p, type)
    }

    private fun generateValidPoint(snakeBody: List<Point>, obstacles: List<Point>, otherPoint: Point?, width: Int, height: Int): Point {
        var p: Point
        var attempts = 0
        do {
            p = Point(Random.nextInt(width), Random.nextInt(height))
            attempts++
            if (attempts > 100) {
                // Fallback to sequential search if grid is very full
                for (x in 0 until width) {
                    for (y in 0 until height) {
                        val testPoint = Point(x, y)
                        if (!snakeBody.contains(testPoint) && !obstacles.contains(testPoint) && testPoint != otherPoint) {
                            return testPoint
                        }
                    }
                }
                return Point(0, 0) // Fallback if completely full
            }
        } while (snakeBody.contains(p) || obstacles.contains(p) || p == otherPoint)
        return p
    }

    private fun generateObstacles(
        currentObstacles: List<Point>,
        snakeBody: List<Point>,
        food: Point,
        targetCount: Int,
        width: Int,
        height: Int
    ): List<Point> {
        val newObstacles = currentObstacles.toMutableList()
        val head = snakeBody.first()

        // Create a danger zone around head where obstacles shouldn't spawn instantly
        val dangerZone = mutableSetOf<Point>()
        for(dx in -3..3) {
            for (dy in -3..3) {
                dangerZone.add(Point(head.x + dx, head.y + dy))
            }
        }

        var attempts = 0
        while (newObstacles.size < targetCount && attempts < 100) {
            attempts++
            val p = generateValidPoint(snakeBody, newObstacles, food, width, height)
            if (!dangerZone.contains(p)) {
                newObstacles.add(p)
            }
        }
        return newObstacles
    }
}
