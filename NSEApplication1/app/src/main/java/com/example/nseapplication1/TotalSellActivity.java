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

public class TotalSellActivity extends AppCompatActivity {

    private TextView tvTotalSellValue, tvTotalSellQty, tvTimeStampTotalSell;
    private Button btnRefreshTotalSell;
    private ProgressBar progressBarTotalSell;
    private TotalSellAdapter adapter;
    private final List<StockTotalSellItem> stockList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_total_sell);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Sell Amount");
        }

        tvTotalSellValue = findViewById(R.id.tvTotalSellValue);
        tvTotalSellQty = findViewById(R.id.tvTotalSellQty);
        tvTimeStampTotalSell = findViewById(R.id.tvTimeStampTotalSell);
        btnRefreshTotalSell = findViewById(R.id.btnRefreshTotalSell);
        progressBarTotalSell = findViewById(R.id.progressBarTotalSell);
        RecyclerView rvTotalSellStocks = findViewById(R.id.rvTotalSellStocks);

        rvTotalSellStocks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TotalSellAdapter(stockList);
        rvTotalSellStocks.setAdapter(adapter);

        loadData();

        btnRefreshTotalSell.setOnClickListener(v -> loadData());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadData() {
        progressBarTotalSell.setVisibility(View.VISIBLE);
        btnRefreshTotalSell.setEnabled(false);
        tvTimeStampTotalSell.setText("Loading...");

        NseRepository repository = new NseRepository();
        repository.getPreOpenData(new Callback<NsePreOpenResponse>() {
            @Override
            public void onResponse(Call<NsePreOpenResponse> call, Response<NsePreOpenResponse> response) {
                progressBarTotalSell.setVisibility(View.GONE);
                btnRefreshTotalSell.setEnabled(true);

                if (!response.isSuccessful() || response.body() == null || response.body().getData() == null) {
                    tvTimeStampTotalSell.setText("Failed to load data");
                    return;
                }

                double totalSellAmount = 0.0;
                long totalSellQuantity = 0;
                stockList.clear();

                for (NseData item : response.body().getData()) {
                    Metadata metadata = item.getMetadata();
                    Detail detail = item.getDetail();

                    if (metadata != null && detail != null && detail.getPreOpenMarket() != null) {
                        long buyQty = detail.getPreOpenMarket().getTotalBuyQuantity();
                        long sellQty = detail.getPreOpenMarket().getTotalSellQuantity();
                        double iep = metadata.getIep();

                        // Filter: Total Sell Quantity > Total Buy Quantity
                        if (sellQty > buyQty) {
                            totalSellQuantity += sellQty;
                            double stockSellAmount = sellQty * iep;
                            totalSellAmount += stockSellAmount;

                            stockList.add(new StockTotalSellItem(metadata.getSymbol(), buyQty, sellQty, iep));
                        }
                    }
                }

                // Sort by highest total sell amount to lowest
                stockList.sort((a, b) -> Double.compare(b.getTotalSellAmount(), a.getTotalSellAmount()));
                adapter.notifyDataSetChanged();

                tvTotalSellValue.setText(formatAmount(totalSellAmount));

                NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);
                tvTotalSellQty.setText("Total Sell Quantity: " + numberFormat.format(totalSellQuantity));
                tvTimeStampTotalSell.setText("Data loaded successfully (" + stockList.size() + " stocks)");
            }

            @Override
            public void onFailure(Call<NsePreOpenResponse> call, Throwable t) {
                progressBarTotalSell.setVisibility(View.GONE);
                btnRefreshTotalSell.setEnabled(true);
                tvTimeStampTotalSell.setText("Network error: " + t.getMessage());
            }
        });
    }

    private String formatAmount(double amount) {
        if (amount >= 1_00_00_000) {
            return String.format(Locale.US, "₹%.2f Cr", amount / 1_00_00_000.0);
        } else if (amount >= 1_00_000) {
            return String.format(Locale.US, "₹%.2f L", amount / 1_00_000.0);
        } else if (amount >= 1_000) {
            return String.format(Locale.US, "₹%.2f K", amount / 1_000.0);
        } else {
            return String.format(Locale.US, "₹%.2f", amount);
        }
    }
}
