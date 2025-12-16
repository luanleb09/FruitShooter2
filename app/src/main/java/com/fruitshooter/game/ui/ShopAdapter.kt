package com.fruitshooter.game.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.fruitshooter.game.R

class ShopAdapter(
    private val items: List<ShopItem>,
    private val onPurchase: (ShopItem, Boolean) -> Unit
) : RecyclerView.Adapter<ShopAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvIcon: TextView = view.findViewById(R.id.tvItemIcon)
        val tvName: TextView = view.findViewById(R.id.tvItemName)
        val tvDescription: TextView = view.findViewById(R.id.tvItemDescription)
        val tvCoinPrice: TextView = view.findViewById(R.id.tvCoinPrice)
        val tvUsdPrice: TextView = view.findViewById(R.id.tvUsdPrice)
        val btnBuyCoins: Button = view.findViewById(R.id.btnBuyCoins)
        val btnBuyUsd: Button = view.findViewById(R.id.btnBuyUsd)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_shop, parent, false)
        // NOTE: Cần tạo layout XML: item_shop.xml
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.tvIcon.text = item.icon
        holder.tvName.text = item.name
        holder.tvDescription.text = item.description
        holder.tvCoinPrice.text = "${item.coinPrice} 💰"
        holder.tvUsdPrice.text = "${item.usdPrice}"

        holder.btnBuyCoins.setOnClickListener {
            onPurchase(item, true)
        }

        holder.btnBuyUsd.setOnClickListener {
            onPurchase(item, false)
        }
    }

    override fun getItemCount() = items.size
}
