package com.example.nseapplication1;

import org.jetbrains.annotations.NotNull;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import okhttp3.OkHttpClient;
import okhttp3.Request;

public class RetrofitClient {

    private static Retrofit retrofit;

    public static Retrofit getClient() {

        if (retrofit == null) {

            NseCookieJar cookieJar =
                    new NseCookieJar();

            OkHttpClient client =
                    new OkHttpClient.Builder()

                            .cookieJar(cookieJar)

                            .addInterceptor(chain -> {

                                Request request =
                                        chain.request()
                                                .newBuilder()

                                                .header(
                                                        "User-Agent",
                                                        "Mozilla/5.0 " +
                                                        "(Linux; Android 10) " +
                                                        "AppleWebKit/537.36 " +
                                                        "(KHTML, like Gecko) " +
                                                        "Chrome/120.0 " +
                                                        "Mobile Safari/537.36"
                                                )

                                                .header(
                                                        "Accept",
                                                        "application/json"
                                                )

                                                .header(
                                                        "Referer",
                                                        "https://www.nseindia.com/"
                                                )

                                                .header(
                                                        "Accept-Language",
                                                        "en-US,en;q=0.9"
                                                )

                                                .build();

                                return chain.proceed(request);
                            })

                            .build();

            retrofit =
                    new Retrofit.Builder()

                            .baseUrl(
                                    "https://www.nseindia.com/"
                            )

                            .client(client)

                            .addConverterFactory(
                                    GsonConverterFactory.create()
                            )

                            .build();
        }

        return retrofit;
    }


}