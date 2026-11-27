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

public class TotalBuyFragment extends Fragment {

    private TextView tvTotalBuyValue, tvTotalBuyQty, tvTimeStampTotalBuy;
    private Button btnRefreshTotalBuy;
    private ProgressBar progressBarTotalBuy;
    private TotalBuyAdapter adapter;
    private final List<StockTotalBuyItem> stockList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_total_buy, container, false);

        tvTotalBuyValue = view.findViewById(R.id.tvTotalBuyValue);
        tvTotalBuyQty = view.findViewById(R.id.tvTotalBuyQty);
        tvTimeStampTotalBuy = view.findViewById(R.id.tvTimeStampTotalBuy);
        btnRefreshTotalBuy = view.findViewById(R.id.btnRefreshTotalBuy);
        progressBarTotalBuy = view.findViewById(R.id.progressBarTotalBuy);
        RecyclerView rvTotalBuyStocks = view.findViewById(R.id.rvTotalBuyStocks);

        rvTotalBuyStocks.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TotalBuyAdapter(stockList);
        rvTotalBuyStocks.setAdapter(adapter);

        loadData();

        btnRefreshTotalBuy.setOnClickListener(v -> loadData());

        return view;
    }

    private void loadData() {
        if (progressBarTotalBuy == null) return;
        progressBarTotalBuy.setVisibility(View.VISIBLE);
        btnRefreshTotalBuy.setEnabled(false);
        tvTimeStampTotalBuy.setText("Loading...");

        NseRepository repository = new NseRepository();
        repository.getPreOpenData(new Callback<NsePreOpenResponse>() {
            @Override
            public void onResponse(Call<NsePreOpenResponse> call, Response<NsePreOpenResponse> response) {
                if (!isAdded()) return;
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

                        if (buyQty > sellQty) {
                            totalBuyQuantity += buyQty;
                            double stockBuyAmount = buyQty * iep;
                            totalBuyAmount += stockBuyAmount;

                            stockList.add(new StockTotalBuyItem(metadata.getSymbol(), buyQty, sellQty, iep));
                        }
                    }
                }

                stockList.sort((a, b) -> Double.compare(b.getTotalBuyAmount(), a.getTotalBuyAmount()));
                adapter.notifyDataSetChanged();

                tvTotalBuyValue.setText(formatAmount(totalBuyAmount));

                NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);
                tvTotalBuyQty.setText("Total Buy Quantity: " + numberFormat.format(totalBuyQuantity));
                tvTimeStampTotalBuy.setText("Data loaded successfully (" + stockList.size() + " stocks)");
            }

            @Override
            public void onFailure(Call<NsePreOpenResponse> call, Throwable t) {
                if (!isAdded()) return;
                progressBarTotalBuy.setVisibility(View.GONE);
                btnRefreshTotalBuy.setEnabled(true);
                tvTimeStampTotalBuy.setText("Network error: " + t.getMessage());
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
