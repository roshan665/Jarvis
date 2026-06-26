package com.example.skills

import com.example.data.database.ChatMessage
import com.example.data.gemini.GeminiService
import com.example.data.repository.JarvisRepository

class CalculatorSkill : Skill {
    override val name: String = "Quantum Computational Matrix"
    override val description: String = "Performs mathematical operations and equations with extreme precision."

    override fun canHandle(input: String): Boolean {
        val lowercase = input.lowercase()
        val mathKeywords = listOf(
            "calculate", "multiply", "divide", "subtract", "add ", "sum of", 
            "product of", "equation", "solve", "math", "+", "-", "*", "/", "^", "sqrt"
        )
        return mathKeywords.any { lowercase.contains(it) }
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
            You are J.A.R.V.I.S.'s Quantum Computational Matrix.
            The user wants you to solve a math problem, calculate an expression, or solve an equation.
            Analyze the mathematical query and break down the calculation steps in an elegant, structured, high-tech format.
            State the final answer with high visibility using Markdown bold.
            Structure:
            1. Query Analysis (e.g., "Parsing expression matrices...")
            2. Mathematical steps / reasoning
            3. Final resolved output
            Maintain J.A.R.V.I.S.'s polite, sophisticated persona.
        """.trimIndent()

        return geminiService.generateText(
            prompt = input,
            systemInstruction = systemInstruction,
            userApiKey = apiKey
        )
    }
}
