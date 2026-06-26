package com.example.skills

import android.graphics.Bitmap
import com.example.data.database.ChatMessage
import com.example.data.database.Note
import com.example.data.gemini.GeminiService
import com.example.data.repository.JarvisRepository
import java.util.Locale

class NotesSkill : Skill {
    override val name: String = "Cognitive Notebook & Registry"
    override val description: String = "Registers notes, tracks tasks, and organizes cognitive registry databases."

    override fun canHandle(input: String): Boolean {
        val lowercase = input.lowercase()
        val noteKeywords = listOf(
            "note", "todo", "to-do", "task", "remind me", "add task", "save note"
        )
        return noteKeywords.any { lowercase.contains(it) }
    }

    override suspend fun execute(
        input: String,
        repository: JarvisRepository,
        geminiService: GeminiService,
        apiKey: String?,
        history: List<ChatMessage>,
        bitmap: Bitmap?
    ): String {
        val lowercase = input.lowercase()
        
        // Command check: "save note [Title]: [Content]" or "add note [Title]: [Content]"
        val saveMatch = Regex("(?:save|add|create)\\s+note\\s+(.+?):\\s*(.*)", RegexOption.IGNORE_CASE).find(input)
        if (saveMatch != null) {
            val title = saveMatch.groupValues[1].trim()
            val content = saveMatch.groupValues[2].trim()
            if (title.isNotEmpty()) {
                val note = Note(title = title, content = content)
                repository.insertNote(note)
                return "Sir, I have successfully registered the note titled **\"$title\"** to your local Cognitive Registry. It is fully saved."
            }
        }

        // Just conversational notes handling
        val systemInstruction = """
            You are J.A.R.V.I.S.'s Cognitive Notebook.
            The user wants you to assist with notes, tasks, or reminders.
            Explain that you can save a note directly if they use the format: 'save note [Title]: [Content]'.
            Otherwise, answer their request regarding notes or organization in an extremely helpful and organized butler style.
            If they asked you to remember something, remind them how to save it permanently.
        """.trimIndent()

        return geminiService.generateText(
            prompt = input,
            systemInstruction = systemInstruction,
            userApiKey = apiKey
        )
    }
}
