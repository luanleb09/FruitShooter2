package com.fruitshooter.game.data

import android.content.Context
import android.content.SharedPreferences
import com.fruitshooter.game.models.PlayerProfile
import com.google.gson.Gson

class GameDataManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("FruitShooterData", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun savePlayerProfile(profile: PlayerProfile) {
        prefs.edit().putString("player_profile", gson.toJson(profile)).apply()
    }

    fun loadPlayerProfile(): PlayerProfile {
        val json = prefs.getString("player_profile", null)
        return if (json != null) {
            gson.fromJson(json, PlayerProfile::class.java)
        } else {
            PlayerProfile()
        }
    }

    fun updateCoins(amount: Int) {
        val profile = loadPlayerProfile()
        profile.totalCoins += amount
        savePlayerProfile(profile)
    }

    fun spendCoins(amount: Int): Boolean {
        val profile = loadPlayerProfile()
        return if (profile.totalCoins >= amount) {
            profile.totalCoins -= amount
            savePlayerProfile(profile)
            true
        } else {
            false
        }
    }

    fun recordWin() {
        val profile = loadPlayerProfile()
        profile.totalWins++
        profile.winStreak++
        if (profile.winStreak > profile.highestStreak) {
            profile.highestStreak = profile.winStreak
        }
        profile.currentLevel++
        savePlayerProfile(profile)
    }

    fun recordLoss() {
        val profile = loadPlayerProfile()
        profile.totalLosses++
        profile.winStreak = 0
        savePlayerProfile(profile)
    }

    fun getLastDailyRewardTime(): Long {
        return prefs.getLong("last_daily_reward", 0)
    }

    fun setLastDailyRewardTime(time: Long) {
        prefs.edit().putLong("last_daily_reward", time).apply()
    }
}