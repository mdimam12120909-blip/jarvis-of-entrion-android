package com.entrion.jarvis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.entrion.jarvis.domain.model.ChatMessage
import com.entrion.jarvis.domain.model.ContextualInterface
import com.entrion.jarvis.domain.model.SystemTelemetry
import com.entrion.jarvis.domain.model.TouchlessConfig
import com.entrion.jarvis.ui.theme.JarvisColors
import com.entrion.jarvis.ui.theme.liquidGlass

@Composable
fun ContextualWorkspaceHost(
    current: ContextualInterface,
    telemetry: SystemTelemetry,
    messages: List<ChatMessage>,
    touchlessConfig: TouchlessConfig,
    onClose: () -> Unit,
    onInterrupt: () -> Unit,
    onUpdateTouchless: (TouchlessConfig) -> Unit,
    onSendCommand: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .liquidGlass(RoundedCornerShape(28.dp))
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Return Home", tint = JarvisColors.CyanCore)
            }
            Text(
                text = when (current) {
                    is ContextualInterface.ResearchWorkspace -> "RESEARCH WORKSPACE"
                    is ContextualInterface.EntrionProjectWorkspace -> "ENTRION PROJECT"
                    ContextualInterface.SystemStatus -> "SYSTEM TELEMETRY"
                    is ContextualInterface.MusicControls -> "AUDIO MATRIX"
                    is ContextualInterface.Weather -> "ATMOSPHERIC TELEMETRY"
                    ContextualInterface.CameraInterface -> "OPTICAL SENSOR"
                    ContextualInterface.Conversation -> "NEURAL TRANSCRIPT"
                    ContextualInterface.TouchlessSettings -> "TOUCHLESS CONTROLS"
                    ContextualInterface.Home -> "HOME"
                },
                color = JarvisColors.CyanCore,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp
            )
            Spacer(modifier = Modifier.padding(horizontal = 20.dp))
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (current) {
            is ContextualInterface.ResearchWorkspace -> {
                Text("Active Topic: ${current.activeTopic}", color = JarvisColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Text("Ask Jarvis to synthesize papers, compare architectures, or extract key findings.", color = JarvisColors.TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { onSendCommand("Summarize recent multimodal AI architectures") },
                    colors = ButtonDefaults.buttonColors(containerColor = JarvisColors.CyanCore, contentColor = JarvisColors.DeepNavy)
                ) {
                    Text("Run Research Query")
                }
            }

            is ContextualInterface.EntrionProjectWorkspace -> {
                Text("Module: ${current.activeModule}", color = JarvisColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Text("Architecture: Kotlin + Jetpack Compose + Gemini + CameraX + Firebase Firestore", color = JarvisColors.TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { onSendCommand("Show my system status") },
                    colors = ButtonDefaults.buttonColors(containerColor = JarvisColors.DeepViolet, contentColor = JarvisColors.TextPrimary)
                ) {
                    Text("Inspect System Diagnostics")
                }
            }

            ContextualInterface.SystemStatus -> {
                Row(
                    modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(18.dp)).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = null,
                            tint = JarvisColors.EmeraldListen
                        )
                        Text("  Battery: ${telemetry.batteryPercent}%", color = JarvisColors.TextPrimary, fontWeight = FontWeight.Medium)
                    }
                    Text(if (telemetry.isCharging) "Charging" else "Discharging", color = JarvisColors.TextSecondary, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(18.dp)).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Wifi, contentDescription = null, tint = JarvisColors.CyanCore)
                        Text("  Network: ${telemetry.networkStatus}", color = JarvisColors.TextPrimary, fontWeight = FontWeight.Medium)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Device: ${telemetry.deviceModel} • Android ${telemetry.androidVersion}",
                    color = JarvisColors.TextSecondary,
                    fontSize = 12.sp
                )
            }

            is ContextualInterface.MusicControls -> {
                var playing by remember { mutableStateOf(current.isPlaying) }
                Column(
                    modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(20.dp)).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = JarvisColors.CyanCore)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(current.trackTitle, color = JarvisColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        IconButton(onClick = { playing = !playing }) {
                            Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play/Pause", tint = JarvisColors.CyanCore)
                        }
                        IconButton(onClick = { onSendCommand("Next ambient track") }) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = JarvisColors.TextPrimary)
                        }
                    }
                }
            }

            is ContextualInterface.Weather -> {
                Text("Region: ${current.locationLabel}", color = JarvisColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Ask Jarvis for live conditions or connect your weather API key in data/remote.", color = JarvisColors.TextSecondary, fontSize = 13.sp)
            }

            ContextualInterface.CameraInterface -> {
                Text("Optical Sensor Active", color = JarvisColors.EmeraldListen, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("CameraX front sensor is bound locally for MediaPipe hand & facial landmark tracking. No video is recorded or transmitted.", color = JarvisColors.TextSecondary, fontSize = 13.sp)
            }

            ContextualInterface.Conversation -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(
                        onClick = onInterrupt,
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisColors.CrimsonError.copy(alpha = 0.25f))
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = null, tint = JarvisColors.CrimsonError)
                        Text(" Interrupt", color = JarvisColors.CrimsonError, fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(messages, key = { it.id }) { msg ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = if (msg.isUser) "OPERATOR" else "JARVIS",
                                color = if (msg.isUser) JarvisColors.CyanCore else JarvisColors.DeepViolet,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(msg.text, color = JarvisColors.TextPrimary, fontSize = 13.sp)
                        }
                    }
                }
            }

            ContextualInterface.TouchlessSettings -> {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Hand Gesture Recognition", color = JarvisColors.TextPrimary, fontWeight = FontWeight.Medium)
                        Text("Open palm stop, Swipe L/R, Thumbs up confirm", color = JarvisColors.TextSecondary, fontSize = 11.sp)
                    }
                    Switch(
                        checked = touchlessConfig.handGesturesEnabled,
                        onCheckedChange = { onUpdateTouchless(touchlessConfig.copy(handGesturesEnabled = it)) }
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Face & Head Navigation", color = JarvisColors.TextPrimary, fontWeight = FontWeight.Medium)
                        Text("Dwell-time focus (${touchlessConfig.dwellConfirmationMs}ms)", color = JarvisColors.TextSecondary, fontSize = 11.sp)
                    }
                    Switch(
                        checked = touchlessConfig.faceNavigationEnabled,
                        onCheckedChange = { onUpdateTouchless(touchlessConfig.copy(faceNavigationEnabled = it)) }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Gesture Sensitivity: ${(touchlessConfig.sensitivity * 100).toInt()}%", color = JarvisColors.TextSecondary, fontSize = 12.sp)
                Slider(
                    value = touchlessConfig.sensitivity,
                    onValueChange = { onUpdateTouchless(touchlessConfig.copy(sensitivity = it)) },
                    valueRange = 0.3f..1.0f
                )
            }

            ContextualInterface.Home -> Unit
        }
    }
}
