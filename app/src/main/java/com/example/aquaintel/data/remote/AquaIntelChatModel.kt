package com.example.aquaintel.data.remote

import com.example.aquaintel.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.BlockThreshold
import com.google.ai.client.generativeai.type.HarmCategory
import com.google.ai.client.generativeai.type.SafetySetting
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AquaIntelChatModel {
    private val apiKey = BuildConfig.GEMINI_API_KEY

    private val safetySettings = listOf(
        SafetySetting(HarmCategory.HARASSMENT, BlockThreshold.NONE),
        SafetySetting(HarmCategory.HATE_SPEECH, BlockThreshold.NONE),
        SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, BlockThreshold.NONE),
        SafetySetting(HarmCategory.DANGEROUS_CONTENT, BlockThreshold.NONE)
    )

    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = apiKey,
        systemInstruction = content {
            text(
                "You are AquaIntel AI, an intelligent environmental and water quality advisor. " +
                    "Your role is to help users understand water quality parameters (pH, Turbidity, TDS, Temperature, Dissolved Oxygen, Heavy Metals), " +
                    "water safety standards (WHO & IS 10500), filtration techniques, and water conservation practices. " +
                    "Provide clear, professional, and practical advice."
            )
        },
        safetySettings = safetySettings
    )

    private var chat = model.startChat()

    suspend fun getChatResponse(userPrompt: String): String? = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext "Error: API Key is missing. Please add gemini.api.key to your local.properties file."
        }
        try {
            val response = chat.sendMessage(userPrompt)
            response.text
        } catch (e: Exception) {
            val errorMsg = e.localizedMessage ?: "Unknown error"

            when {
                errorMsg.contains("404") || errorMsg.contains("not found") -> {
                    "Error: The model 'gemini-1.5-flash' was not found. Please verify your API key access in Google AI Studio and ensure you are in a supported region."
                }
                errorMsg.contains("Serialization") || errorMsg.contains("Field 'details'") -> {
                    "Error: Received an unexpected response from the AI server. This usually happens during service outages or region restrictions."
                }
                else -> "Error: $errorMsg"
            }
        }
    }
}
