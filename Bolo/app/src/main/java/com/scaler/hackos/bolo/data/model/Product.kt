package com.scaler.hackos.bolo.data.model

data class Product(
    val id: Long = 0,
    val name: String,
    val nameRegional: String,
    val price: Double,
    val unit: String, // kg, L, pack, pcs
    val stockQuantity: Double,
    val category: String = "General"
)
