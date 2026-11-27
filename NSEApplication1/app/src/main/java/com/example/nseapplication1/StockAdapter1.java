package com.example.nseapplication1;

import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class StockAdapter1
        extends RecyclerView.Adapter<StockAdapter1.ViewHolder> {

    private final List<StockItem> stocks;

    public StockAdapter1(List<StockItem> stocks) {
        this.stocks = stocks;

        // Highest Sell Quantity first
        this.stocks.sort((a, b) ->
                Long.compare(
                        b.getSellQuantity(),
                        a.getSellQuantity()
                )
        );
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        R.layout.item_stock,
                        parent,
                        false
                );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        StockItem stock = stocks.get(position);

        long buy = stock.getBuyQuantity();
        long sell = stock.getSellQuantity();

        holder.tvSymbol.setText(stock.getSymbol());

        if (sell > buy) {

            holder.tvBuy.setText(formatQuantity(buy));
            holder.tvSell.setText(formatQuantity(sell));

            holder.tvBuy.setTextColor(Color.GRAY);

            // Highest is Sell
            holder.tvSell.setTextColor(
                    Color.RED
            );

        } else {

            // Equal quantities
            holder.tvBuy.setText(formatQuantity(buy));
            holder.tvSell.setText(formatQuantity(sell));

            holder.tvBuy.setTextColor(Color.GRAY);
            holder.tvSell.setTextColor(Color.GRAY);
        }

        holder.tvRatio.setText(
                String.format(
                        "%.2f",
                        stock.getRatio()
                )
        );

        holder.btnChart.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ChartActivity.class);
            intent.putExtra("SYMBOL", stock.getSymbol());
            v.getContext().startActivity(intent);
        });
    }

    private String formatQuantity(long quantity) {
        if (quantity >= 1_00_00_000) {
            return String.format(Locale.US, "%.2f Cr", quantity / 1_00_00_000.0);
        } else if (quantity >= 1_00_000) {
            return String.format(Locale.US, "%.2f L", quantity / 1_00_000.0);
        } else if (quantity >= 1_000) {
            return String.format(Locale.US, "%.2f K", quantity / 1_000.0);
        } else {
            return String.valueOf(quantity);
        }
    }

    @Override
    public int getItemCount() {
        return stocks.size();
    }

    static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvSymbol;
        TextView tvBuy;
        TextView tvSell;
        TextView tvRatio;
        ImageButton btnChart;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvSymbol = itemView.findViewById(R.id.tvSymbol);
            tvBuy = itemView.findViewById(R.id.tvBuy);
            tvSell = itemView.findViewById(R.id.tvSell);
            tvRatio = itemView.findViewById(R.id.tvRatio);
            btnChart = itemView.findViewById(R.id.btnChart);
        }
    }
}
