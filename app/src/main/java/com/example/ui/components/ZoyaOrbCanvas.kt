package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.AssistantState
import com.example.ui.theme.DarkBgMain
import com.example.ui.theme.DeepCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanGlow
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonMagentaGlow
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.RadiantGold
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ZoyaOrbCanvas(
    state: AssistantState,
    size: Dp = 220.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb_anim")

    // Breathing pulse for Idle
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )

    // Wave rotation
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotate"
    )

    // Fast pulse for listening / thinking
    val fastPulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fast_pulse"
    )

    // Neon ring sweep
    val ringPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_phase"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = size / 2),
                onClick = onClick
            )
            .testTag("zoya_voice_orb")
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseRadius = (this.size.minDimension / 2f) * 0.7f

            when (state) {
                AssistantState.IDLE -> {
                    // Outer subtle atmospheric glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(NeonCyanGlow, Color.Transparent),
                            center = center,
                            radius = baseRadius * 1.5f * breathScale
                        ),
                        radius = baseRadius * 1.4f * breathScale,
                        center = center
                    )

                    // Secondary purple harmonic ring
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(NeonCyan, NeonMagenta, NeonPurple, NeonCyan),
                            center = center
                        ),
                        radius = baseRadius * breathScale,
                        center = center,
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // Core glowing gradient orb
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(NeonCyan, DeepCyan, DarkBgMain),
                            center = center,
                            radius = baseRadius * 0.85f
                        ),
                        radius = baseRadius * 0.8f * breathScale,
                        center = center
                    )
                }

                AssistantState.LISTENING -> {
                    // Multi-layer pulsating soundwaves
                    for (i in 1..3) {
                        val layerScale = 1f + (i * 0.15f * fastPulse)
                        val alpha = (0.6f / i)
                        drawCircle(
                            color = NeonCyan.copy(alpha = alpha),
                            radius = baseRadius * layerScale,
                            center = center,
                            style = Stroke(width = (4 - i).dp.toPx())
                        )
                    }

                    // Rotating dynamic wave nodes
                    val nodeCount = 8
                    for (i in 0 until nodeCount) {
                        val rad = Math.toRadians((rotationAngle * 2 + (i * 360f / nodeCount)).toDouble())
                        val waveOffset = sin(ringPhase * 6.28 + i) * 12.dp.toPx()
                        val nodeRadius = baseRadius * 0.9f + waveOffset.toFloat()
                        val nodePos = Offset(
                            (center.x + nodeRadius * cos(rad)).toFloat(),
                            (center.y + nodeRadius * sin(rad)).toFloat()
                        )
                        drawCircle(
                            color = NeonCyan,
                            radius = 4.dp.toPx(),
                            center = nodePos
                        )
                    }

                    // Core intense glowing sphere
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(NeonCyan, NeonMagenta, DarkBgMain),
                            center = center,
                            radius = baseRadius
                        ),
                        radius = baseRadius * 0.82f,
                        center = center
                    )
                }

                AssistantState.THINKING -> {
                    // Pulsing neon particle ring
                    val particleCount = 12
                    for (i in 0 until particleCount) {
                        val rad = Math.toRadians((rotationAngle * 3 + (i * 360f / particleCount)).toDouble())
                        val nodePos = Offset(
                            (center.x + baseRadius * 1.15f * cos(rad)).toFloat(),
                            (center.y + baseRadius * 1.15f * sin(rad)).toFloat()
                        )
                        val pColor = if (i % 2 == 0) NeonMagenta else RadiantGold
                        drawCircle(
                            color = pColor,
                            radius = (3.5f + (i % 3)).dp.toPx(),
                            center = nodePos
                        )
                    }

                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(NeonMagenta, RadiantGold, NeonPurple, NeonMagenta),
                            center = center
                        ),
                        radius = baseRadius * 0.95f,
                        center = center,
                        style = Stroke(width = 4.dp.toPx())
                    )

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(NeonMagenta, NeonPurple, DarkBgMain),
                            center = center,
                            radius = baseRadius
                        ),
                        radius = baseRadius * 0.78f,
                        center = center
                    )
                }

                AssistantState.SPEAKING -> {
                    // Dynamic harmonic equalizer pulses
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(NeonMagentaGlow, Color.Transparent),
                            center = center,
                            radius = baseRadius * 1.6f * fastPulse
                        ),
                        radius = baseRadius * 1.5f * fastPulse,
                        center = center
                    )

                    val barCount = 16
                    for (i in 0 until barCount) {
                        val rad = Math.toRadians((i * 360f / barCount + rotationAngle).toDouble())
                        val waveLength = (15 + (sin(ringPhase * 8 + i) * 18).toFloat()).dp.toPx()
                        val startPos = Offset(
                            (center.x + baseRadius * 0.85f * cos(rad)).toFloat(),
                            (center.y + baseRadius * 0.85f * sin(rad)).toFloat()
                        )
                        val endPos = Offset(
                            (center.x + (baseRadius * 0.85f + waveLength) * cos(rad)).toFloat(),
                            (center.y + (baseRadius * 0.85f + waveLength) * sin(rad)).toFloat()
                        )
                        drawLine(
                            brush = Brush.linearGradient(
                                listOf(NeonMagenta, NeonCyan),
                                start = startPos,
                                end = endPos
                            ),
                            start = startPos,
                            end = endPos,
                            strokeWidth = 3.5.dp.toPx()
                        )
                    }

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(NeonMagenta, ElectricViolet, DarkBgMain),
                            center = center,
                            radius = baseRadius
                        ),
                        radius = baseRadius * 0.8f,
                        center = center
                    )
                }
            }
        }

        // Central Icon Indicator
        val iconVector = when (state) {
            AssistantState.IDLE -> Icons.Default.Mic
            AssistantState.LISTENING -> Icons.Default.Mic
            AssistantState.THINKING -> Icons.Default.Psychology
            AssistantState.SPEAKING -> Icons.Default.VolumeUp
        }

        val iconTint = when (state) {
            AssistantState.IDLE -> NeonCyan
            AssistantState.LISTENING -> Color.White
            AssistantState.THINKING -> RadiantGold
            AssistantState.SPEAKING -> Color.White
        }

        Icon(
            imageVector = iconVector,
            contentDescription = "Zoya State: ${state.name}",
            tint = iconTint,
            modifier = Modifier.size(42.dp)
        )
    }
}
