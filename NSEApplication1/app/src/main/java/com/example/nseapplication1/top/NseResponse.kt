package com.example.nseapplication1.top

data class NseResponse(
    val data: List<NseStock>?
)

data class NseStock(
    val symbol: String?,
    val lastPrice: Double?,
    val pChange: Double?,
    val tradedQuantity: Long?
)