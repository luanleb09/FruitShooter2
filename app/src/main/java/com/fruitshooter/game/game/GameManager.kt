package com.fruitshooter.game.game

import com.fruitshooter.game.config.*
import com.fruitshooter.game.models.*
import kotlin.random.Random

class GameManager(private val level: Level) {

    var gameState: GameState = GameState(
        level = level,
        currentHP = level.startingHP,
        remainingBullets = level.totalBullets,
        collectedCoins = 0,
        hitFruits = mutableMapOf()
    )
        private set

    var onTargetHit: ((Target, Int) -> Unit)? = null
    var onHPChanged: ((Int) -> Unit)? = null
    var onBulletsChanged: ((Int) -> Unit)? = null
    var onCoinsChanged: ((Int) -> Unit)? = null
    var onGameOver: ((GameResult, Int) -> Unit)? = null

    fun shootBullet(x: Float, y: Float): Boolean {
        if (gameState.remainingBullets <= 0 || gameState.isGameOver) {
            return false
        }

        gameState = gameState.copy(remainingBullets = gameState.remainingBullets - 1)
        onBulletsChanged?.invoke(gameState.remainingBullets)

        // Kiểm tra hit target
        val hitTarget = findTargetAtPosition(x, y)
        if (hitTarget != null) {
            handleTargetHit(hitTarget)
            gameState.activeTargets.remove(hitTarget)
        }

        checkGameOver()
        return hitTarget != null
    }

    private fun findTargetAtPosition(x: Float, y: Float): Target? {
        return gameState.activeTargets.firstOrNull { target ->
            val distance = kotlin.math.sqrt(
                (target.x - x) * (target.x - x) + (target.y - y) * (target.y - y)
            )
            distance < 50f // Hit radius
        }
    }

    private fun handleTargetHit(target: Target) {
        when (target.type) {
            TargetType.FRUIT -> {
                target.fruitType?.let { fruit ->
                    val currentCount = gameState.hitFruits[fruit] ?: 0
                    gameState.hitFruits[fruit] = currentCount + 1

                    val coinReward = if (gameState.hasDoubleCoin) {
                        GameConfig.Targets.FRUIT_COIN_REWARD * 2
                    } else {
                        GameConfig.Targets.FRUIT_COIN_REWARD
                    }

                    gameState = gameState.copy(
                        collectedCoins = gameState.collectedCoins + coinReward
                    )
                    onTargetHit?.invoke(target, coinReward)
                    onCoinsChanged?.invoke(gameState.collectedCoins)
                }
            }

            TargetType.BOMB -> {
                gameState = gameState.copy(
                    currentHP = gameState.currentHP - GameConfig.Targets.BOMB_HP_DAMAGE
                )
                onHPChanged?.invoke(gameState.currentHP)
                onTargetHit?.invoke(target, 0)
            }

            TargetType.FAKE_TARGET -> {
                val penalty = GameConfig.Targets.FAKE_TARGET_COIN_PENALTY
                gameState = gameState.copy(
                    collectedCoins = maxOf(0, gameState.collectedCoins - penalty)
                )
                onCoinsChanged?.invoke(gameState.collectedCoins)
                onTargetHit?.invoke(target, -penalty)
            }
        }
    }

    private fun checkGameOver() {
        val missionComplete = isMissionComplete()

        when {
            gameState.currentHP <= 0 -> {
                gameState = gameState.copy(
                    isGameOver = true,
                    gameResult = GameResult.LOSE_NO_HP
                )
                onGameOver?.invoke(GameResult.LOSE_NO_HP, gameState.collectedCoins)
            }

            gameState.remainingBullets <= 0 && !missionComplete -> {
                gameState = gameState.copy(
                    isGameOver = true,
                    gameResult = GameResult.LOSE_NO_BULLETS
                )
                onGameOver?.invoke(GameResult.LOSE_NO_BULLETS, gameState.collectedCoins)
            }

            missionComplete -> {
                val bonusCoins = calculateWinBonus()
                gameState = gameState.copy(
                    isGameOver = true,
                    gameResult = GameResult.WIN,
                    collectedCoins = gameState.collectedCoins + bonusCoins
                )
                onGameOver?.invoke(GameResult.WIN, gameState.collectedCoins)
            }
        }
    }

    fun isMissionComplete(): Boolean {
        return level.missionFruits.all { (fruit, required) ->
            (gameState.hitFruits[fruit] ?: 0) >= required
        }
    }

    private fun calculateWinBonus(): Int {
        var bonus = 0

        // Bonus từ đạn dư
        bonus += gameState.remainingBullets * GameConfig.Coins.PER_REMAINING_BULLET

        // Bonus từ mission fruits
        level.missionFruits.forEach { (_, count) ->
            bonus += count * GameConfig.Coins.PER_MISSION_FRUIT
        }

        if (gameState.hasDoubleCoin) {
            bonus *= 2
        }

        return bonus
    }

    fun addTarget(target: Target) {
        gameState.activeTargets.add(target)
    }

    fun updateTargets(currentTime: Long) {
        gameState.activeTargets.removeAll { target ->
            val elapsed = currentTime - target.spawnTime
            elapsed > GameConfig.Gameplay.TARGET_RISE_DURATION
        }
    }

    fun useHP(): Boolean {
        if (gameState.currentHP < level.startingHP) {
            gameState = gameState.copy(currentHP = gameState.currentHP + 1)
            onHPChanged?.invoke(gameState.currentHP)
            return true
        }
        return false
    }

    fun addBullets(count: Int) {
        gameState = gameState.copy(remainingBullets = gameState.remainingBullets + count)
        onBulletsChanged?.invoke(gameState.remainingBullets)
    }

    fun applyPowerup(itemType: ShopItemType) {
        when (itemType) {
            ShopItemType.HP -> useHP()
            ShopItemType.BULLETS -> addBullets(GameConfig.Shop.BULLET_ITEM_AMOUNT)
            ShopItemType.REMOVE_BOMBS -> gameState = gameState.copy(hasBombRemoval = true)
            ShopItemType.REMOVE_FAKE -> gameState = gameState.copy(hasFakeRemoval = true)
            ShopItemType.DOUBLE_COINS -> gameState = gameState.copy(hasDoubleCoin = true)
        }
    }
}