package com.example.nseapplication1.pojo

data class StockItemActive (
    val symbol: String,
    val identifier: String = "",
    val instrumentType: String = "",
    val expiryDate: String = "",
    val optionType: String = "",
    val strikePrice: Double = 0.0,
    val underlying: String = "",
    val lastPrice: Double,
    val volume : Int,
    val value : Double,
    val percentChange: Double,
    val buyQuantity: Long = 0,
    val sellQuantity: Long = 0
)
