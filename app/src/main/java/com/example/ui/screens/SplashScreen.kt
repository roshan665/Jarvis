package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JarvisBackground
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisOnBackground
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onInitializationComplete: () -> Unit
) {
    var loadingText by remember { mutableStateOf("BOOTING COGNITIVE MATRIX...") }
    val animatedAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Fade in
        animatedAlpha.animateTo(1f, animationSpec = tween(1000))
        
        delay(800)
        loadingText = "SECURING ROOM DATABASE REGISTERS..."
        delay(800)
        loadingText = "CONNECTING ATMOSPHERIC TELEMETRY SENSORS..."
        delay(600)
        loadingText = "J.A.R.V.I.S. PROTOCOLS ACTIVE."
        delay(500)
        
        // Fade out and complete
        animatedAlpha.animateTo(0f, animationSpec = tween(500))
        onInitializationComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        JarvisBackground,
                        Color(0xFF02050E)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(24.dp)
                .alpha(animatedAlpha.value)
        ) {
            // Futuristic logo ring
            Box(
                modifier = Modifier.size(120.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.fillMaxSize(),
                    color = JarvisCyan,
                    strokeWidth = 2.dp
                )
                CircularProgressIndicator(
                    modifier = Modifier.size(90.dp),
                    color = JarvisPurple,
                    strokeWidth = 1.dp
                )
                Text(
                    text = "JARVIS",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = JarvisCyan,
                    letterSpacing = 2.sp
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            Text(
                text = "J.A.R.V.I.S.",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                color = Color.White,
                letterSpacing = 4.sp
            )
            
            Text(
                text = "CYBERNETIC COGNITIVE ASSISTANT",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = JarvisCyan,
                modifier = Modifier.padding(top = 4.dp),
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(80.dp))
            
            Text(
                text = loadingText,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = JarvisOnBackground.copy(alpha = 0.6f),
                letterSpacing = 1.sp
            )
        }
    }
}
