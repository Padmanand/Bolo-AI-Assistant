package com.example.nseapplication1.top

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface StockApiService {

    @GET("api/NextApi/apiClient")
    suspend fun getMarketSnapshot(
        @Query("functionName") functionName: String = "getMarketSnapshot",
        @Query("type") type: String = "G"
    ): Response<ResponseBody>

    @GET("api/NextApi/apiClient")
    suspend fun getMarketSnapshotL(
        @Query("functionName") functionName: String = "getMarketSnapshot",
        @Query("type") type: String = "L"
    ): Response<ResponseBody>

    @GET("api/snapshot-derivatives-equity")
    suspend fun getDerivativesSnapshot(
        @Query("index") index: String = "contracts",
        @Query("limit") limit: Int = 20
    ): Response<ResponseBody>

    @GET("api/live-analysis-most-active-securities")
    suspend fun getMostActiveSecurities(
        @Query("index") index: String = "all"
    ): Response<ResponseBody>

    @GET("api/quote-derivative")
    suspend fun getDerivativeQuote(
        @Query("identifier") identifier: String
    ): Response<ResponseBody>

    @GET("api/NextApi/apiClient/GetQuoteApi?functionName=getTradeInfoDerivative")
    suspend fun getSymbolDerivativesData(
        @Query("symbol") symbol: String,
        @Query("identifier") identifier: String,
        @Query("type") type: String
    ): Response<ResponseBody>
}
