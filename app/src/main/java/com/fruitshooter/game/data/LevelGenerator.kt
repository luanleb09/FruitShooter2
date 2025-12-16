package com.fruitshooter.game.data

import com.fruitshooter.game.config.*
import com.fruitshooter.game.models.Level
import kotlin.random.Random

object LevelGenerator {

    fun generateLevel(levelNumber: Int): Level {
        val difficulty = getDifficultyForLevel(levelNumber)
        val isBonus = levelNumber % GameConfig.BONUS_LEVEL_INTERVAL == 0

        return if (isBonus) {
            generateBonusLevel(levelNumber)
        } else {
            generateRegularLevel(levelNumber, difficulty)
        }
    }

    private fun getDifficultyForLevel(levelNumber: Int): DifficultyMode {
        val positionInBlock = (levelNumber - 1) % GameConfig.LEVELS_PER_BLOCK
        return when {
            positionInBlock < GameConfig.EASY_LEVELS_PER_BLOCK -> DifficultyMode.EASY
            positionInBlock < GameConfig.EASY_LEVELS_PER_BLOCK + GameConfig.NORMAL_LEVELS_PER_BLOCK -> DifficultyMode.NORMAL
            else -> DifficultyMode.HARD
        }
    }

    private fun generateRegularLevel(levelNumber: Int, difficulty: DifficultyMode): Level {
        val (fruitTypeCount, hp, extraBullets) = when (difficulty) {
            DifficultyMode.EASY -> Triple(
                Random.nextInt(GameConfig.Difficulty.Easy.MIN_FRUIT_TYPES, GameConfig.Difficulty.Easy.MAX_FRUIT_TYPES + 1),
                GameConfig.Difficulty.Easy.HP,
                GameConfig.Difficulty.Easy.EXTRA_BULLETS
            )
            DifficultyMode.NORMAL -> Triple(
                GameConfig.Difficulty.Normal.FRUIT_TYPES,
                GameConfig.Difficulty.Normal.HP,
                GameConfig.Difficulty.Normal.EXTRA_BULLETS
            )
            DifficultyMode.HARD -> Triple(
                Random.nextInt(GameConfig.Difficulty.Hard.MIN_FRUIT_TYPES, GameConfig.Difficulty.Hard.MAX_FRUIT_TYPES + 1),
                GameConfig.Difficulty.Hard.HP,
                GameConfig.Difficulty.Hard.EXTRA_BULLETS
            )
            else -> Triple(3, 2, 6)
        }

        val availableFruits = FruitType.values().toList().shuffled().take(fruitTypeCount)
        val missionFruits = generateMissionFruits(availableFruits, difficulty, levelNumber)
        val totalMissionCount = missionFruits.values.sum()
        val totalBullets = totalMissionCount + extraBullets

        return Level(
            levelNumber = levelNumber,
            difficulty = difficulty,
            missionFruits = missionFruits,
            totalBullets = totalBullets,
            startingHP = hp,
            hasBombs = true,
            hasFakeTargets = true,
            availableFruits = availableFruits
        )
    }

    private fun generateBonusLevel(levelNumber: Int): Level {
        val bullets = Random.nextInt(GameConfig.BonusLevel.MIN_BULLETS, GameConfig.BonusLevel.MAX_BULLETS + 1)
        val fruitTypes = FruitType.values().toList().shuffled().take(3)
        val missionFruits = fruitTypes.associateWith { Random.nextInt(3, 8) }

        return Level(
            levelNumber = levelNumber,
            difficulty = DifficultyMode.BONUS,
            missionFruits = missionFruits,
            totalBullets = bullets,
            startingHP = 3,
            hasBombs = false,
            hasFakeTargets = false,
            availableFruits = fruitTypes
        )
    }

    private fun generateMissionFruits(
        availableFruits: List<FruitType>,
        difficulty: DifficultyMode,
        levelNumber: Int
    ): Map<FruitType, Int> {
        val baseCount = when (difficulty) {
            DifficultyMode.EASY -> 3
            DifficultyMode.NORMAL -> 5
            DifficultyMode.HARD -> 7
            else -> 5
        }

        val scaledCount = baseCount + (levelNumber / 12)

        return availableFruits.associateWith {
            Random.nextInt(scaledCount - 1, scaledCount + 2)
        }
    }
}
