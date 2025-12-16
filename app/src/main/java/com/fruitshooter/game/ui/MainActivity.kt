package com.fruitshooter.game.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.fruitshooter.game.R
import com.fruitshooter.game.data.GameDataManager
import com.fruitshooter.game.data.LevelGenerator

class MainActivity : AppCompatActivity() {

    private lateinit var dataManager: GameDataManager
    private lateinit var tvCoins: TextView
    private lateinit var tvLevel: TextView
    private lateinit var tvStreak: TextView
    private lateinit var btnPlay: Button
    private lateinit var btnShop: Button
    private lateinit var btnDailyReward: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // NOTE: Cần tạo layout XML: activity_main.xml với cowboy theme

        dataManager = GameDataManager(this)

        initViews()
        updateUI()
        setupListeners()
    }

    private fun initViews() {
        tvCoins = findViewById(R.id.tvCoins)
        tvLevel = findViewById(R.id.tvLevel)
        tvStreak = findViewById(R.id.tvStreak)
        btnPlay = findViewById(R.id.btnPlay)
        btnShop = findViewById(R.id.btnShop)
        btnDailyReward = findViewById(R.id.btnDailyReward)
    }

    private fun updateUI() {
        val profile = dataManager.loadPlayerProfile()
        tvCoins.text = "💰 ${profile.totalCoins}"
        tvLevel.text = "Level ${profile.currentLevel}"
        tvStreak.text = "🔥 Streak: ${profile.winStreak}"

        // Check daily reward
        val lastReward = dataManager.getLastDailyRewardTime()
        val canClaim = System.currentTimeMillis() - lastReward > 24 * 60 * 60 * 1000
        btnDailyReward.isEnabled = canClaim
        btnDailyReward.text = if (canClaim) "🎁 Daily Reward" else "⏰ Come Back Tomorrow"
    }

    private fun setupListeners() {
        btnPlay.setOnClickListener {
            val profile = dataManager.loadPlayerProfile()
            val level = LevelGenerator.generateLevel(profile.currentLevel)

            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("LEVEL", level)
            startActivity(intent)
        }

        btnShop.setOnClickListener {
            startActivity(Intent(this, ShopActivity::class.java))
        }

        btnDailyReward.setOnClickListener {
            claimDailyReward()
        }
    }

    private fun claimDailyReward() {
        // TODO: Implement daily reward logic
        dataManager.updateCoins(50)
        dataManager.setLastDailyRewardTime(System.currentTimeMillis())
        updateUI()

        // Show reward dialog
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("🎁 Daily Reward")
            .setMessage("You received 50 coins!")
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }
}