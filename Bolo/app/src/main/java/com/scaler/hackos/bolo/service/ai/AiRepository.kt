package com.scaler.hackos.bolo.service.ai

import com.scaler.hackos.bolo.data.model.AiIntentResult
import com.scaler.hackos.bolo.data.model.Language

class AiRepository {
    private val geminiAiService = GeminiAiService()

    suspend fun processUserSpeech(
        speechText: String,
        language: Language,
        isLiveMode: Boolean,
        apiKey: String
    ): AiIntentResult {
        return geminiAiService.generateResponse(speechText, language, isLiveMode, apiKey)
    }
}
