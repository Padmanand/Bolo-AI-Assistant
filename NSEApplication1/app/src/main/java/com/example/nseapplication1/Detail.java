package com.example.nseapplication1;

import com.google.gson.annotations.SerializedName;

public class Detail {

    @SerializedName("preOpenMarket")
    private PreOpenMarket preOpenMarket;

    public PreOpenMarket getPreOpenMarket() {
        return preOpenMarket;
    }
}