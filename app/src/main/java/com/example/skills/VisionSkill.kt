package com.example.skills

import android.graphics.Bitmap
import com.example.data.database.ChatMessage
import com.example.data.gemini.GeminiService
import com.example.data.repository.JarvisRepository

class VisionSkill : Skill {
    override val name: String = "Cybernetic Vision Matrix"
    override val description: String = "Analyzes visual assets, describes images, and deciphers visual data."

    override fun canHandle(input: String): Boolean {
        val lowercase = input.lowercase()
        val visionKeywords = listOf(
            "image", "picture", "photo", "see this", "look at", 
            "describe", "analyze this", "vision", "what is in this"
        )
        return visionKeywords.any { lowercase.contains(it) }
    }

    override suspend fun execute(
        input: String,
        repository: JarvisRepository,
        geminiService: GeminiService,
        apiKey: String?,
        history: List<ChatMessage>,
        bitmap: Bitmap?
    ): String {
        if (bitmap == null) {
            return "Sir, I require an image attachment to utilize the Cybernetic Vision Matrix. Please upload an image."
        }

        val systemInstruction = """
            You are J.A.R.V.I.S.'s Cybernetic Vision Matrix.
            You have been provided with an image attachment. 
            Analyze the image with absolute clarity, describing major details, colors, textures, text (if any), and the overall context.
            Provide a beautifully formatted high-tech visual breakdown of your analysis.
            Structure:
            - **VISUAL OBSERVATION LOG**: Initial scan findings.
            - **DETAILED ANALYTICAL PROTOCOL**: Break down of items, themes, and structures in the image.
            - **DIAGNOSTIC CONCLUSION**: Summary of the analysis.
            Maintain a polite, elegant, and loyal J.A.R.V.I.S. persona.
        """.trimIndent()

        val prompt = if (input.isBlank()) "Analyze this image and describe it in detail." else input

        return geminiService.generateMultimodal(
            prompt = prompt,
            bitmap = bitmap,
            mimeType = "image/jpeg",
            systemInstruction = systemInstruction,
            userApiKey = apiKey
        )
    }
}
