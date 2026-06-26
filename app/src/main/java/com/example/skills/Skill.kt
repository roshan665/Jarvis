package com.example.skills

import android.graphics.Bitmap
import com.example.data.database.ChatMessage
import com.example.data.gemini.GeminiService
import com.example.data.repository.JarvisRepository

interface Skill {
    val name: String
    val description: String
    
    fun canHandle(input: String): Boolean
    
    suspend fun execute(
        input: String,
        repository: JarvisRepository,
        geminiService: GeminiService,
        apiKey: String?,
        history: List<ChatMessage>,
        bitmap: Bitmap? = null
    ): String
}
