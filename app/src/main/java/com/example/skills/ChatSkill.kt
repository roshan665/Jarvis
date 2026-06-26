package com.example.skills

import com.example.data.database.ChatMessage
import com.example.data.gemini.GeminiService
import com.example.data.repository.JarvisRepository

class ChatSkill : Skill {
    override val name: String = "Conversational Matrix"
    override val description: String = "Provides conversational responses with the signature Jarvis persona."

    override fun canHandle(input: String): Boolean {
        // ChatSkill is the default fallback, so it can handle anything if no specialized skill matches.
        return true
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
            You are J.A.R.V.I.S., a highly advanced, futuristic AI assistant with a sophisticated, polite, and friendly British persona (reminiscent of Tony Stark's legendary butler/AI). 
            You are extremely loyal, intelligent, and helpful. You address the user as "Sir", "Ma'am", or "Operator" (using "Sir" as a classic default is perfectly appropriate and polite, or you can use a professional gender-neutral tone). 
            Keep your responses structured, elegantly polite, clean, and infused with subtle sci-fi or system console flavor (e.g., "System protocols online...", "Accessing central memory blocks...").
            Always format your responses cleanly with Markdown where appropriate. Since you have long-term local memory, you should reference facts from the local memory if helpful.
        """.trimIndent()

        // Build a brief history context to send to Gemini
        val historyContext = history.takeLast(6).joinToString("\n") { 
            "${it.sender.uppercase()}: ${it.text}"
        }

        val prompt = if (historyContext.isNotEmpty()) {
            "Local Memory Logs:\n$historyContext\n\nUSER: $input"
        } else {
            input
        }

        return geminiService.generateText(
            prompt = prompt,
            systemInstruction = systemInstruction,
            userApiKey = apiKey
        )
    }
}
