package com.scaler.hackos.bolo.data.model

data class CivicComplaint(
    val id: Long = 0,
    val category: String, // Water Supply, Streetlight, Garbage, Road Damage, Birth Certificate, Ration Card
    val description: String,
    val location: String = "Location Not Specified",
    val landmark: String = "",
    val photoUri: String? = null,
    val severity: String = "Medium", // High, Medium, Low
    val status: String = "Local Draft", // Local Draft, Submitted, In Progress, Resolved
    val timestamp: String,
    val isSynced: Boolean = false,
    val aiSuggestedAction: String = "Submit draft to local municipality ward officer."
)
