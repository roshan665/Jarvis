package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.MainApp
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.JarvisViewModel
import com.example.voice.VoiceManager

class MainActivity : ComponentActivity() {
  
  private lateinit var voiceManager: VoiceManager

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // Initialize Vocal Speech Output Matrix
    voiceManager = VoiceManager(this)
    
    // Bind ViewModel and inject voice capabilities
    val viewModel = ViewModelProvider(this)[JarvisViewModel::class.java]
    viewModel.initVoiceManager(voiceManager)

    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        MainApp()
      }
    }
  }

  override fun onStop() {
    super.onStop()
    // Stop speaking if activity goes off-screen to preserve CPU cycles
    voiceManager.stop()
  }

  override fun onDestroy() {
    super.onDestroy()
    // Wipe and shutdown Speech resources
    voiceManager.destroy()
  }
}
