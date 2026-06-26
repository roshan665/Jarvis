package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.JarvisViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: JarvisViewModel) {
    val context = LocalContext.current

    val apiKey by viewModel.apiKey.collectAsState()
    val voiceResponseEnabled by viewModel.voiceResponseEnabled.collectAsState()
    val speechRate by viewModel.speechRate.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()

    var apiKeyInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isAboutExpanded by remember { mutableStateOf(false) }

    // Sync input with datastore value
    LaunchedEffect(apiKey) {
        apiKeyInput = apiKey
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisBackground)
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
    ) {
        // Settings Header
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = "JARVIS SYSTEM UTILITIES",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = JarvisCyan,
                    letterSpacing = 2.sp
                )
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = JarvisBackground
            )
        )

        Column(modifier = Modifier.padding(16.dp)) {
            // Section 1: Brain Integration (API Key)
            Text(
                text = "AI COGNITIVE BRAIN",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = JarvisCyan,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, JarvisCyan.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Gemini API Configuration",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                    Text(
                        text = "By default, Jarvis uses the workspace placeholder key. To override with your own private key, configure it below.",
                        fontSize = 11.sp,
                        color = JarvisTextMuted,
                        modifier = Modifier.padding(vertical = 4.dp),
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    TextField(
                        value = apiKeyInput,
                        onValueChange = { apiKeyInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("API Key", color = JarvisTextMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle Key Visibility",
                                    tint = JarvisCyan
                                )
                            }
                        },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = JarvisOnBackground,
                            unfocusedTextColor = JarvisOnBackground,
                            focusedContainerColor = JarvisBackground,
                            unfocusedContainerColor = JarvisBackground
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            viewModel.updateApiKey(apiKeyInput.trim())
                            Toast.makeText(context, "Cognitive key registers successfully.", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("SAVE KEY", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 2: Vocal Matrix Controls (TTS)
            Text(
                text = "VOCAL FREQUENCY & RESPONSE",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = JarvisCyan,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, JarvisCyan.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Voice Feedback Mode",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Jarvis reads responses aloud using TTS.",
                                fontSize = 11.sp,
                                color = JarvisTextMuted
                            )
                        }
                        Switch(
                            checked = voiceResponseEnabled,
                            onCheckedChange = { viewModel.updateVoiceEnabled(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = JarvisCyan)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Vocal Speed / Speech Rate (${String.format("%.1fx", speechRate)})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                    
                    Slider(
                        value = speechRate,
                        onValueChange = { viewModel.updateSpeechRate(it) },
                        valueRange = 0.5f..2.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = JarvisCyan,
                            activeTrackColor = JarvisCyan,
                            inactiveTrackColor = JarvisBackground
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 3: Memory Purging / Data management
            Text(
                text = "MEMORY STORAGE & PURGING",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = JarvisCyan,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, JarvisCyan.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Clear History
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Purge Cognitive Channel",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Deletes all conversation threads.",
                                fontSize = 11.sp,
                                color = JarvisTextMuted
                            )
                        }
                        Button(
                            onClick = {
                                viewModel.clearChatHistory()
                                Toast.makeText(context, "Cognitive channels purged successfully.", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = JarvisError)
                        ) {
                            Text("PURGE", fontSize = 11.sp)
                        }
                    }

                    Divider(color = Color.White.copy(alpha = 0.08f))

                    // Clear Memories
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Clear Long-term Memory",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Wipes all auto-learned facts & registries.",
                                fontSize = 11.sp,
                                color = JarvisTextMuted
                            )
                        }
                        Button(
                            onClick = {
                                viewModel.clearMemory()
                                Toast.makeText(context, "Memory registry wiped cleanly.", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = JarvisError)
                        ) {
                            Text("WIPE", fontSize = 11.sp)
                        }
                    }

                    Divider(color = Color.White.copy(alpha = 0.08f))

                    // Export Chat
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Export Cognitive Logs",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Share chat logs outside application.",
                                fontSize = 11.sp,
                                color = JarvisTextMuted
                            )
                        }
                        Button(
                            onClick = {
                                val logText = viewModel.exportChatHistory()
                                if (logText.isBlank()) {
                                    Toast.makeText(context, "No active logs to export, Sir.", Toast.LENGTH_SHORT).show()
                                } else {
                                    val sendIntent: Intent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, logText)
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "Export Jarvis Logs")
                                    context.startActivity(shareIntent)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = JarvisPurple)
                        ) {
                            Text("EXPORT", fontSize = 11.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 4: About J.A.R.V.I.S. Expandable Specs
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp, 
                        if (isAboutExpanded) JarvisCyan else JarvisCyan.copy(alpha = 0.1f), 
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { isAboutExpanded = !isAboutExpanded },
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = JarvisCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "ABOUT J.A.R.V.I.S. MATRIX",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                        }
                        Icon(
                            imageVector = if (isAboutExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = JarvisCyan
                        )
                    }

                    AnimatedVisibility(visible = isAboutExpanded) {
                        Column(
                            modifier = Modifier
                                .padding(top = 16.dp)
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = "SYSTEM INTEGRATION SHEET",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = JarvisCyan
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            SpecLine(label = "CORE DESIGNATION", value = "Just A Rather Very Intelligent System")
                            SpecLine(label = "COGNITIVE MODEL", value = "Gemini 3.5 Flash REST Core")
                            SpecLine(label = "PERSISTENCE DATABASE", value = "SQLite Room Registry v1.0")
                            SpecLine(label = "VOCAL CHIP ACCENT", value = "TTS British Butler Array (UK)")
                            SpecLine(label = "DEVELOPER ACCESS", value = "Operator Link Verified")
                            SpecLine(label = "SECURITY PROTOCOL", value = "Holographic Sandboxed Sandbox")
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text(
                                text = "Sir, J.A.R.V.I.S. is programmed as a fully functional local companion designed to coordinate your smart tasks, write software compilers, analyze spatial layouts, and compute atmospheric metrics with classic butler politeness.",
                                fontSize = 11.sp,
                                color = JarvisTextMuted,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(80.dp)) // Padding for bottom navbar
    }
}

@Composable
fun SpecLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = JarvisTextMuted
        )
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}
