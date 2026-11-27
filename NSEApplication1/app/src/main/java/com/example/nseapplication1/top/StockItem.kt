package com.example.nseapplication1.top

data class StockItem(
    val symbol: String,
    val series: String,
    val lastPrice: Double,
    val percentChange: Double
)