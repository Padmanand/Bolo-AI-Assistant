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

public class DerivativesSnapshotAdapter extends RecyclerView.Adapter<DerivativesSnapshotAdapter.ViewHolder> {

    private final List<DerivativeSnapshotItem> items;

    public DerivativesSnapshotAdapter(List<DerivativeSnapshotItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_derivative, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DerivativeSnapshotItem item = items.get(position);
        holder.tvSymbol.setText(item.getSymbol());
        holder.tvPrice.setText(String.format(Locale.US, "₹%.2f", item.getLastPrice()));

        double change = item.getPChange();
        holder.tvChange.setText(String.format(Locale.US, "%+.2f%%", change));
        holder.tvChange.setTextColor(Color.parseColor(change >= 0 ? "#16A34A" : "#DC2626"));

        holder.btnChart.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ChartActivity.class);
            intent.putExtra("SYMBOL", item.getSymbol().replaceAll(" (FUT|CE|PE).*$", ""));
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSymbol, tvPrice, tvChange;
        ImageButton btnChart;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSymbol = itemView.findViewById(R.id.tvSymbol);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvChange = itemView.findViewById(R.id.tvChange);
            btnChart = itemView.findViewById(R.id.btnChart);
        }
    }
}
