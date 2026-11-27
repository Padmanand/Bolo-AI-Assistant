package com.example.nseapplication1.top

import com.example.nseapplication1.top.StockApiService
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "https://www.nseindia.com/"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .cookieJar(NseCookieJar())
            .addInterceptor { chain ->

                val request: Request = chain.request()
                    .newBuilder()
                    .header(
                        "User-Agent",
                        "Mozilla/5.0 (Linux; Android 10) " +
                                "AppleWebKit/537.36 (KHTML, like Gecko) " +
                                "Chrome/120.0 Mobile Safari/537.36"
                    )
                    .header("Accept", "application/json")
                    .header("Referer", "https://www.nseindia.com/")
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .build()

                chain.proceed(request)
            }
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: StockApiService by lazy {
        retrofit.create(StockApiService::class.java)
    }
}
