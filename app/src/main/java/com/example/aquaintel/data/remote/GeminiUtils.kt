package com.example.aquaintel.data.remote

import android.content.Context
import com.example.aquaintel.BuildConfig
import com.example.aquaintel.data.model.WaterSample
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class WaterAnalysisResult(
    val sample: WaterSample,
    val summaryText: String,
    val recommendations: String
)

object GeminiUtils {

    private fun getModel(): GenerativeModel {
        val apiKey = BuildConfig.GEMINI_API_KEY
        return GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = apiKey
        )
    }

    suspend fun analyzeWaterReport(context: Context, reportText: String): WaterAnalysisResult? = withContext(Dispatchers.IO) {
        if (BuildConfig.GEMINI_API_KEY.isBlank()) {
            return@withContext null
        }
        val model = getModel()
        val systemPrompt = """
            You are AquaIntel AI, an expert environmental and water quality analysis system.
            Analyze the following water sample or laboratory report text and extract water quality parameters.
            Evaluate them against WHO and IS 10500 drinking water standards.

            Return the data in a valid JSON format matching this exact structure:
            {
                "sourceName": "extracted source name or Tap Water",
                "ph": 7.0,
                "turbidity": 1.0,
                "tds": 150.0,
                "temperature": 25.0,
                "dissolvedOxygen": 6.5,
                "summaryText": "Brief overview of sample quality.",
                "recommendations": "Actionable water treatment/purification recommendations."
            }
            Use realistic default numeric values if a specific parameter is not present in the text.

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
            val sourceName = jsonObj?.optString("sourceName")?.ifBlank { "Analyzed Sample" } ?: "Analyzed Sample"
            val ph = jsonObj?.optDouble("ph", 7.2) ?: 7.2
            val turbidity = jsonObj?.optDouble("turbidity", 1.5) ?: 1.5
            val tds = jsonObj?.optDouble("tds", 200.0) ?: 200.0
            val temp = jsonObj?.optDouble("temperature", 24.0) ?: 24.0
            val doLevel = jsonObj?.optDouble("dissolvedOxygen", 6.8) ?: 6.8
            val summaryText = jsonObj?.optString("summaryText")?.ifBlank { "Sample parameters analyzed successfully." } ?: "Sample parameters analyzed."
            val recommendations = jsonObj?.optString("recommendations")?.ifBlank { "Boiling or reverse osmosis (RO) filtration recommended if TDS exceeds 500 ppm." } ?: "Boiling or standard filtration recommended."

            val sample = WaterSample(
                sourceName = sourceName,
                ph = ph,
                turbidity = turbidity,
                tds = tds,
                temperature = temp,
                dissolvedOxygen = doLevel,
                notes = summaryText
            )

            return@withContext WaterAnalysisResult(sample, summaryText, recommendations)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        null
    }
}
