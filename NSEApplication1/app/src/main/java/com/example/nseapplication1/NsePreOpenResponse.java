package com.example.nseapplication1;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class NsePreOpenResponse {

    @SerializedName("data")
    private List<NseData> data;

    public List<NseData> getData() {
        return data;
    }
}