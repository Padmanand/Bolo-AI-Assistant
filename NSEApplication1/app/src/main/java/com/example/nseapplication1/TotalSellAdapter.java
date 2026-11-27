package com.example.nseapplication1;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class TotalSellAdapter extends RecyclerView.Adapter<TotalSellAdapter.ViewHolder> {

    private final List<StockTotalSellItem> items;
    private final NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);

    public TotalSellAdapter(List<StockTotalSellItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_total_buy, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StockTotalSellItem item = items.get(position);
        holder.tvStockSymbol.setText(item.getSymbol());
        holder.tvStockBuyAmount.setText(formatAmount(item.getTotalBuyAmount()));
        holder.tvStockQty.setText("Qty: " + numberFormat.format(item.getBuyQuantity()));
        holder.tvStockSellAmount.setText(formatAmount(item.getTotalSellAmount()));
        holder.tvStockSellQty.setText("Qty: " + numberFormat.format(item.getSellQuantity()));

        holder.btnChart.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ChartActivity.class);
            intent.putExtra("SYMBOL", item.getSymbol());
            v.getContext().startActivity(intent);
        });
    }

    private String formatAmount(double amount) {
        if (amount >= 1_00_00_000) {
            return String.format(Locale.US, "₹%.2f Cr", amount / 1_00_00_000.0);
        } else if (amount >= 1_00_000) {
            return String.format(Locale.US, "₹%.2f L", amount / 1_00_00_000.0);
        } else if (amount >= 1_000) {
            return String.format(Locale.US, "₹%.2f K", amount / 1_000.0);
        } else {
            return String.format(Locale.US, "₹%.2f", amount);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStockSymbol, tvStockBuyAmount, tvStockQty, tvStockSellAmount, tvStockSellQty;
        ImageButton btnChart;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStockSymbol = itemView.findViewById(R.id.tvStockSymbol);
            tvStockBuyAmount = itemView.findViewById(R.id.tvStockBuyAmount);
            tvStockQty = itemView.findViewById(R.id.tvStockQty);
            tvStockSellAmount = itemView.findViewById(R.id.tvStockSellAmount);
            tvStockSellQty = itemView.findViewById(R.id.tvStockSellQty);
            btnChart = itemView.findViewById(R.id.btnChart);
        }
    }
}
