package com.scaler.hackos.bolo.data.model

data class Customer(
    val id: Long = 0,
    val name: String,
    val phone: String,
    val udharBalance: Double = 0.0,
    val lastTransactionDate: String = ""
)
