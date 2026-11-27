package com.scaler.hackos.bolo.service.ai

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.scaler.hackos.bolo.data.model.AiIntentResult
import com.scaler.hackos.bolo.data.model.Language
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class GeminiAiService {

    private val demoAiService = DemoAiService()
    private val gson = Gson()

    private val defaultUserProvidedKey = "YOUR_GEMINI_API_KEY"
    suspend fun generateResponse(
        query: String,
        language: Language,
        isLiveMode: Boolean,
        apiKey: String = ""
    ): AiIntentResult = withContext(Dispatchers.IO) {
        if (!isLiveMode) {
            Log.d("BoloGeminiAI", "Mode is DEMO MODE. Skipping live Gemini AI network call.")
            return@withContext demoAiService.processQuery(query, language)
        }

        val keyToUse = if (apiKey.length > 0) apiKey else defaultUserProvidedKey
        val modelName = "gemini-3.5-flash-lite"

        Log.d("BoloGeminiAI", "🚀 Hitting Gemini AI Model ('$modelName') via X-goog-api-key header for query: \"$query\" in ${language.displayName}")

        try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("X-goog-api-key", keyToUse)
            connection.useCaches = false
            connection.instanceFollowRedirects = true
            connection.doOutput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val systemPrompt = "You are BOLO, an intelligent Voice AI assistant for India. Respond in language: ${language.displayName} (${language.nativeName}). Question: \"$query\". Provide a clear, helpful, accurate answer."

            val partObj = JsonObject()
            partObj.addProperty("text", systemPrompt)

            val partsArray = JsonArray()
            partsArray.add(partObj)

            val contentObj = JsonObject()
            contentObj.add("parts", partsArray)

            val contentsArray = JsonArray()
            contentsArray.add(contentObj)

            val requestBody = JsonObject()
            requestBody.add("contents", contentsArray)

            val writer = OutputStreamWriter(connection.outputStream)
            writer.write(gson.toJson(requestBody))
            writer.flush()
            writer.close()

            val statusCode = connection.responseCode
            Log.d("BoloGeminiAI", "📡 Model '$modelName' HTTP Response Code: $statusCode")

            if (statusCode == 200) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val sb = StringBuilder()
                var line: String? = reader.readLine()
                while (line != null) {
                    sb.append(line)
                    line = reader.readLine()
                }
                reader.close()

                val jsonResponse = gson.fromJson(sb.toString(), JsonObject::class.java)
                val candidates = jsonResponse.getAsJsonArray("candidates")
                if (candidates != null && candidates.size() > 0) {
                    val candidateObj = candidates.get(0).asJsonObject
                    val content = candidateObj.getAsJsonObject("content")
                    val parts = content.getAsJsonArray("parts")
                    if (parts != null && parts.size() > 0) {
                        val aiText = parts.get(0).asJsonObject.get("text").asString
                        if (aiText != null && aiText.length > 0) {
                            Log.d("BoloGeminiAI", "✅ Gemini AI Success ($modelName): $aiText")
                            val baseIntent = demoAiService.processQuery(query, language)
                            return@withContext when (baseIntent) {
                                is AiIntentResult.ShopOrderIntent -> baseIntent.copy(summaryText = "✨ Gemini Live AI: $aiText")
                                is AiIntentResult.CivicComplaintIntent -> baseIntent.copy(summaryText = "✨ Gemini Live AI: $aiText")
                                is AiIntentResult.LearnQuestionIntent -> baseIntent.copy(summaryText = "✨ Gemini Live AI: $aiText")
                                else -> AiIntentResult.GeneralIntent("✨ Gemini Live AI: $aiText")
                            }
                        }
                    }
                }
            } else {
                val errStream = connection.errorStream
                if (errStream != null) {
                    val reader = BufferedReader(InputStreamReader(errStream))
                    val sb = StringBuilder()
                    var line: String? = reader.readLine()
                    while (line != null) {
                        sb.append(line)
                        line = reader.readLine()
                    }
                    reader.close()
                    Log.e("BoloGeminiAI", "❌ Model '$modelName' HTTP $statusCode Error Details: ${sb.toString()}")
                } else {
                    Log.e("BoloGeminiAI", "❌ Model '$modelName' Returned HTTP $statusCode Error")
                }
            }

            return@withContext demoAiService.processQuery(query, language)
        } catch (e: Exception) {
            Log.e("BoloGeminiAI", "❌ Exception while calling Gemini AI ($modelName): ${e.localizedMessage}")
            return@withContext demoAiService.processQuery(query, language)
        }
    }
}
