package com.scaler.hackos.bolo.data.model

import kotlin.collections.listOf

data class OrderItem(
    val productName: String,
    val quantity: Double,
    val unit: String,
    val unitPrice: Double,
    val totalPrice: Double
)

data class Transaction(
    val id: Long = 0,
    val customerId: Long? = null,
    val customerName: String = "Cash Customer",
    val items: List<OrderItem> = listOf(),
    val totalAmount: Double,
    val paymentMode: String, // CASH, UPI, CREDIT
    val timestamp: String,
    val isSynced: Boolean = false
)
