package com.entrion.jarvis.domain.intent

import com.entrion.jarvis.domain.model.ContextualInterface
import com.entrion.jarvis.domain.model.JarvisAction

/**
 * Separates natural language intent interpretation from the UI layer.
 * Fast local deterministic routing runs first for instant UI transitions,
 * while complex conversational queries route to Gemini.
 */
class IntentInterpreter {

    fun parseLocalIntent(rawInput: String): JarvisAction? {
        val text = rawInput.trim().lowercase()
        if (text.isEmpty()) return null

        return when {
            text.contains("stop") || text.contains("cancel") || text.contains("quiet") ->
                JarvisAction.InterruptOperation

            text.contains("home") || text.contains("close workspace") || text.contains("go back") ->
                JarvisAction.ReturnHome

            text.contains("research") ->
                JarvisAction.OpenInterface(
                    target = ContextualInterface.ResearchWorkspace(),
                    spokenConfirmation = "Opening your research workspace."
                )

            text.contains("entrion") ->
                JarvisAction.OpenInterface(
                    target = ContextualInterface.EntrionProjectWorkspace(),
                    spokenConfirmation = "Launching the Entrion project workspace."
                )

            text.contains("system") || text.contains("battery") || text.contains("status") ->
                JarvisAction.OpenInterface(
                    target = ContextualInterface.SystemStatus,
                    spokenConfirmation = "Displaying live system diagnostics."
                )

            text.contains("music") || text.contains("audio") || text.contains("player") ->
                JarvisAction.OpenInterface(
                    target = ContextualInterface.MusicControls(),
                    spokenConfirmation = "Opening music controls."
                )

            text.contains("weather") ->
                JarvisAction.OpenInterface(
                    target = ContextualInterface.Weather(),
                    spokenConfirmation = "Showing weather telemetry."
                )

            text.contains("camera") ->
                JarvisAction.RequiresPermission(
                    permission = android.Manifest.permission.CAMERA,
                    target = ContextualInterface.CameraInterface
                )

            text.contains("gesture") || text.contains("touchless") || text.contains("face") ->
                JarvisAction.OpenInterface(
                    target = ContextualInterface.TouchlessSettings,
                    spokenConfirmation = "Opening touchless interaction controls."
                )

            text.contains("conversation") || text.contains("history") || text.contains("chat") ->
                JarvisAction.OpenInterface(
                    target = ContextualInterface.Conversation,
                    spokenConfirmation = "Opening conversation interface."
                )

            else -> null
        }
    }
}
