package com.example.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class VoiceManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var pendingText: String? = null
    private var currentSpeechRate: Float = 1.0f

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.UK) // Classic British Jarvis accent!
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Fallback to default locale
                tts?.setLanguage(Locale.getDefault())
            }
            tts?.setSpeechRate(currentSpeechRate)
            isInitialized = true
            pendingText?.let {
                speak(it, currentSpeechRate)
                pendingText = null
            }
        } else {
            Log.e("VoiceManager", "TextToSpeech Initialization failed")
        }
    }

    fun speak(text: String, speechRate: Float = 1.0f) {
        currentSpeechRate = speechRate
        if (!isInitialized) {
            pendingText = text
            return
        }
        
        tts?.apply {
            setSpeechRate(speechRate)
            // Strip out markdown elements for clearer pronunciation and speak J.A.R.V.I.S as "Jarvis"
            val cleanText = text
                .replace("J.A.R.V.I.S.", "Jarvis", ignoreCase = true)
                .replace("J.A.R.V.I.S", "Jarvis", ignoreCase = true)
                .replace("JARVIS", "Jarvis", ignoreCase = true)
                .replace("J.a.r.v.i.s.", "Jarvis", ignoreCase = true)
                .replace("J.a.r.v.i.s", "Jarvis", ignoreCase = true)
                .replace(Regex("\\*\\*|\\*|_|`|#"), "") // Strip bold/italic/code tags
                .replace(Regex("\\[.*?\\]\\(.*?\\)"), "") // Strip markdown links
            
            speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "jarvis_tts")
        }
    }

    fun stop() {
        if (isInitialized) {
            tts?.stop()
        }
    }

    fun destroy() {
        tts?.apply {
            stop()
            shutdown()
        }
        tts = null
        isInitialized = false
    }
}
