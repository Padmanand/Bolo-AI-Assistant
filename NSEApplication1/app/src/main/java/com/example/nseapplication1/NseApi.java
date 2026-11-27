package com.example.nseapplication1;


import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface NseApi {

    @GET("api/market-data-pre-open")
    Call<NsePreOpenResponse> getPreOpenData(
            @Query("key") String key
    );
}