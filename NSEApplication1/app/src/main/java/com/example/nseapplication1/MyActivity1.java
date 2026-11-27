package com.example.nseapplication1;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyActivity1 extends AppCompatActivity {

    private RecyclerView recyclerView;
    private Button btnRefresh;
    private StockAdapter1 adapter;
    private TextView tvTimeStamp, tvTotalStocks;
    private ProgressBar progressBar;

    private final List<StockItem> stockList =
            new ArrayList<>();

    private EditText etSearch;

    private final List<StockItem> allStockList =
            new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // Show ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView =
                findViewById(R.id.recyclerView);

        btnRefresh =
                findViewById(R.id.btnRefresh);

        tvTimeStamp =
                findViewById(R.id.time_stamp);

        tvTotalStocks =
                findViewById(R.id.tvTotalStocks);

        progressBar = findViewById(R.id.progressBar);

        etSearch = findViewById(R.id.etSearch);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter =
                new StockAdapter1(stockList);

        recyclerView.setAdapter(adapter);

        // Load data when app starts
        loadNseData();

        // Refresh button
        btnRefresh.setOnClickListener(v -> {

            loadNseData();

        });

        etSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                filterStocks(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void filterStocks(String query) {

        stockList.clear();

        String searchText = query.trim().toUpperCase(Locale.ROOT);

        for (StockItem item : allStockList) {

            if (item.getSymbol() != null &&
                    item.getSymbol()
                            .toUpperCase(Locale.ROOT)
                            .contains(searchText)) {

                stockList.add(item);
            }
        }

        adapter.notifyDataSetChanged();
    }

    private void loadNseData() {

        progressBar.setVisibility(View.VISIBLE);
        btnRefresh.setEnabled(false);

        tvTimeStamp.setText("Loading...");

        NseRepository repository =
                new NseRepository();

        repository.getPreOpenData(
                new Callback<NsePreOpenResponse>() {

                    @Override
                    public void onResponse(
                            Call<NsePreOpenResponse> call,
                            Response<NsePreOpenResponse> response) {

                        if (!response.isSuccessful()
                                || response.body() == null) {

                            Log.e(
                                    "NSE",
                                    "HTTP Error: "
                                            + response.code()
                            );

                            progressBar.setVisibility(View.GONE);
                            btnRefresh.setEnabled(true);
                            tvTimeStamp.setText("Failed to load data");

                            return;
                        }

//                        Gson gson = new Gson();
//
//                        String json = gson.toJson(response.body());
//
//                        Log.d("NSE_FULL_JSON", json);

                        stockList.clear();

                        int totalJsonCount = response.body().getData() != null ? response.body().getData().size() : 0;
                        tvTotalStocks.setText("Total Stocks: " + totalJsonCount);

                        for (NseData item :
                                response.body().getData()) {

                            Metadata metadata =
                                    item.getMetadata();

                            Detail detail =
                                    item.getDetail();

                            PreOpenMarket preOpenMarket =
                                    item.getDetail().getPreOpenMarket();



                            long buy = 0;
                            long sell = 0;

                            if (detail != null) {

//                                Log.d(
//                                        "NSE_DETAIL",
//                                        "DETAIL = " + new Gson().toJson(detail)
//                                );

                                if (preOpenMarket != null) {

                                    buy = preOpenMarket.getTotalBuyQuantity();
                                    sell = preOpenMarket.getTotalSellQuantity();

                                } else {

//                                    Log.e(
//                                            "NSE",
//                                            "OrderBook is NULL for: "
//                                                    + metadata.getSymbol()
//                                    );
                                }
                            }

                           // SELL RATIO: Sell quantity / Buy quantity
                            double ratio = 0;

                            if (buy > 0) {
                                ratio = (double) sell / buy;
                            }


                            // Keep only stocks where Sell Quantity > Buy Quantity
                            if (sell > buy) {
                                stockList.add(
                                        new StockItem(
                                                metadata.getSymbol(),
                                                buy,
                                                sell,
                                                ratio,
                                                metadata.getIep(),
                                                metadata.getPChange()
                                        )
                                );
                            }
                        }

                        // SELL LIST: Highest sell quantity first
                        stockList.sort(
                                (a, b) -> Long.compare(
                                        b.getSellQuantity(),
                                        a.getSellQuantity()
                                )
                        );

                        // Save the complete sorted API result
                        allStockList.clear();
                        allStockList.addAll(stockList);

                        tvTotalStocks.setText("Total Stocks: " + stockList.size());

                        // Apply the current search
                        filterStocks(etSearch.getText().toString());

                        adapter.notifyDataSetChanged();

                        Log.d(
                                "NSE",
                                "Data refreshed successfully"
                        );

                        progressBar.setVisibility(View.GONE);
                        btnRefresh.setEnabled(true);

                        updateLastUpdatedTime();
                    }

                    @Override
                    public void onFailure(
                            Call<NsePreOpenResponse> call,
                            Throwable t) {

                        progressBar.setVisibility(View.GONE);
                        btnRefresh.setEnabled(true);
                        tvTimeStamp.setText("Failed to load data");

                        Log.e(
                                "NSE",
                                "Network error",
                                t
                        );
                    }
                }
        );
    }

    private void updateLastUpdatedTime() {
        Calendar now = Calendar.getInstance();

        Calendar startTime = Calendar.getInstance();
        startTime.set(Calendar.HOUR_OF_DAY, 9);
        startTime.set(Calendar.MINUTE, 0);
        startTime.set(Calendar.SECOND, 0);
        startTime.set(Calendar.MILLISECOND, 0);

        Calendar endTime = Calendar.getInstance();
        endTime.set(Calendar.HOUR_OF_DAY, 9);
        endTime.set(Calendar.MINUTE, 8);
        endTime.set(Calendar.SECOND, 0);
        endTime.set(Calendar.MILLISECOND, 0);

        Calendar displayTime;

        if (now.before(startTime)) {

            displayTime = now;

        } else if (now.after(endTime)) {

            displayTime = endTime;

        } else {

            displayTime = now;
        }

        String lastUpdated = new SimpleDateFormat(
                "dd-MM-yyyy hh:mm aa",
                Locale.ENGLISH
        ).format(displayTime.getTime()).toUpperCase(Locale.ENGLISH);

        tvTimeStamp.setText("Last Updated: " + lastUpdated);
    }
}

