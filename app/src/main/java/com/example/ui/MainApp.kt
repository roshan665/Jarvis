package com.example.ui

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.viewmodel.JarvisViewModel
import com.example.ui.theme.JarvisBackground
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisOnBackground
import com.example.ui.theme.JarvisSurface
import com.example.ui.theme.JarvisTextMuted

enum class Screen {
    HOME,
    CHAT,
    FILES,
    NOTES,
    SETTINGS
}

@Composable
fun MainApp() {
    val context = LocalContext.current
    var initialized by remember { mutableStateOf(false) }
    var currentScreen by remember { mutableStateOf(Screen.HOME) }

    val viewModel: JarvisViewModel = viewModel()

    // Activity Result Launcher for Voice Speech-to-Text
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.setListeningState(false)
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                viewModel.sendMessage(spokenText)
                currentScreen = Screen.CHAT // Navigate to chat on spoken command
            }
        } else {
            Toast.makeText(context, "Voice input cancelled.", Toast.LENGTH_SHORT).show()
        }
    }

    val triggerSpeechInput = {
        viewModel.setListeningState(true)
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US") // British accent model
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Vocalize command for J.A.R.V.I.S...")
            }
            speechLauncher.launch(intent)
        } catch (e: Exception) {
            viewModel.setListeningState(false)
            Toast.makeText(context, "Voice recognition not supported on this platform: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    if (!initialized) {
        SplashScreen(
            onInitializationComplete = {
                initialized = true
            }
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = JarvisSurface,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = currentScreen == Screen.HOME,
                        onClick = { currentScreen = Screen.HOME },
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Home") },
                        label = { Text("Home", fontSize = 11.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = JarvisCyan,
                            selectedTextColor = JarvisCyan,
                            unselectedIconColor = JarvisTextMuted,
                            unselectedTextColor = JarvisTextMuted,
                            indicatorColor = JarvisCyan.copy(alpha = 0.15f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.CHAT,
                        onClick = { currentScreen = Screen.CHAT },
                        icon = { Icon(Icons.Default.Chat, contentDescription = "Chat") },
                        label = { Text("Chat", fontSize = 11.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = JarvisCyan,
                            selectedTextColor = JarvisCyan,
                            unselectedIconColor = JarvisTextMuted,
                            unselectedTextColor = JarvisTextMuted,
                            indicatorColor = JarvisCyan.copy(alpha = 0.15f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.FILES,
                        onClick = { currentScreen = Screen.FILES },
                        icon = { Icon(Icons.Default.FolderOpen, contentDescription = "Files") },
                        label = { Text("Files", fontSize = 11.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = JarvisCyan,
                            selectedTextColor = JarvisCyan,
                            unselectedIconColor = JarvisTextMuted,
                            unselectedTextColor = JarvisTextMuted,
                            indicatorColor = JarvisCyan.copy(alpha = 0.15f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.NOTES,
                        onClick = { currentScreen = Screen.NOTES },
                        icon = { Icon(Icons.Default.Book, contentDescription = "Notes") },
                        label = { Text("Logs", fontSize = 11.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = JarvisCyan,
                            selectedTextColor = JarvisCyan,
                            unselectedIconColor = JarvisTextMuted,
                            unselectedTextColor = JarvisTextMuted,
                            indicatorColor = JarvisCyan.copy(alpha = 0.15f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.SETTINGS,
                        onClick = { currentScreen = Screen.SETTINGS },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Config", fontSize = 11.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = JarvisCyan,
                            selectedTextColor = JarvisCyan,
                            unselectedIconColor = JarvisTextMuted,
                            unselectedTextColor = JarvisTextMuted,
                            indicatorColor = JarvisCyan.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = paddingValues.calculateBottomPadding())
                    .background(JarvisBackground)
            ) {
                when (currentScreen) {
                    Screen.HOME -> DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToChat = { currentScreen = Screen.CHAT },
                        onNavigateToFiles = { currentScreen = Screen.FILES },
                        onNavigateToNotes = { currentScreen = Screen.NOTES },
                        onTriggerVoiceInput = triggerSpeechInput
                    )
                    Screen.CHAT -> ChatScreen(
                        viewModel = viewModel,
                        onTriggerVoiceInput = triggerSpeechInput
                    )
                    Screen.FILES -> FilesScreen(
                        viewModel = viewModel,
                        onNavigateToChat = { currentScreen = Screen.CHAT }
                    )
                    Screen.NOTES -> NotesScreen(
                        viewModel = viewModel
                    )
                    Screen.SETTINGS -> SettingsScreen(
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
