package com.example.nseapplication1;

import com.google.gson.annotations.SerializedName;

public class PreOpenMarket {

    @SerializedName("totalBuyQuantity")
    private long totalBuyQuantity;

    @SerializedName("totalSellQuantity")
    private long totalSellQuantity;

    @SerializedName("lastUpdateTime")
    private String lastUpdateTime;

    public String getLastUpdateTime() {
        return lastUpdateTime;
    }

    public long getTotalBuyQuantity() {
        return totalBuyQuantity;
    }

    public long getTotalSellQuantity() {
        return totalSellQuantity;
    }


}