package com.example.nseapplication1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TotalSellFragment extends Fragment {

    private TextView tvTotalSellValue, tvTotalSellQty, tvTimeStampTotalSell;
    private Button btnRefreshTotalSell;
    private ProgressBar progressBarTotalSell;
    private TotalSellAdapter adapter;
    private final List<StockTotalSellItem> stockList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_total_sell, container, false);

        tvTotalSellValue = view.findViewById(R.id.tvTotalSellValue);
        tvTotalSellQty = view.findViewById(R.id.tvTotalSellQty);
        tvTimeStampTotalSell = view.findViewById(R.id.tvTimeStampTotalSell);
        btnRefreshTotalSell = view.findViewById(R.id.btnRefreshTotalSell);
        progressBarTotalSell = view.findViewById(R.id.progressBarTotalSell);
        RecyclerView rvTotalSellStocks = view.findViewById(R.id.rvTotalSellStocks);

        rvTotalSellStocks.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TotalSellAdapter(stockList);
        rvTotalSellStocks.setAdapter(adapter);

        loadData();

        btnRefreshTotalSell.setOnClickListener(v -> loadData());

        return view;
    }

    private void loadData() {
        if (progressBarTotalSell == null) return;
        progressBarTotalSell.setVisibility(View.VISIBLE);
        btnRefreshTotalSell.setEnabled(false);
        tvTimeStampTotalSell.setText("Loading...");

        NseRepository repository = new NseRepository();
        repository.getPreOpenData(new Callback<NsePreOpenResponse>() {
            @Override
            public void onResponse(Call<NsePreOpenResponse> call, Response<NsePreOpenResponse> response) {
                if (!isAdded()) return;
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

                        if (sellQty > buyQty) {
                            totalSellQuantity += sellQty;
                            double stockSellAmount = sellQty * iep;
                            totalSellAmount += stockSellAmount;

                            stockList.add(new StockTotalSellItem(metadata.getSymbol(), buyQty, sellQty, iep));
                        }
                    }
                }

                stockList.sort((a, b) -> Double.compare(b.getTotalSellAmount(), a.getTotalSellAmount()));
                adapter.notifyDataSetChanged();

                tvTotalSellValue.setText(formatAmount(totalSellAmount));

                NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);
                tvTotalSellQty.setText("Total Sell Quantity: " + numberFormat.format(totalSellQuantity));
                tvTimeStampTotalSell.setText("Data loaded successfully (" + stockList.size() + " stocks)");
            }

            @Override
            public void onFailure(Call<NsePreOpenResponse> call, Throwable t) {
                if (!isAdded()) return;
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
