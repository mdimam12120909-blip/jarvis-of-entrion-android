package com.entrion.jarvis.domain.model

enum class OrbState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING,
    EXECUTING,
    ERROR
}

sealed interface ContextualInterface {
    data object Home : ContextualInterface
    data class ResearchWorkspace(val activeTopic: String = "Quantum & Neural Systems") : ContextualInterface
    data class EntrionProjectWorkspace(val activeModule: String = "Entrion Core v2.5") : ContextualInterface
    data object SystemStatus : ContextualInterface
    data class MusicControls(val trackTitle: String = "Ambient Neural Flow", val isPlaying: Boolean = false) : ContextualInterface
    data class Weather(val locationLabel: String = "Local Telemetry") : ContextualInterface
    data object CameraInterface : ContextualInterface
    data object Conversation : ContextualInterface
    data object TouchlessSettings : ContextualInterface
}

sealed interface JarvisAction {
    data class OpenInterface(val target: ContextualInterface, val spokenConfirmation: String) : JarvisAction
    data class RespondWithSpeech(val text: String) : JarvisAction
    data object InterruptOperation : JarvisAction
    data object ReturnHome : JarvisAction
    data class RequiresPermission(val permission: String, val target: ContextualInterface) : JarvisAction
}

data class SystemTelemetry(
    val batteryPercent: Int = 0,
    val isCharging: Boolean = false,
    val networkStatus: String = "Unknown",
    val deviceModel: String = android.os.Build.MODEL,
    val androidVersion: String = android.os.Build.VERSION.RELEASE
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class TouchlessConfig(
    val handGesturesEnabled: Boolean = false,
    val faceNavigationEnabled: Boolean = false,
    val dwellConfirmationMs: Long = 900L,
    val sensitivity: Float = 0.72f
)

data class JarvisUiState(
    val orbState: OrbState = OrbState.IDLE,
    val audioLevel: Float = 0f,
    val currentInterface: ContextualInterface = ContextualInterface.Home,
    val liveTranscript: String = "",
    val statusMessage: String = "Standby • Ready for voice or gesture",
    val isMicActive: Boolean = false,
    val isCameraActive: Boolean = false,
    val telemetry: SystemTelemetry = SystemTelemetry(),
    val messages: List<ChatMessage> = emptyList(),
    val touchlessConfig: TouchlessConfig = TouchlessConfig(),
    val focusedElementIndex: Int = -1
)
