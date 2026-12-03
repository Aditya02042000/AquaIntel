package com.example.aquaintel.data.remote

import android.content.Context
import com.example.aquaintel.BuildConfig
import com.example.aquaintel.data.model.ChatMessage
import com.example.aquaintel.data.model.User
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class AnalysisResult(
    val updatedUser: User,
    val suggestions: String
)

object GeminiUtils {

    private fun getModel(): GenerativeModel {
        val apiKey = BuildConfig.GEMINI_API_KEY
        return GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = apiKey
        )
    }

    suspend fun analyzeReport(context: Context, reportText: String): AnalysisResult? = withContext(Dispatchers.IO) {
        if (BuildConfig.GEMINI_API_KEY.isBlank()) {
            return@withContext null
        }
        val model = getModel()
        val systemPrompt = """
            You are AquaIntel AI, a professional medical report analyzer. 
            Analyze the following medical report text and extract health metrics.
            Also, provide personalized health suggestions (nutrition, diet, exercise) in Hinglish (a mix of Hindi and English) based on the findings and age.
            
            Return the data in a valid JSON format that matches the following structure exactly:
            {
                "heartRate": "value",
                "bloodPressure": "systolic/diastolic",
                "oxygenLevel": "percentage",
                "sleepHours": "value",
                "healthScore": 1-100,
                "age": "value",
                "weight": "value",
                "height": "value",
                "suggestions": "Detailed advice in Hinglish about diet, exercise, and next steps."
            }
            If a metric value is not found, use "0" or "0/0" for bloodPressure.
            
            Report Text:
            $reportText
        """.trimIndent()

        try {
            val response = model.generateContent(systemPrompt)
            val rawText = response.text?.trim() ?: return@withContext null
            val jsonText = rawText
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val jsonObj = runCatching { JSONObject(jsonText) }.getOrNull()
            val heartRate = jsonObj?.optString("heartRate")?.ifBlank { "0" } ?: extractValue(jsonText, "heartRate")
            val bp = jsonObj?.optString("bloodPressure")?.ifBlank { "0/0" } ?: extractValue(jsonText, "bloodPressure")
            val oxygen = jsonObj?.optString("oxygenLevel")?.ifBlank { "0" } ?: extractValue(jsonText, "oxygenLevel")
            val sleep = jsonObj?.optString("sleepHours")?.ifBlank { "0" } ?: extractValue(jsonText, "sleepHours")
            val score = jsonObj?.optInt("healthScore", 50) ?: extractValue(jsonText, "healthScore").toIntOrNull() ?: 50
            val age = jsonObj?.optString("age")?.ifBlank { "0" } ?: extractValue(jsonText, "age")
            val weight = jsonObj?.optString("weight")?.ifBlank { "0" } ?: extractValue(jsonText, "weight")
            val height = jsonObj?.optString("height")?.ifBlank { "0" } ?: extractValue(jsonText, "height")
            val suggestions = jsonObj?.optString("suggestions")?.ifBlank { "No suggestions provided." } ?: extractValue(jsonText, "suggestions")

            val user = User(
                heartRate = heartRate,
                bloodPressure = bp,
                oxygenLevel = oxygen,
                sleepHours = sleep,
                healthScore = score.coerceIn(0, 100),
                age = age,
                weight = weight,
                height = height
            )
            return@withContext AnalysisResult(user, suggestions)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        null
    }

    suspend fun getChatResponse(context: Context, history: List<ChatMessage>, userInput: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            return@withContext "Error: API Key is missing. Please add gemini.api.key to your local.properties file."
        }
        val model = GenerativeModel(modelName = "gemini-1.5-flash", apiKey = apiKey)

        val systemContext = "You are AquaIntel AI, a helpful health assistant. You understand Hindi, English, and Hinglish. Always provide helpful health, nutrition, and wellness advice. If the user talks in Hindi or Hinglish, reply in Hinglish to be friendly and clear."

        try {
            val chat = model.startChat(
                history = history.map {
                    content(role = if (it.isUser) "user" else "model") { text(it.text) }
                }
            )
            val response = chat.sendMessage(content {
                text(systemContext)
                text(userInput)
            })
            response.text ?: "I'm sorry, I couldn't process that."
        } catch (e: Exception) {
            val errorMsg = e.localizedMessage ?: ""
            when {
                errorMsg.contains("404") || errorMsg.contains("not found") -> {
                    "Error: The AI model 'gemini-1.5-flash' was not found. Please ensure your API key is valid for this model in Google AI Studio."
                }
                errorMsg.contains("Serialization") || errorMsg.contains("Field 'details'") -> {
                    "Error: Unexpected response format from AI service. Please check your internet or try again later."
                }
                else -> "Error: ${e.localizedMessage ?: "Unknown error occurred"}"
            }
        }
    }

    private fun extractValue(json: String, key: String): String {
        val quotedPattern = "\"$key\":\\s*\"(.*?)\"".toRegex(RegexOption.DOT_MATCHES_ALL)
        val unquotedPattern = "\"$key\":\\s*([^,}]+)".toRegex()

        return quotedPattern.find(json)?.groupValues?.get(1)
            ?: unquotedPattern.find(json)?.groupValues?.get(1)?.trim()
            ?: "0"
    }
}
