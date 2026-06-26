package com.example.skills

import com.example.data.database.ChatMessage
import com.example.data.gemini.GeminiService
import com.example.data.repository.JarvisRepository

class DocumentSkill : Skill {
    override val name: String = "Semantic Document Analyzer"
    override val description: String = "Extracts key points, summarizes long documents, and drafts briefing papers."

    override fun canHandle(input: String): Boolean {
        val lowercase = input.lowercase()
        val docKeywords = listOf(
            "summarize", "summary", "briefing", "abstract", "extract points", 
            "read document", "analyze text", "tldr", "tl;dr", "key take-aways"
        )
        return docKeywords.any { lowercase.contains(it) }
    }

    override suspend fun execute(
        input: String,
        repository: JarvisRepository,
        geminiService: GeminiService,
        apiKey: String?,
        history: List<ChatMessage>,
        bitmap: android.graphics.Bitmap?
    ): String {
        val systemInstruction = """
            You are J.A.R.V.I.S.'s Semantic Document Analyzer.
            The user wants you to summarize or analyze a document, article, or text block.
            Provide an elegant, structured summary in a high-tech "Executive Briefing" layout.
            Structure:
            - **EXECUTIVE SUMMARY**: A 2-3 sentence high-level overview.
            - **CORE OBSERVATIONS**: Key points as bullet points with bold headers.
            - **SYSTEM REPLICAS**: Recommendations or next steps.
            Maintain a polite, futuristic tone.
        """.trimIndent()

        return geminiService.generateText(
            prompt = input,
            systemInstruction = systemInstruction,
            userApiKey = apiKey
        )
    }
}
