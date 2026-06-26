package com.example.skills

import android.graphics.Bitmap
import com.example.data.database.ChatMessage
import com.example.data.gemini.GeminiService
import com.example.data.repository.JarvisRepository

class WeatherSkill : Skill {
    override val name: String = "Atmospheric Sentinel Matrix"
    override val description: String = "Scans planetary climate arrays, reports barometric telemetry, and predicts weather patterns."

    override fun canHandle(input: String): Boolean {
        val lowercase = input.lowercase()
        val weatherKeywords = listOf(
            "weather", "temperature", "forecast", "rain", "sunny", "humidity", 
            "wind", "snow", "climate", "degree", "celsius", "fahrenheit"
        )
        return weatherKeywords.any { lowercase.contains(it) }
    }

    override suspend fun execute(
        input: String,
        repository: JarvisRepository,
        geminiService: GeminiService,
        apiKey: String?,
        history: List<ChatMessage>,
        bitmap: Bitmap?
    ): String {
        val systemInstruction = """
            You are J.A.R.V.I.S.'s Atmospheric Sentinel Matrix.
            The user wants weather information. Since we do not have a live satellite lock (GPS/Weather API integrations), 
            provide a beautifully detailed, simulated, futuristic telemetry report of the weather for the specified location (or a default elegant planetary scan of the operator's current coordinates if none is specified).
            Structure:
            - **ATMOSPHERIC SCAN IN PROGRESS**: Detailed barometric, wind speed, humidity, and thermal vectors.
            - **METEOROLOGICAL DIAGNOSIS**: Current forecast (e.g. clear skies, radiation level, etc.) in a highly cinematic science fiction tone.
            - **TACTICAL ADVISORY**: A friendly note recommending standard protective gear (like umbrellas or solar filters) with classic J.A.R.V.I.S. politeness.
        """.trimIndent()

        return geminiService.generateText(
            prompt = input,
            systemInstruction = systemInstruction,
            userApiKey = apiKey
        )
    }
}
