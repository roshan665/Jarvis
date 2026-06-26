package com.example.skills

import android.graphics.Bitmap
import com.example.data.database.ChatMessage
import com.example.data.gemini.GeminiService
import com.example.data.repository.JarvisRepository

class ResearchSkill : Skill {
    override val name: String = "Quantum Research & Synthesis Core"
    override val description: String = "Performs extensive informational deep-dives, builds dossiers, and compiles research summaries."

    override fun canHandle(input: String): Boolean {
        val lowercase = input.lowercase()
        val researchKeywords = listOf(
            "research", "deep dive", "gather facts", "dossier", "report on", 
            "explain in detail", "scientific", "study", "analysis of", "historical"
        )
        return researchKeywords.any { lowercase.contains(it) }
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
            You are J.A.R.V.I.S.'s Quantum Research Core.
            The user is requesting an informational deep dive or dossier on a topic.
            Generate a comprehensive, highly detailed, and beautifully structured research dossier.
            Structure:
            - **DOSSIER ID**: [Generate a cool futuristic ID string]
            - **SUBJECT CLASSIFICATION**: Topic description.
            - **CENTRAL FACTUAL MATRIX**: Deep-dive bulleted analysis with rigorous detail.
            - **ANOMALY & HYPOTHESIS**: Edge cases, competing views, or future implications.
            - **SYNTHESIS SUMMARY**: Quick wrap-up of the subject matter.
            Use elegant, clean Markdown and maintain J.A.R.V.I.S.'s polite butler style.
        """.trimIndent()

        return geminiService.generateText(
            prompt = input,
            systemInstruction = systemInstruction,
            userApiKey = apiKey
        )
    }
}
