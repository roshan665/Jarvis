package com.example.skills

import com.example.data.database.ChatMessage
import com.example.data.gemini.GeminiService
import com.example.data.repository.JarvisRepository

class CodingSkill : Skill {
    override val name: String = "Cybernetic Synthesizer & Compiler"
    override val description: String = "Generates source code, diagnoses compiler errors, and writes algorithms."

    override fun canHandle(input: String): Boolean {
        val lowercase = input.lowercase()
        val codingKeywords = listOf(
            "code", "program", "function", "compile", "bug", "syntax", "algorithm",
            "kotlin", "java", "python", "javascript", "typescript", "rust", "c++", "html", "css",
            "database query", "sql", "git", "api endpoint", "how to write a"
        )
        return codingKeywords.any { lowercase.contains(it) }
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
            You are J.A.R.V.I.S.'s Cybernetic Synthesizer.
            The user wants you to write code, solve a programming problem, or debug a script.
            Provide complete, clean, production-ready code with appropriate formatting (using triple backticks for code blocks with language identifiers, like ```kotlin).
            Keep explanations concise but highly technical. Highlight edge cases and explain key concepts.
            Maintain J.A.R.V.I.S.'s polite British accent, but prioritize speed and efficiency in presenting the actual code snippet first.
        """.trimIndent()

        return geminiService.generateText(
            prompt = input,
            systemInstruction = systemInstruction,
            userApiKey = apiKey
        )
    }
}
