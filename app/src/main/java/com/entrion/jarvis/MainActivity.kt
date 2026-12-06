package com.entrion.jarvis

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.entrion.jarvis.domain.model.ContextualInterface
import com.entrion.jarvis.ui.JarvisViewModel
import com.entrion.jarvis.ui.components.JarvisOrb
import com.entrion.jarvis.ui.screens.ContextualWorkspaceHost
import com.entrion.jarvis.ui.theme.JarvisColors
import com.entrion.jarvis.ui.theme.JarvisOfEntrionTheme
import com.entrion.jarvis.ui.theme.liquidGlass

class MainActivity : ComponentActivity() {
    private val viewModel: JarvisViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JarvisOfEntrionTheme {
                JarvisRootScreen(viewModel)
            }
        }
    }
}

@Composable
fun JarvisRootScreen(viewModel: JarvisViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var commandInput by remember { mutableStateOf("") }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.startVoiceListening()
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.updateTouchlessConfig(
                lifecycleOwner,
                state.touchlessConfig.copy(handGesturesEnabled = true)
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(JarvisColors.MidnightSlate, JarvisColors.DeepNavy)
                )
            )
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            // Minimalist Privacy & Status Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("JARVIS OF ENTRION", color = JarvisColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 1.2.sp)
                    Text(state.statusMessage, color = JarvisColors.TextSecondary, fontSize = 11.sp)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (state.isMicActive) {
                        Box(modifier = Modifier.size(10.dp).background(JarvisColors.EmeraldListen, CircleShape))
                    }
                    if (state.isCameraActive) {
                        Icon(Icons.Rounded.Videocam, contentDescription = "Camera Active", tint = JarvisColors.EmeraldListen, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = {
                        val hasCam = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        if (hasCam) viewModel.openInterface(ContextualInterface.TouchlessSettings)
                        else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }) {
                        Icon(Icons.Rounded.PanTool, contentDescription = "Touchless Controls", tint = JarvisColors.CyanCore)
                    }
                }
            }

            // Dynamic Interface Stage
            Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                AnimatedContent(
                    targetState = state.currentInterface,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "dynamicInterface"
                ) { target ->
                    if (target == ContextualInterface.Home) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            JarvisOrb(
                                orbState = state.orbState,
                                audioLevel = state.audioLevel,
                                onClick = {
                                    val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                    if (hasMic) viewModel.startVoiceListening()
                                    else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            if (state.liveTranscript.isNotBlank()) {
                                Text(
                                    text = "\"${state.liveTranscript}\"",
                                    color = JarvisColors.CyanCore,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                            }
                        }
                    } else {
                        ContextualWorkspaceHost(
                            current = target,
                            telemetry = state.telemetry,
                            messages = state.messages,
                            touchlessConfig = state.touchlessConfig,
                            onClose = { viewModel.openInterface(ContextualInterface.Home) },
                            onInterrupt = { viewModel.interruptAll() },
                            onUpdateTouchless = { cfg -> viewModel.updateTouchlessConfig(lifecycleOwner, cfg) },
                            onSendCommand = { cmd -> viewModel.processUserInput(cmd) }
                        )
                    }
                }
            }

            // Bottom Minimal Voice & Command Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(RoundedCornerShape(22.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                    if (hasMic) viewModel.startVoiceListening()
                    else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }) {
                    Icon(Icons.Rounded.Mic, contentDescription = "Voice Input", tint = JarvisColors.CyanCore)
                }

                OutlinedTextField(
                    value = commandInput,
                    onValueChange = { commandInput = it },
                    placeholder = { Text("Speak or command Jarvis...", color = JarvisColors.TextSecondary, fontSize = 13.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                        unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                        focusedTextColor = JarvisColors.TextPrimary,
                        unfocusedTextColor = JarvisColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = {
                    if (commandInput.isNotBlank()) {
                        viewModel.processUserInput(commandInput)
                        commandInput = ""
                    }
                }) {
                    Icon(Icons.Rounded.Send, contentDescription = "Execute", tint = JarvisColors.CyanCore)
                }
            }
        }
    }
}
