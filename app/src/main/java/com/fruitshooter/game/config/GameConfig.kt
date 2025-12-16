package com.fruitshooter.game.config

object GameConfig {
    const val LEVELS_PER_BLOCK = 6
    const val EASY_LEVELS_PER_BLOCK = 2
    const val NORMAL_LEVELS_PER_BLOCK = 2
    const val HARD_LEVELS_PER_BLOCK = 2
    const val BONUS_LEVEL_INTERVAL = 12

    object Difficulty {
        object Easy {
            const val MIN_FRUIT_TYPES = 1
            const val MAX_FRUIT_TYPES = 2
            const val HP = 3
            const val EXTRA_BULLETS = 10
        }

        object Normal {
            const val FRUIT_TYPES = 3
            const val HP = 2
            const val EXTRA_BULLETS = 6
        }

        object Hard {
            const val MIN_FRUIT_TYPES = 4
            const val MAX_FRUIT_TYPES = 5
            const val HP = 2
            const val EXTRA_BULLETS = 3
        }
    }

    object BonusLevel {
        const val MIN_BULLETS = 20
        const val MAX_BULLETS = 30
        const val HAS_BOMBS = false
        const val HAS_FAKE_TARGETS = false
    }

    object Targets {
        const val FRUIT_COIN_REWARD = 10
        const val BOMB_HP_DAMAGE = 1
        const val FAKE_TARGET_COIN_PENALTY = 5
    }

    object Coins {
        const val PER_FRUIT_HIT = 10
        const val PER_MISSION_FRUIT = 10
        const val PER_REMAINING_BULLET = 10
        const val FAKE_TARGET_PENALTY = 5
    }

    object Strike {
        const val WIN_STREAK_FOR_ITEM = 6
        const val COIN_BONUS_AFTER_STREAK = 100
    }

    object Shop {
        const val HP_ITEM_COIN_PRICE = 300
        const val HP_ITEM_USD_PRICE = 0.49f
        const val HP_ITEM_AMOUNT = 1

        const val BULLET_ITEM_COIN_PRICE = 200
        const val BULLET_ITEM_USD_PRICE = 0.29f
        const val BULLET_ITEM_AMOUNT = 10

        const val REMOVE_BOMB_COIN_PRICE = 500
        const val REMOVE_BOMB_USD_PRICE = 0.99f

        const val REMOVE_FAKE_COIN_PRICE = 400
        const val REMOVE_FAKE_USD_PRICE = 0.79f

        const val DOUBLE_COIN_COIN_PRICE = 1000
        const val DOUBLE_COIN_USD_PRICE = 1.49f
    }

    object Gameplay {
        const val TARGET_SPAWN_MIN_INTERVAL = 800L
        const val TARGET_SPAWN_MAX_INTERVAL = 1500L
        const val TARGET_RISE_DURATION = 2000L
        const val TARGET_MIN_HEIGHT = 100f
        const val TARGET_MAX_HEIGHT = 800f
    }
}

enum class DifficultyMode { EASY, NORMAL, HARD, BONUS }
enum class TargetType { FRUIT, BOMB, FAKE_TARGET }
enum class GameResult { WIN, LOSE_NO_BULLETS, LOSE_NO_HP }
enum class ShopItemType { HP, BULLETS, REMOVE_BOMBS, REMOVE_FAKE, DOUBLE_COINS }

enum class FruitType(val displayName: String, val icon: String) {
    WATERMELON("Dưa hấu", "🍉"),
    APPLE("Táo", "🍎"),
    BANANA("Chuối", "🍌"),
    ORANGE("Cam", "🍊"),
    STRAWBERRY("Dâu", "🍓"),
    PINEAPPLE("Dứa", "🍍"),
    GRAPE("Nho", "🍇"),
    LEMON("Chanh", "🍋")
}