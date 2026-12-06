package com.entrion.jarvis.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.viewModelScope
import com.entrion.jarvis.data.ai.GeminiVoiceEngine
import com.entrion.jarvis.data.system.AndroidTelemetryProvider
import com.entrion.jarvis.data.vision.TouchlessGesture
import com.entrion.jarvis.data.vision.TouchlessVisionController
import com.entrion.jarvis.data.voice.SpeechController
import com.entrion.jarvis.domain.intent.IntentInterpreter
import com.entrion.jarvis.domain.model.ChatMessage
import com.entrion.jarvis.domain.model.ContextualInterface
import com.entrion.jarvis.domain.model.JarvisAction
import com.entrion.jarvis.domain.model.JarvisUiState
import com.entrion.jarvis.domain.model.OrbState
import com.entrion.jarvis.domain.model.TouchlessConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class JarvisViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(JarvisUiState())
    val uiState: StateFlow<JarvisUiState> = _uiState.asStateFlow()

    private val intentInterpreter = IntentInterpreter()
    private val geminiEngine = GeminiVoiceEngine()
    private val telemetryProvider = AndroidTelemetryProvider(application)

    private val speechController = SpeechController(
        context = application,
        onPartialTranscript = { partial ->
            _uiState.update { it.copy(liveTranscript = partial) }
        },
        onFinalTranscript = { finalText ->
            _uiState.update { it.copy(isMicActive = false, liveTranscript = finalText) }
            processUserInput(finalText)
        },
        onRmsLevel = { rms ->
            _uiState.update { it.copy(audioLevel = rms) }
        },
        onSpeakingStateChanged = { speaking ->
            _uiState.update {
                it.copy(orbState = if (speaking) OrbState.SPEAKING else OrbState.IDLE)
            }
        },
        onError = { err ->
            _uiState.update {
                it.copy(
                    isMicActive = false,
                    orbState = OrbState.ERROR,
                    statusMessage = err
                )
            }
        }
    )

    private val touchlessController = TouchlessVisionController(
        context = application,
        onHandGesture = { gesture -> handleTouchlessGesture(gesture) },
        onHeadFocusChanged = { slot -> _uiState.update { it.copy(focusedElementIndex = slot) } },
        onCameraStateChanged = { active -> _uiState.update { it.copy(isCameraActive = active) } }
    )

    init {
        refreshTelemetry()
    }

    fun refreshTelemetry() {
        _uiState.update { it.copy(telemetry = telemetryProvider.readTelemetry()) }
    }

    fun startVoiceListening() {
        _uiState.update {
            it.copy(
                orbState = OrbState.LISTENING,
                isMicActive = true,
                statusMessage = "Listening..."
            )
        }
        speechController.startListening()
    }

    fun interruptAll() {
        speechController.stopListening()
        speechController.stopSpeaking()
        _uiState.update {
            it.copy(
                orbState = OrbState.IDLE,
                isMicActive = false,
                audioLevel = 0f,
                statusMessage = "Operation interrupted"
            )
        }
    }

    fun openInterface(target: ContextualInterface) {
        if (target == ContextualInterface.SystemStatus) refreshTelemetry()
        _uiState.update {
            it.copy(
                currentInterface = target,
                orbState = OrbState.IDLE,
                statusMessage = "Active: ${target::class.simpleName}"
            )
        }
    }

    fun processUserInput(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        appendMessage(isUser = true, text = trimmed)
        val localAction = intentInterpreter.parseLocalIntent(trimmed)

        if (localAction != null) {
            executeAction(localAction)
            return
        }

        _uiState.update { it.copy(orbState = OrbState.THINKING, statusMessage = "Processing via Gemini...") }
        viewModelScope.launch {
            val result = geminiEngine.generateResponse(trimmed)
            result.onSuccess { reply ->
                appendMessage(isUser = false, text = reply)
                _uiState.update { it.copy(statusMessage = "Response ready") }
                speechController.speak(reply)
            }.onFailure { err ->
                val msg = err.message ?: "Unable to reach Gemini."
                appendMessage(isUser = false, text = msg)
                _uiState.update { it.copy(orbState = OrbState.ERROR, statusMessage = msg) }
            }
        }
    }

    private fun executeAction(action: JarvisAction) {
        when (action) {
            is JarvisAction.OpenInterface -> {
                _uiState.update { it.copy(orbState = OrbState.EXECUTING) }
                openInterface(action.target)
                appendMessage(isUser = false, text = action.spokenConfirmation)
                speechController.speak(action.spokenConfirmation)
            }
            is JarvisAction.RespondWithSpeech -> {
                appendMessage(isUser = false, text = action.text)
                speechController.speak(action.text)
            }
            JarvisAction.InterruptOperation -> interruptAll()
            JarvisAction.ReturnHome -> openInterface(ContextualInterface.Home)
            is JarvisAction.RequiresPermission -> {
                _uiState.update {
                    it.copy(
                        orbState = OrbState.EXECUTING,
                        statusMessage = "Camera permission required for ${action.target::class.simpleName}"
                    )
                }
            }
        }
    }

    fun updateTouchlessConfig(lifecycleOwner: LifecycleOwner, config: TouchlessConfig) {
        _uiState.update { it.copy(touchlessConfig = config) }
        touchlessController.start(
            lifecycleOwner = lifecycleOwner,
            enableHands = config.handGesturesEnabled,
            enableFace = config.faceNavigationEnabled,
            dwellMs = config.dwellConfirmationMs,
            sensitivity = config.sensitivity
        )
    }

    private fun handleTouchlessGesture(gesture: TouchlessGesture) {
        when (gesture) {
            TouchlessGesture.OPEN_PALM_STOP -> interruptAll()
            TouchlessGesture.SWIPE_LEFT -> openInterface(ContextualInterface.SystemStatus)
            TouchlessGesture.SWIPE_RIGHT -> openInterface(ContextualInterface.ResearchWorkspace())
            TouchlessGesture.THUMBS_UP_CONFIRM -> {
                val slot = _uiState.value.focusedElementIndex
                if (slot == 0) openInterface(ContextualInterface.ResearchWorkspace())
                else if (slot == 2) openInterface(ContextualInterface.SystemStatus)
            }
        }
    }

    private fun appendMessage(isUser: Boolean, text: String) {
        val msg = ChatMessage(id = UUID.randomUUID().toString(), isUser = isUser, text = text)
        _uiState.update { it.copy(messages = (it.messages + msg).takeLast(40)) }
    }

    override fun onCleared() {
        super.onCleared()
        speechController.release()
        touchlessController.release()
    }
}
