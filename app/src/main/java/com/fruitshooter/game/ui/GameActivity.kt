package com.fruitshooter.game.ui

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.fruitshooter.game.R
import com.fruitshooter.game.config.*
import com.fruitshooter.game.data.GameDataManager
import com.fruitshooter.game.game.GameManager
import com.fruitshooter.game.models.Level
import com.fruitshooter.game.models.Target
import com.fruitshooter.game.ui.views.GameView
import kotlinx.coroutines.*
import kotlin.random.Random

class GameActivity : AppCompatActivity() {

    private lateinit var gameView: GameView
    private lateinit var gameManager: GameManager
    private lateinit var dataManager: GameDataManager

    private lateinit var tvHP: TextView
    private lateinit var tvBullets: TextView
    private lateinit var tvCoins: TextView
    private lateinit var tvMission: TextView
    private lateinit var btnPause: Button

    private var targetSpawnJob: Job? = null
    private var isGamePaused = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        // NOTE: Cần tạo layout XML: activity_game.xml

        val level = intent.getParcelableExtra<Level>("LEVEL")
            ?: throw IllegalArgumentException("Level is required")

        dataManager = GameDataManager(this)
        gameManager = GameManager(level)

        initViews()
        setupGameManager()
        setupGameView()
        startGame()
    }

    private fun initViews() {
        gameView = findViewById(R.id.gameView)
        tvHP = findViewById(R.id.tvHP)
        tvBullets = findViewById(R.id.tvBullets)
        tvCoins = findViewById(R.id.tvCoins)
        tvMission = findViewById(R.id.tvMission)
        btnPause = findViewById(R.id.btnPause)

        btnPause.setOnClickListener { togglePause() }

        updateMissionText()
    }

    private fun setupGameManager() {
        gameManager.onHPChanged = { hp ->
            runOnUiThread {
                tvHP.text = "❤️ $hp"
                // TODO: Add shake animation when HP decreases
            }
        }

        gameManager.onBulletsChanged = { bullets ->
            runOnUiThread {
                tvBullets.text = "🔫 $bullets"
            }
        }

        gameManager.onCoinsChanged = { coins ->
            runOnUiThread {
                tvCoins.text = "💰 $coins"
            }
        }

        gameManager.onTargetHit = { target, coinChange ->
            runOnUiThread {
                gameView.showHitEffect(target, coinChange)
                updateMissionText()
                // TODO: Play sound effect based on target type
            }
        }

        gameManager.onGameOver = { result, totalCoins ->
            runOnUiThread {
                handleGameOver(result, totalCoins)
            }
        }
    }

    private fun setupGameView() {
        gameView.onShoot = { x, y ->
            if (!isGamePaused) {
                val hit = gameManager.shootBullet(x, y)
                // TODO: Play shoot sound
                if (hit) {
                    // TODO: Play hit sound
                }
            }
        }

        gameView.gameManager = gameManager
    }

    private fun startGame() {
        tvHP.text = "❤️ ${gameManager.gameState.currentHP}"
        tvBullets.text = "🔫 ${gameManager.gameState.remainingBullets}"
        tvCoins.text = "💰 0"

        startTargetSpawning()
    }

    private fun startTargetSpawning() {
        targetSpawnJob?.cancel()
        targetSpawnJob = lifecycleScope.launch {
            while (isActive && !gameManager.gameState.isGameOver) {
                if (!isGamePaused) {
                    spawnTarget()
                }

                val delay = Random.nextLong(
                    GameConfig.Gameplay.TARGET_SPAWN_MIN_INTERVAL,
                    GameConfig.Gameplay.TARGET_SPAWN_MAX_INTERVAL
                )
                delay(delay)
            }
        }
    }

    private fun spawnTarget() {
        val level = gameManager.gameState.level
        val state = gameManager.gameState

        // Determine target type
        val targetType = when {
            !level.hasBombs && !level.hasFakeTargets -> TargetType.FRUIT
            !level.hasBombs -> if (Random.nextFloat() < 0.8f) TargetType.FRUIT else TargetType.FAKE_TARGET
            !level.hasFakeTargets -> if (Random.nextFloat() < 0.8f) TargetType.FRUIT else TargetType.BOMB
            else -> {
                val rand = Random.nextFloat()
                when {
                    rand < 0.7f -> TargetType.FRUIT
                    rand < 0.85f && !state.hasBombRemoval -> TargetType.BOMB
                    !state.hasFakeRemoval -> TargetType.FAKE_TARGET
                    else -> TargetType.FRUIT
                }
            }
        }

        val fruitType = if (targetType == TargetType.FRUIT) {
            level.availableFruits.random()
        } else null

        val screenWidth = gameView.width.toFloat()
        val x = Random.nextFloat() * (screenWidth - 100) + 50
        val startY = gameView.height.toFloat()
        val maxHeight = Random.nextFloat() *
                (GameConfig.Gameplay.TARGET_MAX_HEIGHT - GameConfig.Gameplay.TARGET_MIN_HEIGHT) +
                GameConfig.Gameplay.TARGET_MIN_HEIGHT

        val target = Target(
            id = System.currentTimeMillis().toString(),
            type = targetType,
            fruitType = fruitType,
            x = x,
            y = startY,
            startY = startY,
            maxHeight = maxHeight,
            spawnTime = System.currentTimeMillis()
        )

        gameManager.addTarget(target)
        gameView.addTarget(target)
    }

    private fun updateMissionText() {
        val level = gameManager.gameState.level
        val hitFruits = gameManager.gameState.hitFruits

        val missionText = level.missionFruits.entries.joinToString("\n") { (fruit, required) ->
            val current = hitFruits[fruit] ?: 0
            "${fruit.icon} ${fruit.displayName}: $current/$required"
        }

        tvMission.text = "🎯 Mission:\n$missionText"
    }

    private fun togglePause() {
        isGamePaused = !isGamePaused
        btnPause.text = if (isGamePaused) "▶️ Resume" else "⏸️ Pause"

        if (isGamePaused) {
            gameView.pause()
        } else {
            gameView.resume()
        }
    }

    private fun handleGameOver(result: GameResult, totalCoins: Int) {
        targetSpawnJob?.cancel()
        gameView.pause()

        when (result) {
            GameResult.WIN -> showWinDialog(totalCoins)
            GameResult.LOSE_NO_BULLETS -> showLoseDialog("Out of bullets!", totalCoins)
            GameResult.LOSE_NO_HP -> showLoseDialog("No HP left!", totalCoins)
        }
    }

    private fun showWinDialog(coins: Int) {
        val profile = dataManager.loadPlayerProfile()

        // Calculate streak bonus
        var streakBonus = 0
        if (profile.winStreak > 0 && profile.winStreak % GameConfig.Strike.WIN_STREAK_FOR_ITEM == 0) {
            streakBonus = 500 // Item reward converted to coins
        } else if (profile.winStreak >= GameConfig.Strike.WIN_STREAK_FOR_ITEM) {
            streakBonus = GameConfig.Strike.COIN_BONUS_AFTER_STREAK
        }

        val totalReward = coins + streakBonus

        dataManager.updateCoins(totalReward)
        dataManager.recordWin()

        AlertDialog.Builder(this)
            .setTitle("🎉 Victory!")
            .setMessage("""
                Level Complete!
                
                Coins earned: $coins
                Streak bonus: $streakBonus
                Total reward: $totalReward 💰
                
                Win streak: ${profile.winStreak + 1} 🔥
            """.trimIndent())
            .setPositiveButton("Next Level") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun showLoseDialog(reason: String, coins: Int) {
        AlertDialog.Builder(this)
            .setTitle("💔 Game Over")
            .setMessage("""
                $reason
                
                Coins collected: $coins
                
                Would you like to continue?
            """.trimIndent())
            .setPositiveButton("Use HP (300 💰)") { _, _ ->
                if (dataManager.spendCoins(GameConfig.Shop.HP_ITEM_COIN_PRICE)) {
                    gameManager.useHP()
                    gameView.resume()
                    startTargetSpawning()
                } else {
                    showInsufficientCoinsDialog()
                }
            }
            .setNegativeButton("Watch Ad") { _, _ ->
                // TODO: Implement ad watching
                gameManager.useHP()
                gameView.resume()
                startTargetSpawning()
            }
            .setNeutralButton("Exit") { _, _ ->
                dataManager.recordLoss()
                if (coins > 0) {
                    dataManager.updateCoins(coins)
                }
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun showInsufficientCoinsDialog() {
        AlertDialog.Builder(this)
            .setTitle("Not Enough Coins")
            .setMessage("You need ${GameConfig.Shop.HP_ITEM_COIN_PRICE} coins to continue.")
            .setPositiveButton("Go to Shop") { _, _ ->
                startActivity(Intent(this, ShopActivity::class.java))
                finish()
            }
            .setNegativeButton("Exit") { _, _ ->
                dataManager.recordLoss()
                finish()
            }
            .show()
    }

    override fun onPause() {
        super.onPause()
        if (!isGamePaused) {
            togglePause()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        targetSpawnJob?.cancel()
    }
}