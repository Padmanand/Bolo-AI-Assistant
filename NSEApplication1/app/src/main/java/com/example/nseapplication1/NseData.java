package com.example.nseapplication1;

import com.google.gson.annotations.SerializedName;

public class NseData {

    @SerializedName("metadata")
    private Metadata metadata;

    @SerializedName("detail")
    private Detail detail;

    public Metadata getMetadata() {
        return metadata;
    }

    public Detail getDetail() {
        return detail;
    }
}