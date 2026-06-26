package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import java.util.Locale
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.ChatMessage
import com.example.data.database.MemoryItem
import com.example.data.database.Note
import com.example.data.gemini.GeminiService
import com.example.data.repository.JarvisRepository
import com.example.data.settings.SettingsManager
import com.example.skills.Skill
import com.example.skills.SkillManager
import com.example.voice.VoiceManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class JarvisViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: JarvisRepository
    private val geminiService: GeminiService
    private val skillManager: SkillManager
    private var voiceManager: VoiceManager? = null

    // UI Interactive States
    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isThinking = MutableStateFlow(false)
    val isThinking: StateFlow<Boolean> = _isThinking.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _activeSkill = MutableStateFlow<Skill?>(null)
    val activeSkill: StateFlow<Skill?> = _activeSkill.asStateFlow()

    // Attachments
    private val _selectedBitmap = MutableStateFlow<Bitmap?>(null)
    val selectedBitmap: StateFlow<Bitmap?> = _selectedBitmap.asStateFlow()

    private val _selectedFileText = MutableStateFlow<String?>(null)
    val selectedFileText: StateFlow<String?> = _selectedFileText.asStateFlow()

    private val _selectedFileName = MutableStateFlow<String?>(null)
    val selectedFileName: StateFlow<String?> = _selectedFileName.asStateFlow()

    // Data Flows from Repository
    val messages: StateFlow<List<ChatMessage>>
    val memories: StateFlow<List<MemoryItem>>
    val notes: StateFlow<List<Note>>

    val apiKey: StateFlow<String>
    val voiceResponseEnabled: StateFlow<Boolean>
    val speechRate: StateFlow<Float>
    val themeMode: StateFlow<String>

    init {
        val database = AppDatabase.getDatabase(application)
        val settingsManager = SettingsManager(application)
        repository = JarvisRepository(
            chatDao = database.chatDao(),
            memoryDao = database.memoryDao(),
            noteDao = database.noteDao(),
            settingsManager = settingsManager
        )

        geminiService = GeminiService()
        skillManager = SkillManager(repository, geminiService)

        // Bind StateFlows from database
        messages = repository.allMessages.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        memories = repository.allMemory.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        notes = repository.allNotes.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Bind StateFlows from settings
        apiKey = repository.geminiApiKeyFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ""
        )

        voiceResponseEnabled = repository.voiceResponseEnabledFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

        speechRate = repository.speechRateFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 1.0f
        )

        themeMode = repository.themeModeFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "dark"
        )
    }

    fun initVoiceManager(voiceManager: VoiceManager) {
        this.voiceManager = voiceManager
    }

    fun setListeningState(listening: Boolean) {
        _isListening.value = listening
        if (listening) {
            stopSpeaking()
        }
    }

    fun selectBitmap(bitmap: Bitmap?) {
        _selectedBitmap.value = bitmap
    }

    fun selectFile(fileName: String?, fileText: String?) {
        _selectedFileName.value = fileName
        _selectedFileText.value = fileText
    }

    /**
     * Sends a user prompt, routes through the skill system, gets a response, saves both in DB, and speaks.
     */
    fun sendMessage(promptText: String) {
        val textToSend = promptText.trim()
        if (textToSend.isEmpty() && _selectedBitmap.value == null) return

        viewModelScope.launch {
            // Save User Message
            val imageAttachment = if (_selectedBitmap.value != null) "selected_image.jpg" else null
            val textAttachment = _selectedFileName.value
            val attachmentType = when {
                imageAttachment != null -> "image"
                textAttachment != null -> "text"
                else -> null
            }
            val attachmentPath = imageAttachment ?: textAttachment

            val userMsg = ChatMessage(
                text = textToSend,
                sender = "user",
                attachmentPath = attachmentPath,
                attachmentType = attachmentType
            )
            repository.insertMessage(userMsg)

            // Intercept system commands (Open Apps, Call)
            val commandResponse = handleAppCommands(textToSend)
            if (commandResponse != null) {
                val jarvisMsg = ChatMessage(
                    text = commandResponse,
                    sender = "jarvis",
                    skillUsed = "System"
                )
                repository.insertMessage(jarvisMsg)

                // Clear selected attachments
                _selectedBitmap.value = null
                _selectedFileName.value = null
                _selectedFileText.value = null

                // Voice Feedback
                if (voiceResponseEnabled.value) {
                    _isSpeaking.value = true
                    voiceManager?.speak(commandResponse, speechRate.value)
                }
                return@launch
            }

            // Setup active states
            _isThinking.value = true
            stopSpeaking()

            // Dynamic Context Injection for Long-term Memory
            val memoryList = memories.value
            val memoryContext = if (memoryList.isNotEmpty()) {
                "Long-Term Memory Key-Values:\n" + memoryList.take(15).joinToString("\n") { 
                    "- ${it.key}: ${it.value}" 
                } + "\n\n"
            } else ""

            val finalPrompt = if (textAttachment != null && _selectedFileText.value != null) {
                "$memoryContext[File context: $textAttachment]\n${_selectedFileText.value}\n\nUser request: $textToSend"
            } else {
                "$memoryContext$textToSend"
            }

            // Execute Skill coordinator
            val currentApiKey = apiKey.value.ifBlank { null }
            val (selectedSkill, responseText) = skillManager.executeInput(
                input = finalPrompt,
                apiKey = currentApiKey,
                history = messages.value,
                bitmap = _selectedBitmap.value,
                onSkillSelected = { skill ->
                    _activeSkill.value = skill
                }
            )

            // Auto-Learning Cognitive Registry (Memory)
            detectAndSaveMemory(textToSend)

            // Save Jarvis Response
            val jarvisMsg = ChatMessage(
                text = responseText,
                sender = "jarvis",
                skillUsed = selectedSkill.name
            )
            repository.insertMessage(jarvisMsg)

            // Clear selected attachments after dispatch
            _selectedBitmap.value = null
            _selectedFileName.value = null
            _selectedFileText.value = null

            _isThinking.value = false

            // Voice Feedback
            if (voiceResponseEnabled.value) {
                _isSpeaking.value = true
                voiceManager?.speak(responseText, speechRate.value)
            }
        }
    }

    /**
     * Automatic Learning Module.
     * Captures statements like "remember that my cat's name is Loki" or "I am an android developer"
     * and persists them in local database long-term memory.
     */
    private suspend fun detectAndSaveMemory(userInput: String) {
        val lowercase = userInput.lowercase()
        
        // Pattern 1: "remember that X is Y" or "remember that X"
        val rememberPrefix = "remember that "
        if (lowercase.contains(rememberPrefix)) {
            val fact = userInput.substring(lowercase.indexOf(rememberPrefix) + rememberPrefix.length).trim()
            if (fact.isNotEmpty()) {
                val parts = fact.split(" is ", " are ", "=", limit = 2)
                val key = if (parts.size == 2) parts[0].trim() else "fact_${System.currentTimeMillis()}"
                val value = if (parts.size == 2) parts[1].trim() else fact
                repository.insertMemory(MemoryItem(key = key, value = value, category = "user_pref"))
                return
            }
        }

        // Pattern 2: "my [something] is [value]"
        val myIsRegex = Regex("my\\s+([a-zA-Z0-9_\\s]+)\\s+is\\s+([a-zA-Z0-9_\\s\\.\\!]+)", RegexOption.IGNORE_CASE)
        val myMatch = myIsRegex.find(userInput)
        if (myMatch != null) {
            val key = myMatch.groupValues[1].trim()
            val value = myMatch.groupValues[2].trim()
            repository.insertMemory(MemoryItem(key = "my_$key", value = value, category = "user_pref"))
        }
    }

    fun stopSpeaking() {
        _isSpeaking.value = false
        voiceManager?.stop()
    }

    // Notes management
    fun saveNote(title: String, content: String) {
        viewModelScope.launch {
            repository.insertNote(Note(title = title, content = content))
        }
    }

    fun deleteNote(noteId: Int) {
        viewModelScope.launch {
            repository.deleteNoteById(noteId)
        }
    }

    fun clearAllNotes() {
        viewModelScope.launch {
            repository.clearAllNotes()
        }
    }

    // Memory management
    fun addManualMemory(key: String, value: String, category: String) {
        viewModelScope.launch {
            repository.insertMemory(MemoryItem(key = key, value = value, category = category))
        }
    }

    fun deleteMemory(memoryId: Int) {
        viewModelScope.launch {
            repository.deleteMemoryById(memoryId)
        }
    }

    fun clearMemory() {
        viewModelScope.launch {
            repository.clearMemory()
        }
    }

    // Settings adjustments
    fun updateApiKey(newKey: String) {
        viewModelScope.launch {
            repository.saveGeminiApiKey(newKey)
        }
    }

    fun updateVoiceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.saveVoiceResponseEnabled(enabled)
        }
    }

    fun updateSpeechRate(rate: Float) {
        viewModelScope.launch {
            repository.saveSpeechRate(rate)
        }
    }

    fun updateThemeMode(mode: String) {
        viewModelScope.launch {
            repository.saveThemeMode(mode)
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun exportChatHistory(): String {
        return messages.value.joinToString("\n\n") { msg ->
            val senderLabel = if (msg.sender == "user") "OPERATOR" else "J.A.R.V.I.S."
            "[$senderLabel - ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(msg.timestamp))}]\n${msg.text}"
        }
    }

    private fun handleAppCommands(userInput: String): String? {
        val context = getApplication<Application>()
        val lowercase = userInput.lowercase(Locale.ROOT).trim()

        // Helper to start activity safely
        fun startActivitySafely(intent: Intent): Boolean {
            return try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } catch (e: Exception) {
                false
            }
        }

        // --- 1. CALL / DIAL COMMANDS ---
        if (lowercase.contains("call ") || lowercase.contains("dial ")) {
            val isCall = lowercase.contains("call ")
            val keyword = if (isCall) "call " else "dial "
            val index = lowercase.indexOf(keyword)
            var target = userInput.substring(index + keyword.length).trim()
            
            // Strip common filler words like "to " or "a "
            if (target.lowercase(Locale.ROOT).startsWith("to ")) {
                target = target.substring(3).trim()
            } else if (target.lowercase(Locale.ROOT).startsWith("a ")) {
                target = target.substring(2).trim()
            }
            
            if (target.isNotEmpty()) {
                // Check if it's a numeric phone number
                val isNumber = target.all { it.isDigit() || it == '-' || it == ' ' || it == '+' || it == '(' || it == ')' }
                if (isNumber) {
                    val cleanNumber = target.replace(Regex("[^0-9+]"), "")
                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNumber"))
                    if (startActivitySafely(dialIntent)) {
                        return "Initiating call to $target, Sir."
                    }
                } else {
                    // Look up person's name in memories!
                    val memoryList = memories.value
                    val matchedMemory = memoryList.firstOrNull { memory ->
                        val key = memory.key.lowercase(Locale.ROOT)
                        key.contains(target.lowercase(Locale.ROOT)) || target.lowercase(Locale.ROOT).contains(key)
                    }

                    if (matchedMemory != null) {
                        val potentialNumber = matchedMemory.value.replace(Regex("[^0-9+]"), "")
                        if (potentialNumber.isNotEmpty() && potentialNumber.length >= 3) {
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$potentialNumber"))
                            if (startActivitySafely(dialIntent)) {
                                val readableName = matchedMemory.key
                                    .replace("my_", "")
                                    .replace("_", " ")
                                    .split(" ")
                                    .joinToString(" ") { word ->
                                        word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                                    }
                                return "Calling $readableName, Sir."
                            }
                        }
                    }

                    // Fallback: search/dial the name
                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$target"))
                    if (startActivitySafely(dialIntent)) {
                        return "Opening dialer for $target, Sir."
                    }
                }
            }
        }

        // --- 2. OPEN APP COMMANDS ---
        if (lowercase.contains("open chrome") || lowercase.contains("launch chrome") || lowercase.contains("open crome")) {
            val intent = context.packageManager.getLaunchIntentForPackage("com.android.chrome")
            if (intent != null) {
                if (startActivitySafely(intent)) return "Opening Chrome for you, Sir."
            }
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
            if (startActivitySafely(browserIntent)) return "Opening web browser, Sir."
        }

        if (lowercase.contains("open youtube") || lowercase.contains("launch youtube")) {
            val intent = context.packageManager.getLaunchIntentForPackage("com.google.android.youtube")
            if (intent != null) {
                if (startActivitySafely(intent)) return "Opening YouTube right away, Sir."
            }
            val ytIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com"))
            if (startActivitySafely(ytIntent)) return "Opening YouTube, Sir."
        }

        if (lowercase.contains("open maps") || lowercase.contains("launch maps") || lowercase.contains("open google maps")) {
            val intent = context.packageManager.getLaunchIntentForPackage("com.google.android.apps.maps")
            if (intent != null) {
                if (startActivitySafely(intent)) return "Launching Google Maps, Sir."
            }
            val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=maps"))
            if (startActivitySafely(mapIntent)) return "Opening maps, Sir."
        }

        if (lowercase.contains("open gmail") || lowercase.contains("open email") || lowercase.contains("launch gmail")) {
            val intent = context.packageManager.getLaunchIntentForPackage("com.google.android.gm")
            if (intent != null) {
                if (startActivitySafely(intent)) return "Opening Gmail, Sir."
            }
            val emailIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_EMAIL)
            }
            if (startActivitySafely(emailIntent)) return "Opening Email client, Sir."
        }

        if (lowercase.contains("open dialer") || lowercase.contains("open phone") || lowercase.contains("open call app")) {
            val intent = Intent(Intent.ACTION_DIAL)
            if (startActivitySafely(intent)) return "Opening phone dialer, Sir."
        }

        if (lowercase.contains("open calculator") || lowercase.contains("launch calculator")) {
            val pkgs = listOf(
                "com.android.calculator2",
                "com.google.android.calculator",
                "com.sec.android.app.popupcalculator",
                "com.miui.calculator"
            )
            for (pkg in pkgs) {
                val intent = context.packageManager.getLaunchIntentForPackage(pkg)
                if (intent != null) {
                    if (startActivitySafely(intent)) return "Opening Calculator app, Sir."
                }
            }
            try {
                val calcIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_APP_CALCULATOR)
                }
                if (startActivitySafely(calcIntent)) return "Opening Calculator app, Sir."
            } catch (e: Exception) {
                // Fallback
            }
        }

        if (lowercase.contains("open camera") || lowercase.contains("launch camera")) {
            val intent = Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
            if (startActivitySafely(intent)) return "Launching your Camera, Sir."
        }

        if (lowercase.contains("open settings") || lowercase.contains("launch settings")) {
            val intent = Intent(android.provider.Settings.ACTION_SETTINGS)
            if (startActivitySafely(intent)) return "Opening system Settings, Sir."
        }

        if (lowercase.contains("open calendar") || lowercase.contains("launch calendar")) {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_CALENDAR)
            }
            if (startActivitySafely(intent)) return "Opening your Calendar, Sir."
        }

        if (lowercase.contains("open browser") || lowercase.contains("launch browser") || lowercase.contains("open google")) {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
            if (startActivitySafely(browserIntent)) return "Opening your web browser, Sir."
        }

        return null
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager?.destroy()
    }
}
