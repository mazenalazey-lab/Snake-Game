package com.example.model

import kotlin.math.max

object LevelManager {
    const val FOOD_TO_LEVEL_UP = 5
    private const val MIN_DELAY = 70L // Maximum speed (lowest delay)
    private const val MAX_DELAY = 280L // Starting speed

    fun calculateDelay(level: Int): Long {
        // Decrease delay by 25ms each level to smoothly increase speed
        val decrease = (level - 1) * 25L
        return max(MIN_DELAY, MAX_DELAY - decrease)
    }

    fun getObstacleCount(level: Int): Int {
        // Gradually introduce obstacles
        return when (level) {
            1 -> 0
            2 -> 2
            3 -> 5
            4 -> 8
            5 -> 12
            else -> 12 + (level - 5) * 3
        }
    }
}
