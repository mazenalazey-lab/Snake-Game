package com.example.model

sealed class GameEvent {
    object EatNormal : GameEvent()
    object EatGolden : GameEvent()
    object EatRare : GameEvent()
    object PickUpPowerUp : GameEvent()
    object LevelUp : GameEvent()
    object GameOver : GameEvent()
}
