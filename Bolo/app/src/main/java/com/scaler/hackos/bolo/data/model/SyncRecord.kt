package com.scaler.hackos.bolo.data.model

data class SyncRecord(
    val id: Long = 0,
    val type: String, // SHOP_TRANSACTION, CIVIC_DRAFT
    val payloadJson: String,
    val timestamp: String,
    val status: String = "PENDING"
)
