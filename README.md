# Jarvis of Entrion — Android (Kotlin + Jetpack Compose)

Modular MVVM Android application implementing Phases 1–6:
- **Phase 1 (`ui/theme/JarvisTheme.kt`, `ui/components/JarvisOrb.kt`)**: Liquid Glassmorphism modifiers and a custom Compose `Canvas` Orb responding to `IDLE`, `LISTENING`, `THINKING`, `SPEAKING`, `EXECUTING`, and `ERROR` states.
- **Phase 2 & 3 (`domain/intent/IntentInterpreter.kt`, `ui/screens/ContextualInterfaces.kt`)**: Dynamic intent-driven UI host (`ResearchWorkspace`, `EntrionProjectWorkspace`, `SystemStatus`, `MusicControls`, `Weather`, `CameraInterface`, `Conversation`, `TouchlessSettings`).
- **Phase 4 (`data/ai/GeminiVoiceEngine.kt`, `data/voice/SpeechController.kt`)**: Gemini API reasoning + Android `SpeechRecognizer` & `TextToSpeech`.
- **Phase 5 (`data/vision/TouchlessVisionController.kt`)**: On-demand, local-first CameraX + MediaPipe Hand & Face landmark detection with dwell-time confirmation.
- **Phase 6 (`ui/JarvisViewModel.kt`, `MainActivity.kt`)**: Permission-gated MVVM orchestration + real `BatteryManager`/`ConnectivityManager` telemetry.

## Setup in Android Studio
1. Add `GEMINI_API_KEY=your_key` to `gradle.properties`.
2. Place your Firebase `google-services.json` inside `app/`.
3. Place MediaPipe `hand_landmarker.task` and `face_landmarker.task` in `app/src/main/assets/` for touchless vision.
4. Sync Gradle and run on Android 8.0+ (API 26+).
