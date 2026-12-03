package com.example.aquaintel.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val organization: String = "Independent Researcher",
    val location: String = "Not Specified",
    val joinDate: String = "",
    val isPro: Boolean = true
)

data class WaterSample(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val sourceName: String = "Tap Water",
    val ph: Double = 7.0,
    val turbidity: Double = 1.0,      // in NTU
    val tds: Double = 150.0,           // in ppm or mg/L
    val temperature: Double = 25.0,    // in °C
    val dissolvedOxygen: Double = 6.5, // in mg/L
    val timestamp: Long = System.currentTimeMillis(),
    val dateFormatted: String = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date()),
    val notes: String = "",
    val qualityStatus: String = evaluateQuality(ph, turbidity, tds, dissolvedOxygen)
) {
    companion object {
        fun evaluateQuality(
            ph: Double,
            turbidity: Double,
            tds: Double,
            dissolvedOxygen: Double
        ): String {
            val phSafe = ph in 6.5..8.5
            val turbiditySafe = turbidity <= 5.0
            val tdsSafe = tds <= 500.0
            val doSafe = dissolvedOxygen >= 5.0

            val safeCount = listOf(phSafe, turbiditySafe, tdsSafe, doSafe).count { it }
            return when {
                safeCount == 4 -> "Safe"
                safeCount >= 2 -> "Moderate"
                else -> "Unsafe"
            }
        }
    }
}

data class WaterQualityMetric(
    val title: String,
    val value: String,
    val unit: String,
    val status: String, // "Safe", "Moderate", "Unsafe"
    val description: String,
    val historicalValues: List<Float> = listOf(0.4f, 0.6f, 0.5f, 0.7f, 0.65f, 0.8f, 0.75f)
)

data class ChatMessage(
    val text: String = "",
    val isUser: Boolean = false,
    val time: String = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
)
