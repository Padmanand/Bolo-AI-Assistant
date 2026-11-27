package com.example.nseapplication1.top

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.nseapplication1.ChartActivity
import com.example.nseapplication1.R
import java.util.Locale

class StockAdapter(
    private val isGainer: Boolean
) : RecyclerView.Adapter<StockAdapter.StockViewHolder>() {

    private var stocks = emptyList<StockItem>()

    fun submitList(list: List<StockItem>) {
        stocks = list.take(10)
        notifyDataSetChanged()
    }

    class StockViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val symbol: TextView = view.findViewById(R.id.tvSymbol)
        val change: TextView = view.findViewById(R.id.tvChange)
        val price: TextView = view.findViewById(R.id.tvPrice)
        val btnChart: ImageButton = view.findViewById(R.id.btnChart)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): StockViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mover, parent, false)

        return StockViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: StockViewHolder,
        position: Int
    ) {
        val stock = stocks[position]
        holder.symbol.text = stock.symbol ?: "N/A"

        val change = stock.percentChange
        holder.change.text = change?.let {
            String.format(Locale.US, "%+.2f%%", it)
        } ?: "N/A"

        holder.change.setTextColor(
            Color.parseColor(
                if (isGainer) "#16834A" else "#D32F2F"
            )
        )

        holder.price.text = "Last price: ${
            stock.lastPrice?.let {
                String.format(Locale.US, "₹%.2f", it)
            } ?: "N/A"
        }"

        holder.btnChart.setOnClickListener {
            val context = it.context
            val intent = Intent(context, ChartActivity::class.java).apply {
                putExtra("SYMBOL", stock.symbol)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = stocks.size
}
