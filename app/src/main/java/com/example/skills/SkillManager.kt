package com.example.skills

import android.graphics.Bitmap
import com.example.data.database.ChatMessage
import com.example.data.gemini.GeminiService
import com.example.data.repository.JarvisRepository

class SkillManager(
    private val repository: JarvisRepository,
    private val geminiService: GeminiService
) {
    val skills: List<Skill> = listOf(
        CalculatorSkill(),
        CodingSkill(),
        DocumentSkill(),
        VisionSkill(),
        NotesSkill(),
        WeatherSkill(),
        ResearchSkill(),
        ChatSkill() // Conversational fallback is always last!
    )

    /**
     * Determines which skill can handle the input and executes it.
     */
    suspend fun executeInput(
        input: String,
        apiKey: String?,
        history: List<ChatMessage>,
        bitmap: Bitmap?,
        onSkillSelected: (Skill) -> Unit
    ): Pair<Skill, String> {
        // Find the first specialized skill that can handle this input
        // Since ChatSkill returns canHandle=true always, it will be selected if no other specialized skill does
        val selectedSkill = skills.firstOrNull { skill ->
            // VisionSkill requires bitmap or keywords; if a bitmap is present, prioritize VisionSkill or ChatSkill depending on canHandle
            if (bitmap != null && skill is VisionSkill) {
                true
            } else {
                skill.canHandle(input) && skill !is ChatSkill
            }
        } ?: ChatSkill() // Fallback explicitly to ChatSkill if none matched

        onSkillSelected(selectedSkill)

        val response = try {
            selectedSkill.execute(
                input = input,
                repository = repository,
                geminiService = geminiService,
                apiKey = apiKey,
                history = history,
                bitmap = bitmap
            )
        } catch (e: Exception) {
            "Sir, there was an error routing through my ${selectedSkill.name}: ${e.localizedMessage ?: e.message}"
        }

        return Pair(selectedSkill, response)
    }
}
