package com.example.nseapplication1;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SellRatioFragment extends Fragment {

    private RecyclerView recyclerView;
    private Button btnRefresh;
    private StockAdapter1 adapter;
    private TextView tvTimeStamp, tvTotalStocks;
    private ProgressBar progressBar;
    private EditText etSearch;

    private final List<StockItem> stockList = new ArrayList<>();
    private final List<StockItem> allStockList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_main, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        btnRefresh = view.findViewById(R.id.btnRefresh);
        tvTimeStamp = view.findViewById(R.id.time_stamp);
        tvTotalStocks = view.findViewById(R.id.tvTotalStocks);
        progressBar = view.findViewById(R.id.progressBar);
        etSearch = view.findViewById(R.id.etSearch);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new StockAdapter1(stockList);
        recyclerView.setAdapter(adapter);

        loadNseData();

        btnRefresh.setOnClickListener(v -> loadNseData());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterStocks(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        return view;
    }

    private void filterStocks(String query) {
        stockList.clear();
        String searchText = query.trim().toUpperCase(Locale.ROOT);
        for (StockItem item : allStockList) {
            if (item.getSymbol() != null && item.getSymbol().toUpperCase(Locale.ROOT).contains(searchText)) {
                stockList.add(item);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void loadNseData() {
        if (progressBar == null) return;
        progressBar.setVisibility(View.VISIBLE);
        btnRefresh.setEnabled(false);
        tvTimeStamp.setText("Loading...");

        NseRepository repository = new NseRepository();
        repository.getPreOpenData(new Callback<NsePreOpenResponse>() {
            @Override
            public void onResponse(Call<NsePreOpenResponse> call, Response<NsePreOpenResponse> response) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                btnRefresh.setEnabled(true);

                if (!response.isSuccessful() || response.body() == null) {
                    tvTimeStamp.setText("Failed to load data");
                    return;
                }

                stockList.clear();

                for (NseData item : response.body().getData()) {
                    Metadata metadata = item.getMetadata();
                    Detail detail = item.getDetail();
                    PreOpenMarket preOpenMarket = detail != null ? detail.getPreOpenMarket() : null;

                    long buy = preOpenMarket != null ? preOpenMarket.getTotalBuyQuantity() : 0;
                    long sell = preOpenMarket != null ? preOpenMarket.getTotalSellQuantity() : 0;
                    double ratio = buy > 0 ? (double) sell / buy : 0;

                    if (sell > buy) {
                        stockList.add(new StockItem(metadata.getSymbol(), buy, sell, ratio, metadata.getIep(), metadata.getPChange()));
                    }
                }

                stockList.sort((a, b) -> Long.compare(b.getSellQuantity(), a.getSellQuantity()));

                allStockList.clear();
                allStockList.addAll(stockList);

                tvTotalStocks.setText("Total Stocks: " + stockList.size());
                filterStocks(etSearch.getText().toString());
                adapter.notifyDataSetChanged();
                updateLastUpdatedTime();
            }

            @Override
            public void onFailure(Call<NsePreOpenResponse> call, Throwable t) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                btnRefresh.setEnabled(true);
                tvTimeStamp.setText("Failed to load data");
            }
        });
    }

    private void updateLastUpdatedTime() {
        Calendar now = Calendar.getInstance();
        String lastUpdated = new SimpleDateFormat("dd-MM-yyyy hh:mm aa", Locale.ENGLISH).format(now.getTime()).toUpperCase(Locale.ENGLISH);
        if (tvTimeStamp != null) {
            tvTimeStamp.setText("Last Updated: " + lastUpdated);
        }
    }
}
