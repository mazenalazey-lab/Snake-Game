package com.example.model

data class Point(val x: Int, val y: Int)

enum class Direction {
    UP, DOWN, LEFT, RIGHT
}

enum class GameStatus {
    IDLE, PLAYING, PAUSED, GAME_OVER
}

enum class FoodType(val baseValue: Int) { NORMAL(1), GOLDEN(5), RARE(10) }
enum class PowerUpType { SPEED, SLOW, MULTIPLIER }

data class GameState(
    val snakeBody: List<Point> = listOf(Point(10, 10), Point(10, 11), Point(10, 12)),
    val food: Point = Point(5, 5),
    val foodType: FoodType = FoodType.NORMAL,
    val boardPowerUp: Point? = null,
    val boardPowerUpType: PowerUpType? = null,
    val activePowerUp: PowerUpType? = null,
    val powerUpTimeLeft: Long = 0L,
    val obstacles: List<Point> = emptyList(),
    val direction: Direction = Direction.UP,
    val score: Int = 0,
    val highScore: Int = 0,
    val level: Int = 1,
    val foodEaten: Int = 0,
    val isNewRecord: Boolean = false,
    val status: GameStatus = GameStatus.IDLE,
    val boardWidth: Int = 20,
    val boardHeight: Int = 25,
    val isSwipeControls: Boolean = true,
    val isClassicTheme: Boolean = false,
    val isSoundEnabled: Boolean = true,
    val isVibrationEnabled: Boolean = true,
    val showLevelUpMessage: Boolean = false
)
