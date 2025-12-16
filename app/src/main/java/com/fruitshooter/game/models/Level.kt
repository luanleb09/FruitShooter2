package com.fruitshooter.game.models

import android.os.Parcelable
import com.fruitshooter.game.config.DifficultyMode
import com.fruitshooter.game.config.FruitType
import kotlinx.parcelize.Parcelize

@Parcelize
data class Level(
    val levelNumber: Int,
    val difficulty: DifficultyMode,
    val missionFruits: Map<FruitType, Int>, // Loại trái cây và số lượng cần bắn
    val totalBullets: Int,
    val startingHP: Int,
    val hasBombs: Boolean = true,
    val hasFakeTargets: Boolean = true,
    val availableFruits: List<FruitType>
) : Parcelable

@Parcelize
data class Target(
    val id: String,
    val type: TargetType,
    val fruitType: FruitType? = null,
    val x: Float,
    val y: Float,
    val startY: Float,
    val maxHeight: Float,
    val spawnTime: Long
) : Parcelable

data class GameState(
    val level: Level,
    val currentHP: Int,
    val remainingBullets: Int,
    val collectedCoins: Int,
    val hitFruits: MutableMap<FruitType, Int> = mutableMapOf(),
    val activeTargets: MutableList<Target> = mutableListOf(),
    val isGameOver: Boolean = false,
    val gameResult: GameResult? = null,
    val hasDoubleCoin: Boolean = false,
    val hasBombRemoval: Boolean = false,
    val hasFakeRemoval: Boolean = false
)

@Parcelize
data class PlayerProfile(
    var totalCoins: Int = 0,
    var currentLevel: Int = 1,
    var winStreak: Int = 0,
    var totalWins: Int = 0,
    var totalLosses: Int = 0,
    var highestStreak: Int = 0,
    var unlockedSkins: MutableList<String> = mutableListOf("default"),
    var currentSkin: String = "default"
) : Parcelable
