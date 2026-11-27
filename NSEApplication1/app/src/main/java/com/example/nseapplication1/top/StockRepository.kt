package com.example.nseapplication1.top

import android.util.Log
import com.example.nseapplication1.pojo.StockItemActive
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Response

data class QuoteData(val totalBuyQty: Long, val totalSellQty: Long)

object StockRepository {

    suspend fun fetchTopMovers(string : String): TopMovers {
        val response = when (string) {
            "G" -> RetrofitClient.api.getMarketSnapshot()
            "L" -> RetrofitClient.api.getMarketSnapshotL()
            else -> throw IllegalArgumentException("Invalid type: $string")
        }


        if (!response.isSuccessful) {
            throw Exception("NSE HTTP error: ${response.code()}")
        }

        val body = response.body()?.string()
            ?: throw Exception("Empty NSE response")

        val data = JSONObject(body).getJSONObject("data")

        fun parseStocks(key: String): List<StockItem> {
            val array = data.optJSONArray(key) ?: return emptyList()

            return (0 until minOf(array.length(), 10)).map { i ->
                val stock = array.getJSONObject(i)

                fun getDouble(vararg keys: String): Double {
                    for (k in keys) {
                        val v = stock.opt(k)
                        if (v != null) {
                            when (v) {
                                is Number -> return v.toDouble()
                                is String -> {
                                    val cleaned = v.replace("+", "").replace("%", "").trim()
                                    cleaned.toDoubleOrNull()?.let { return it }
                                }
                            }
                        }
                    }
                    return 0.0
                }

                StockItem(
                    symbol = stock.optString("symbol", stock.optString("symbolName", "N/A")),
                    series = stock.optString("series", "EQ"),
                    lastPrice = getDouble("lastPrice", "last_price", "ltp", "price"),
                    percentChange = getDouble("pChange", "pchange", "perChange", "change", "netChange", "p_change", "changePercent")
                )
            }
        }

        return TopMovers(
            gainers = parseStocks("topGainers"),
            losers = parseStocks("topLoosers"),
            timestamp = data.optString("Timestamp", "Unknown")
        )
    }

    suspend fun fetchDerivativesSnapshotByVolume(): List<StockItemActive> {
        val response = RetrofitClient.api.getDerivativesSnapshot("contracts", 20)
        if (!response.isSuccessful) {
            throw Exception("NSE HTTP error: ${response.code()}")
        }
        val body = response.body()?.string() ?: throw Exception("Empty response")

        val json = JSONObject(body)
        val volumeObj = json.optJSONObject("volume") ?: json
        val array = volumeObj.optJSONArray("data") ?: json.optJSONArray("data") ?: return emptyList()

        return (0 until array.length()).mapNotNull { i ->
            val obj = array.optJSONObject(i) ?: return@mapNotNull null

            val symbol = obj.optString("identifier",
                obj.optString("symbol",
                obj.optString("instrumentName",
                obj.optString("contractName",
                obj.optString("contract", "N/A")))))

            val identifier = obj.optString("identifier", "")
            val instrumentType = obj.optString("instrumentType", "")
            val expiryDate = obj.optString("expiryDate", "")
            val optionType = obj.optString("optionType", "")
            val strikePrice = obj.optDouble("strikePrice", 0.0)
            val underlying = obj.optString("underlying", symbol.replace(Regex(" \\d+ (CE|PE)"), "").replace(Regex("-(EQ|FUT)"), ""))

            val lastPrice = obj.optDouble("lastPrice", obj.optDouble("ltp", 0.0))
            val pChange = obj.optDouble("pChange", obj.optDouble("perChange", 0.0))

            val volume = obj.optInt("numberOfContractsTraded", 0)
            val value = obj.optDouble("totalTurnover", 0.0)
            var buyQty = obj.optLong("totalBuyQuantity", obj.optLong("buyQuantity", 0L))
            var sellQty = obj.optLong("totalSellQuantity", obj.optLong("sellQuantity", 0L))

            if (buyQty == 0L && sellQty == 0L && identifier.isNotEmpty()) {
                try {
                    val quoteResp = RetrofitClient.api.getSymbolDerivativesData(
                        symbol = underlying.ifEmpty { "NIFTY" },
                        identifier = identifier,
                        type = "W"
                    )
                    if (quoteResp.isSuccessful) {
                        val qBody = quoteResp.body()?.string()
                        if (qBody != null) {
                            val qJson = JSONObject(qBody)
                            val derivateArray = qJson.optJSONArray("derivateResponse")
                            val objDetail = if (derivateArray != null && derivateArray.length() > 0) {
                                derivateArray.optJSONObject(0) ?: qJson
                            } else {
                                qJson.optJSONObject("derivateResponse") ?: qJson
                            }
                            val orderBook = objDetail.optJSONObject("orderBook") ?: objDetail
                            buyQty = orderBook.optLong("totalBuyQuantity", orderBook.optLong("totalBuy", 0L))
                            sellQty = orderBook.optLong("totalSellQuantity", orderBook.optLong("totalSell", 0L))
                        }
                    }
                } catch (_: Exception) {}
            }

            StockItemActive(
                symbol = symbol,
                identifier = identifier,
                instrumentType = instrumentType,
                expiryDate = expiryDate,
                optionType = optionType,
                strikePrice = strikePrice,
                underlying = underlying,
                lastPrice = lastPrice,
                percentChange = pChange,
                volume = volume,
                value = value,
                buyQuantity = buyQty,
                sellQuantity = sellQty
            )
        }
    }

    suspend fun fetchDerivativesSnapshotByValue(): List<StockItemActive> {
        val response = RetrofitClient.api.getDerivativesSnapshot("contracts", 20)
        if (!response.isSuccessful) {
            throw Exception("NSE HTTP error: ${response.code()}")
        }
        val body = response.body()?.string() ?: throw Exception("Empty response")

        val json = JSONObject(body)
        val volumeObj = json.optJSONObject("value") ?: json
        val array = volumeObj.optJSONArray("data") ?: json.optJSONArray("data") ?: return emptyList()

        return (0 until array.length()).mapNotNull { i ->
            val obj = array.optJSONObject(i) ?: return@mapNotNull null

            val symbol = obj.optString("identifier",
                obj.optString("symbol",
                    obj.optString("instrumentName",
                        obj.optString("contractName",
                            obj.optString("contract", "N/A")))))

            val identifier = obj.optString("identifier", "")
            val instrumentType = obj.optString("instrumentType", "")
            val expiryDate = obj.optString("expiryDate", "")
            val optionType = obj.optString("optionType", "")
            val strikePrice = obj.optDouble("strikePrice", 0.0)
            val underlying = obj.optString("underlying", symbol.replace(Regex(" \\d+ (CE|PE)"), "").replace(Regex("-(EQ|FUT)"), ""))

            val lastPrice = obj.optDouble("lastPrice", obj.optDouble("ltp", 0.0))
            val pChange = obj.optDouble("pChange", obj.optDouble("perChange", 0.0))

            val volume = obj.optInt("numberOfContractsTraded", 0)
            val value = obj.optDouble("totalTurnover", 0.0)
            var buyQty = obj.optLong("totalBuyQuantity", obj.optLong("buyQuantity", 0L))
            var sellQty = obj.optLong("totalSellQuantity", obj.optLong("sellQuantity", 0L))

            if (buyQty == 0L && sellQty == 0L && identifier.isNotEmpty()) {
                try {
                    val quoteResp = RetrofitClient.api.getSymbolDerivativesData(
                        symbol = underlying.ifEmpty { "NIFTY" },
                        identifier = identifier,
                        type = "W"
                    )
                    if (quoteResp.isSuccessful) {
                        val qBody = quoteResp.body()?.string()
                        if (qBody != null) {
                            val qJson = JSONObject(qBody)
                            val derivateArray = qJson.optJSONArray("derivateResponse")
                            val objDetail = if (derivateArray != null && derivateArray.length() > 0) {
                                derivateArray.optJSONObject(0) ?: qJson
                            } else {
                                qJson.optJSONObject("derivateResponse") ?: qJson
                            }
                            val orderBook = objDetail.optJSONObject("orderBook") ?: objDetail
                            buyQty = orderBook.optLong("totalBuyQuantity", orderBook.optLong("totalBuy", 0L))
                            sellQty = orderBook.optLong("totalSellQuantity", orderBook.optLong("totalSell", 0L))
                        }
                    }
                } catch (_: Exception) {}
            }

            StockItemActive(
                symbol = symbol,
                identifier = identifier,
                instrumentType = instrumentType,
                expiryDate = expiryDate,
                optionType = optionType,
                strikePrice = strikePrice,
                underlying = underlying,
                lastPrice = lastPrice,
                percentChange = pChange,
                volume = volume,
                value = value,
                buyQuantity = buyQty,
                sellQuantity = sellQty
            )
        }
    }

    suspend fun fetchDerivativeQuote(identifier: String): QuoteData {
        val response = RetrofitClient.api.getDerivativeQuote(identifier)
        if (!response.isSuccessful) {
            throw Exception("NSE HTTP error: ${response.code()}")
        }
        val body = response.body()?.string() ?: throw Exception("Empty response")
        val json = JSONObject(body)

        val orderBook = json.optJSONObject("marketDeptOrderBook")
            ?: json.optJSONObject("orderBook")
            ?: json.optJSONObject("priceInfo")
            ?: json

        val totalBuy = orderBook.optLong("totalBuyQuantity", orderBook.optLong("totalBuy", 0L))
        val totalSell = orderBook.optLong("totalSellQuantity", orderBook.optLong("totalSell", 0L))

        return QuoteData(totalBuy, totalSell)
    }
}
