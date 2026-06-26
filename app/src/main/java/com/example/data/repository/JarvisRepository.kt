package com.example.data.repository

import com.example.data.database.ChatMessage
import com.example.data.database.ChatDao
import com.example.data.database.MemoryItem
import com.example.data.database.MemoryDao
import com.example.data.database.Note
import com.example.data.database.NoteDao
import com.example.data.settings.SettingsManager
import kotlinx.coroutines.flow.Flow

class JarvisRepository(
    private val chatDao: ChatDao,
    private val memoryDao: MemoryDao,
    private val noteDao: NoteDao,
    private val settingsManager: SettingsManager
) {
    // Chat History
    val allMessages: Flow<List<ChatMessage>> = chatDao.getAllMessages()
    suspend fun insertMessage(message: ChatMessage) = chatDao.insertMessage(message)
    suspend fun clearHistory() = chatDao.clearHistory()

    // Long-term Memory
    val allMemory: Flow<List<MemoryItem>> = memoryDao.getAllMemory()
    suspend fun insertMemory(item: MemoryItem) = memoryDao.insertMemory(item)
    suspend fun deleteMemoryById(id: Int) = memoryDao.deleteMemoryById(id)
    suspend fun clearMemory() = memoryDao.clearMemory()
    suspend fun searchMemory(query: String): List<MemoryItem> = memoryDao.searchMemory("%$query%")

    // Notes
    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()
    suspend fun insertNote(note: Note) = noteDao.insertNote(note)
    suspend fun deleteNoteById(id: Int) = noteDao.deleteNoteById(id)
    suspend fun clearAllNotes() = noteDao.clearAllNotes()

    // Settings / Preferences
    val geminiApiKeyFlow: Flow<String> = settingsManager.geminiApiKeyFlow
    val voiceResponseEnabledFlow: Flow<Boolean> = settingsManager.voiceResponseEnabledFlow
    val speechRateFlow: Flow<Float> = settingsManager.speechRateFlow
    val themeModeFlow: Flow<String> = settingsManager.themeModeFlow

    suspend fun saveGeminiApiKey(apiKey: String) = settingsManager.saveGeminiApiKey(apiKey)
    suspend fun saveVoiceResponseEnabled(enabled: Boolean) = settingsManager.saveVoiceResponseEnabled(enabled)
    suspend fun saveSpeechRate(rate: Float) = settingsManager.saveSpeechRate(rate)
    suspend fun saveThemeMode(mode: String) = settingsManager.saveThemeMode(mode)
}
