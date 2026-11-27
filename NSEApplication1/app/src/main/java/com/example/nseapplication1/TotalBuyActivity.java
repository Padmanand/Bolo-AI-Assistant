package com.example.nseapplication1;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TotalBuyActivity extends AppCompatActivity {

    private TextView tvTotalBuyValue, tvTotalBuyQty, tvTimeStampTotalBuy;
    private Button btnRefreshTotalBuy;
    private ProgressBar progressBarTotalBuy;
    private TotalBuyAdapter adapter;
    private final List<StockTotalBuyItem> stockList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_total_buy);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Buy Amount");
        }

        tvTotalBuyValue = findViewById(R.id.tvTotalBuyValue);
        tvTotalBuyQty = findViewById(R.id.tvTotalBuyQty);
        tvTimeStampTotalBuy = findViewById(R.id.tvTimeStampTotalBuy);
        btnRefreshTotalBuy = findViewById(R.id.btnRefreshTotalBuy);
        progressBarTotalBuy = findViewById(R.id.progressBarTotalBuy);
        RecyclerView rvTotalBuyStocks = findViewById(R.id.rvTotalBuyStocks);

        rvTotalBuyStocks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TotalBuyAdapter(stockList);
        rvTotalBuyStocks.setAdapter(adapter);

        loadData();

        btnRefreshTotalBuy.setOnClickListener(v -> loadData());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadData() {
        progressBarTotalBuy.setVisibility(View.VISIBLE);
        btnRefreshTotalBuy.setEnabled(false);
        tvTimeStampTotalBuy.setText("Loading...");

        NseRepository repository = new NseRepository();
        repository.getPreOpenData(new Callback<NsePreOpenResponse>() {
            @Override
            public void onResponse(Call<NsePreOpenResponse> call, Response<NsePreOpenResponse> response) {
                progressBarTotalBuy.setVisibility(View.GONE);
                btnRefreshTotalBuy.setEnabled(true);

                if (!response.isSuccessful() || response.body() == null || response.body().getData() == null) {
                    tvTimeStampTotalBuy.setText("Failed to load data");
                    return;
                }

                double totalBuyAmount = 0.0;
                long totalBuyQuantity = 0;
                stockList.clear();

                for (NseData item : response.body().getData()) {
                    Metadata metadata = item.getMetadata();
                    Detail detail = item.getDetail();

                    if (metadata != null && detail != null && detail.getPreOpenMarket() != null) {
                        long buyQty = detail.getPreOpenMarket().getTotalBuyQuantity();
                        long sellQty = detail.getPreOpenMarket().getTotalSellQuantity();
                        double iep = metadata.getIep();

                        // Filter: Total Buy Quantity > Total Sell Quantity
                        if (buyQty > sellQty) {
                            totalBuyQuantity += buyQty;
                            double stockBuyAmount = buyQty * iep;
                            totalBuyAmount += stockBuyAmount;

                            stockList.add(new StockTotalBuyItem(metadata.getSymbol(), buyQty, sellQty, iep));
                        }
                    }
                }

                // Sort by highest buy amount to lowest
                stockList.sort((a, b) -> Double.compare(b.getTotalBuyAmount(), a.getTotalBuyAmount()));
                adapter.notifyDataSetChanged();

                tvTotalBuyValue.setText(formatAmount(totalBuyAmount));

                NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);
                tvTotalBuyQty.setText("Total Buy Quantity: " + numberFormat.format(totalBuyQuantity));
                tvTimeStampTotalBuy.setText("Data loaded successfully (" + stockList.size() + " stocks)");
            }

            @Override
            public void onFailure(Call<NsePreOpenResponse> call, Throwable t) {
                progressBarTotalBuy.setVisibility(View.GONE);
                btnRefreshTotalBuy.setEnabled(true);
                tvTimeStampTotalBuy.setText("Network error: " + t.getMessage());
            }
        });
    }

    private String formatAmount(double amount) {
        if (amount >= 1_00_00_000) {
            return String.format(Locale.US, "₹%.2f Cr", amount / 1_00_00_000.0);
        } else if (amount >= 1_00_00_000) {
            return String.format(Locale.US, "₹%.2f L", amount / 1_00_00_000.0); // Wait, 1_00_000
        } else if (amount >= 1_00_00_000) {
            return String.format(Locale.US, "₹%.2f K", amount / 1_00_00_000.0);
        } else if (amount >= 1_00_000) {
            return String.format(Locale.US, "₹%.2f L", amount / 1_00_000.0);
        } else if (amount >= 1_000) {
            return String.format(Locale.US, "₹%.2f K", amount / 1_000.0);
        } else {
            return String.format(Locale.US, "₹%.2f", amount);
        }
    }
}
