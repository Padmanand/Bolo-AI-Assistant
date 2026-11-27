package com.scaler.hackos.bolo.data.model

import kotlin.collections.listOf

sealed class AiIntentResult {
    data class ShopOrderIntent(
        val customerName: String = "Cash Customer",
        val items: List<OrderItem>,
        val paymentMode: String = "CASH",
        val isCredit: Boolean = false,
        val requiresConfirmation: Boolean = true,
        val summaryText: String
    ) : AiIntentResult()

    data class CivicComplaintIntent(
        val category: String,
        val description: String,
        val locationHint: String = "",
        val severity: String = "Medium",
        val summaryText: String,
        val requiresConfirmation: Boolean = true
    ) : AiIntentResult()

    data class LearnQuestionIntent(
        val subject: String,
        val topic: String,
        val explanationText: String,
        val indianExample: String,
        val quiz: List<QuizQuestion> = listOf(),
        val summaryText: String
    ) : AiIntentResult()

    data class GeneralIntent(
        val responseText: String
    ) : AiIntentResult()

    data class UnknownIntent(
        val rawInput: String,
        val responseText: String
    ) : AiIntentResult()
}
