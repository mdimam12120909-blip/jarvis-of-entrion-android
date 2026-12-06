package com.entrion.jarvis.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.entrion.jarvis.domain.model.OrbState
import com.entrion.jarvis.ui.theme.JarvisColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Original Central AI Orb for Jarvis of Entrion.
 * Responds dynamically to Idle, Listening, Thinking, Speaking, Executing, and Error states
 * with multi-harmonic liquid energy paths, orbital filaments, and audio-reactive scaling.
 */
@Composable
fun JarvisOrb(
    orbState: OrbState,
    audioLevel: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 240.dp
) {
    val targetPrimary by animateColorAsState(
        targetValue = when (orbState) {
            OrbState.IDLE -> JarvisColors.CyanCore
            OrbState.LISTENING -> JarvisColors.EmeraldListen
            OrbState.THINKING -> JarvisColors.DeepViolet
            OrbState.SPEAKING -> JarvisColors.AmberSpeak
            OrbState.EXECUTING -> JarvisColors.ElectricBlue
            OrbState.ERROR -> JarvisColors.CrimsonError
        },
        animationSpec = tween(450),
        label = "orbPrimary"
    )

    val targetSecondary by animateColorAsState(
        targetValue = when (orbState) {
            OrbState.IDLE -> JarvisColors.ElectricBlue
            OrbState.LISTENING -> JarvisColors.CyanCore
            OrbState.THINKING -> JarvisColors.CyanCore
            OrbState.SPEAKING -> JarvisColors.CyanCore
            OrbState.EXECUTING -> JarvisColors.DeepViolet
            OrbState.ERROR -> JarvisColors.AmberSpeak
        },
        animationSpec = tween(450),
        label = "orbSecondary"
    )

    val smoothAudio by animateFloatAsState(
        targetValue = audioLevel.coerceIn(0f, 1f),
        animationSpec = tween(90),
        label = "audioLevel"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "orbLoop")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringRotation"
    )

    val pulseWave by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseWave"
    )

    Box(
        modifier = modifier
            .size(size)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseRadius = this.size.minDimension * 0.28f

            // Ambient radial halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        targetPrimary.copy(alpha = 0.28f + smoothAudio * 0.22f),
                        targetSecondary.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * 1.9f
                ),
                radius = baseRadius * 1.9f,
                center = center
            )

            // State-specific expanding sound/execution waves
            if (orbState == OrbState.LISTENING || orbState == OrbState.EXECUTING) {
                val waveRadius = baseRadius * (1.1f + pulseWave * 0.75f)
                drawCircle(
                    color = targetPrimary.copy(alpha = (1f - pulseWave) * 0.55f),
                    radius = waveRadius,
                    center = center,
                    style = Stroke(width = 2.5f)
                )
            }

            // Outer gyroscopic holographic arcs
            val speedMult = if (orbState == OrbState.THINKING) 2.5f else 1f
            rotate(degrees = ringRotation * speedMult, pivot = center) {
                drawArc(
                    color = targetPrimary.copy(alpha = 0.6f),
                    startAngle = 0f,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = Offset(center.x - baseRadius * 1.42f, center.y - baseRadius * 1.42f),
                    size = androidx.compose.ui.geometry.Size(baseRadius * 2.84f, baseRadius * 2.84f),
                    style = Stroke(width = 2.4f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = targetSecondary.copy(alpha = 0.45f),
                    startAngle = 185f,
                    sweepAngle = 95f,
                    useCenter = false,
                    topLeft = Offset(center.x - baseRadius * 1.42f, center.y - baseRadius * 1.42f),
                    size = androidx.compose.ui.geometry.Size(baseRadius * 2.84f, baseRadius * 2.84f),
                    style = Stroke(width = 2.4f, cap = StrokeCap.Round)
                )
            }

            rotate(degrees = -ringRotation * 1.4f * speedMult, pivot = center) {
                drawArc(
                    color = Color.White.copy(alpha = 0.3f),
                    startAngle = 40f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(center.x - baseRadius * 1.22f, center.y - baseRadius * 1.22f),
                    size = androidx.compose.ui.geometry.Size(baseRadius * 2.44f, baseRadius * 2.44f),
                    style = Stroke(width = 1.5f, cap = StrokeCap.Round)
                )
            }

            // Liquid harmonic energy membrane (multi-frequency polar wave)
            val points = 96
            val liquidPath = Path()
            val distortionAmp = when (orbState) {
                OrbState.IDLE -> 0.04f
                OrbState.LISTENING -> 0.08f + smoothAudio * 0.14f
                OrbState.THINKING -> 0.11f
                OrbState.SPEAKING -> 0.06f + smoothAudio * 0.18f
                OrbState.EXECUTING -> 0.13f
                OrbState.ERROR -> 0.15f
            }
            val harmonicFreq = if (orbState == OrbState.THINKING || orbState == OrbState.ERROR) 5f else 3f

            for (i in 0..points) {
                val angle = (i.toFloat() / points) * (2f * PI.toFloat())
                val displacement = sin(angle * harmonicFreq + phase * 2f) *
                    cos(angle * 2f - phase) * distortionAmp
                val r = baseRadius * (1f + displacement + smoothAudio * 0.1f)
                val x = center.x + r * cos(angle)
                val y = center.y + r * sin(angle)
                if (i == 0) liquidPath.moveTo(x, y) else liquidPath.lineTo(x, y)
            }
            liquidPath.close()

            drawPath(
                path = liquidPath,
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        targetPrimary.copy(alpha = 0.72f),
                        targetSecondary.copy(alpha = 0.45f)
                    ),
                    center = Offset(center.x - baseRadius * 0.2f, center.y - baseRadius * 0.2f),
                    radius = baseRadius * 1.2f
                )
            )
            drawPath(
                path = liquidPath,
                color = Color.White.copy(alpha = 0.45f),
                style = Stroke(width = 1.6f)
            )
        }
    }
}
