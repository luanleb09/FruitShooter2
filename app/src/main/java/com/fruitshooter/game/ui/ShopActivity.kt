package com.fruitshooter.game.ui

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fruitshooter.game.R
import com.fruitshooter.game.config.GameConfig
import com.fruitshooter.game.config.ShopItemType
import com.fruitshooter.game.data.GameDataManager

data class ShopItem(
    val type: ShopItemType,
    val name: String,
    val description: String,
    val icon: String,
    val coinPrice: Int,
    val usdPrice: Float
)

class ShopActivity : AppCompatActivity() {

    private lateinit var dataManager: GameDataManager
    private lateinit var tvCoins: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ShopAdapter
    private lateinit var btnBack: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shop)

        dataManager = GameDataManager(this)

        tvCoins = findViewById(R.id.tvCoins)
        recyclerView = findViewById(R.id.recyclerViewShop)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        updateCoinsDisplay()
        setupRecyclerView()
    }

    private fun updateCoinsDisplay() {
        val profile = dataManager.loadPlayerProfile()
        tvCoins.text = "💰 ${profile.totalCoins}"
    }

    private fun setupRecyclerView() {
        val items = listOf(
            ShopItem(
                ShopItemType.HP,
                "+1 HP",
                "Restore 1 heart point",
                "❤️",
                GameConfig.Shop.HP_ITEM_COIN_PRICE,
                GameConfig.Shop.HP_ITEM_USD_PRICE
            ),
            ShopItem(
                ShopItemType.BULLETS,
                "+10 Bullets",
                "Get 10 extra bullets",
                "🔫",
                GameConfig.Shop.BULLET_ITEM_COIN_PRICE,
                GameConfig.Shop.BULLET_ITEM_USD_PRICE
            ),
            ShopItem(
                ShopItemType.REMOVE_BOMBS,
                "Remove Bombs",
                "No bombs in this level",
                "💣",
                GameConfig.Shop.REMOVE_BOMB_COIN_PRICE,
                GameConfig.Shop.REMOVE_BOMB_USD_PRICE
            ),
            ShopItem(
                ShopItemType.REMOVE_FAKE,
                "Remove Fake Targets",
                "No fake targets in this level",
                "🎯",
                GameConfig.Shop.REMOVE_FAKE_COIN_PRICE,
                GameConfig.Shop.REMOVE_FAKE_USD_PRICE
            ),
            ShopItem(
                ShopItemType.DOUBLE_COINS,
                "x2 Coins",
                "Double all coins earned",
                "💎",
                GameConfig.Shop.DOUBLE_COIN_COIN_PRICE,
                GameConfig.Shop.DOUBLE_COIN_USD_PRICE
            )
        )

        adapter = ShopAdapter(items) { item, payWithCoins ->
            purchaseItem(item, payWithCoins)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun purchaseItem(item: ShopItem, payWithCoins: Boolean) {
        if (payWithCoins) {
            if (dataManager.spendCoins(item.coinPrice)) {
                Toast.makeText(this, "✅ Purchased ${item.name}!", Toast.LENGTH_SHORT).show()
                updateCoinsDisplay()
            } else {
                Toast.makeText(this, "❌ Not enough coins!", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "💳 IAP coming soon!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        updateCoinsDisplay()
    }
}
