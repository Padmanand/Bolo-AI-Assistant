package com.example.nseapplication1.top

data class TopMovers(
    val gainers: List<StockItem>,
    val losers: List<StockItem>,
    val timestamp: String
)