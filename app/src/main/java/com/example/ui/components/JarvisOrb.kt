package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JarvisBlue
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisPurple
import kotlin.math.sin

enum class OrbState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING
}

@Composable
fun JarvisOrb(
    state: OrbState,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb_pulse")

    // Core Pulse Animation
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (state) {
                    OrbState.LISTENING -> 600
                    OrbState.THINKING -> 300
                    OrbState.SPEAKING -> 800
                    OrbState.IDLE -> 1500
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_scale"
    )

    // Outer Glow Pulse
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (state) {
                    OrbState.LISTENING -> 400
                    OrbState.THINKING -> 200
                    OrbState.SPEAKING -> 600
                    OrbState.IDLE -> 2000
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    // Inner Rotation (to represent file compiling or system thinking)
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (state) {
                    OrbState.LISTENING -> 3000
                    OrbState.THINKING -> 1000
                    OrbState.SPEAKING -> 5000
                    OrbState.IDLE -> 10000
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotation"
    )

    Box(
        modifier = modifier.size(240.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val center = androidx.compose.ui.geometry.Offset(width / 2f, height / 2f)
            val maxRadius = (width.coerceAtMost(height) / 2f) * 0.85f

            // 1. Draw outer deep blur glowing circles
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        JarvisCyan.copy(alpha = glowAlpha * 0.4f),
                        JarvisBlue.copy(alpha = glowAlpha * 0.15f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxRadius * 1.3f
                ),
                radius = maxRadius * 1.3f,
                center = center
            )

            // 2. Draw rotating cyber rings
            rotate(degrees = rotationAngle, pivot = center) {
                // Secondary outer dashed ring
                drawCircle(
                    color = JarvisBlue.copy(alpha = 0.5f),
                    radius = maxRadius * 1.05f,
                    center = center,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                            intervals = floatArrayOf(20f, 40f),
                            phase = 0f
                        )
                    )
                )

                // Tech tick ring
                drawCircle(
                    color = JarvisPurple.copy(alpha = 0.6f),
                    radius = maxRadius * 0.9f,
                    center = center,
                    style = Stroke(
                        width = 4.dp.toPx(),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                            intervals = floatArrayOf(5f, 15f),
                            phase = 10f
                        )
                    )
                )
            }

            // 3. Draw active state elements (e.g. voice sine waves)
            if (state == OrbState.SPEAKING || state == OrbState.LISTENING) {
                val waveCount = 4
                val time = (System.currentTimeMillis() % 10000).toFloat() / 150f
                for (i in 0 until waveCount) {
                    val waveRadius = maxRadius * 0.7f - (i * 12.dp.toPx())
                    val waveAlpha = 0.8f - (i * 0.18f)
                    
                    drawCircle(
                        color = when (state) {
                            OrbState.SPEAKING -> JarvisPurple.copy(alpha = waveAlpha * (0.5f + 0.5f * sin(time + i)))
                            else -> JarvisCyan.copy(alpha = waveAlpha * (0.5f + 0.5f * sin(time + i)))
                        },
                        radius = waveRadius + (sin(time + i) * 6.dp.toPx()),
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }

            // 4. Draw Core glowing orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White,
                        JarvisCyan.copy(alpha = 0.9f),
                        JarvisBlue.copy(alpha = 0.7f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxRadius * 0.5f * scale
                ),
                radius = maxRadius * 0.5f * scale,
                center = center
            )

            // Inner core matrix dot
            drawCircle(
                color = Color.White,
                radius = maxRadius * 0.15f,
                center = center
            )
        }
    }
}
