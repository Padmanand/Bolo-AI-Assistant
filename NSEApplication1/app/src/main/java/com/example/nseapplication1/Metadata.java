package com.example.nseapplication1;

import com.google.gson.annotations.SerializedName;

public class Metadata {

    @SerializedName("symbol")
    private String symbol;

    @SerializedName("prevClose")
    private double prevClose;

    @SerializedName("iep")
    private double iep;

    @SerializedName("change")
    private double change;

    @SerializedName("pChange")
    private double pChange;

    public String getSymbol() {
        return symbol;
    }

    public double getPrevClose() {
        return prevClose;
    }

    public double getIep() {
        return iep;
    }

    public double getChange() {
        return change;
    }

    public double getPChange() {
        return pChange;
    }
}