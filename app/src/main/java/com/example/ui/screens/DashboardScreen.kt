package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.JarvisOrb
import com.example.ui.components.OrbState
import com.example.viewmodel.JarvisViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: JarvisViewModel,
    onNavigateToChat: () -> Unit,
    onNavigateToFiles: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onTriggerVoiceInput: () -> Unit
) {
    val isListening by viewModel.isListening.collectAsState()
    val isThinking by viewModel.isThinking.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()
    val activeSkill by viewModel.activeSkill.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val memories by viewModel.memories.collectAsState()

    var systemTime by remember { mutableStateOf("") }
    var coreTemp by remember { mutableStateOf(38.2f) }

    LaunchedEffect(Unit) {
        while (true) {
            systemTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            coreTemp = 36f + (Math.random() * 4).toFloat() // Fluctuate temperatures for high-tech realism
            delay(1000)
        }
    }

    val orbState = when {
        isListening -> OrbState.LISTENING
        isThinking -> OrbState.THINKING
        isSpeaking -> OrbState.SPEAKING
        else -> OrbState.IDLE
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisBackground)
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Immersive UI Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "SYSTEM ONLINE",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = JarvisCyan,
                    letterSpacing = 3.sp,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "JARVIS ",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Light,
                        color = JarvisOnBackground,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "v4.2",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium,
                        color = JarvisBlue,
                        letterSpacing = (-0.5).sp
                    )
                }
            }
            // Glow status dot avatar representation
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Text(
                        text = systemTime,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = JarvisCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), androidx.compose.foundation.shape.CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(JarvisCyan)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Animated Central Orb with Immersive background glow rings
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp),
            contentAlignment = Alignment.Center
        ) {
            val infiniteTransition = rememberInfiniteTransition(label = "pulse_rings")
            
            val ringScale by infiniteTransition.animateFloat(
                initialValue = 0.95f,
                targetValue = 1.05f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = EaseInOutSine),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "ring_pulse"
            )
            
            val ringAlpha by infiniteTransition.animateFloat(
                initialValue = 0.05f,
                targetValue = 0.15f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = EaseInOutSine),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "ring_alpha"
            )

            // Outer background glow ring (border border-cyan-500/10 animate-pulse)
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .graphicsLayer {
                        scaleX = ringScale
                        scaleY = ringScale
                    }
                    .border(1.dp, JarvisCyan.copy(alpha = ringAlpha), androidx.compose.foundation.shape.CircleShape)
            )

            // Inner background glow ring (border border-cyan-500/20)
            Box(
                modifier = Modifier
                    .size(190.dp)
                    .border(1.dp, JarvisCyan.copy(alpha = 0.15f), androidx.compose.foundation.shape.CircleShape)
            )

            // The Orb
            JarvisOrb(
                state = orbState,
                modifier = Modifier.size(160.dp)
            )

            // Overlaid active status description
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = when (orbState) {
                        OrbState.LISTENING -> "LISTENING AUDIO ARRAYS..."
                        OrbState.THINKING -> "COMPILING RESPONSE MATRIX..."
                        OrbState.SPEAKING -> "DISPATCHING VOCAL FREQUENCY..."
                        OrbState.IDLE -> "CORE STATUS: IDLE"
                    },
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (orbState) {
                        OrbState.LISTENING -> JarvisCyan
                        OrbState.THINKING -> JarvisPurple
                        OrbState.SPEAKING -> JarvisBlue
                        OrbState.IDLE -> JarvisTextMuted
                    }
                )
                
                if (isThinking && activeSkill != null) {
                    Text(
                        text = "ACTIVE PROTOCOL: ${activeSkill?.name}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = JarvisPurple.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // System Telemetry Metrics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TelemetryCard(
                label = "CORE TEMP",
                value = String.format(Locale.getDefault(), "%.1f°C", coreTemp),
                status = if (coreTemp > 39.5f) "WARNING" else "OPTIMAL",
                modifier = Modifier.weight(1f)
            )
            TelemetryCard(
                label = "COGNITIVE REGISTRY",
                value = "${memories.size} BLOCKS",
                status = "LOCAL MEMORY",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action Menu title
        Text(
            text = "COGNITIVE MODULES",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = JarvisCyan,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 8.dp),
            letterSpacing = 1.5.sp
        )

        // Actions grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionCard(
                title = "Chat Terminal",
                icon = Icons.Default.Chat,
                description = "Open cognitive text channel",
                color = JarvisCyan,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToChat
            )
            QuickActionCard(
                title = "Vocal Core",
                icon = Icons.Default.Mic,
                description = "Trigger voice interface",
                color = JarvisPurple,
                modifier = Modifier.weight(1f),
                onClick = onTriggerVoiceInput
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionCard(
                title = "Summarize",
                icon = Icons.Default.Description,
                description = "Synthesize pdf & logs",
                color = JarvisBlue,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToFiles
            )
            QuickActionCard(
                title = "Cognitive Logs",
                icon = Icons.Default.Book,
                description = "Access saved database",
                color = JarvisCyan,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToNotes
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Recent Notes preview
        if (notes.isNotEmpty()) {
            Text(
                text = "RECENT REGISTRY ENTRIES",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = JarvisCyan,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(bottom = 8.dp),
                letterSpacing = 1.5.sp
            )

            notes.take(2).forEach { note ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(1.dp, JarvisCyan.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0x0A00E5FF)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = note.title,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                        Text(
                            text = note.content,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 12.sp,
                            color = JarvisTextMuted,
                            maxLines = 2,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp)) // Extra padding for bottom navigation bar
    }
}

@Composable
fun TelemetryCard(
    label: String,
    value: String,
    status: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = JarvisTextMuted,
                letterSpacing = 1.sp
            )
            Text(
                text = value,
                fontFamily = FontFamily.Monospace,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = JarvisOnBackground,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Text(
                text = status,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                color = if (status == "OPTIMAL") Color(0xFF10B981) else JarvisCyan,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    icon: ImageVector,
    description: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(100.dp)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = JarvisOnBackground
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = description,
                fontFamily = FontFamily.SansSerif,
                fontSize = 11.sp,
                color = JarvisTextMuted,
                lineHeight = 14.sp
            )
        }
    }
}
