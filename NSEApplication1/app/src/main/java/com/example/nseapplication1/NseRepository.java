package com.example.nseapplication1;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NseRepository {

    private final NseApi api;

    public NseRepository() {

        api = RetrofitClient
                .getClient()
                .create(NseApi.class);
    }

    public void getPreOpenData(
            Callback<NsePreOpenResponse> callback) {

        api.getPreOpenData("ALL")
                .enqueue(callback);
    }


}