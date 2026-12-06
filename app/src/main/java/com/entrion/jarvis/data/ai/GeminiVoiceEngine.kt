package com.entrion.jarvis.data.ai

import com.entrion.jarvis.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiVoiceEngine {

    private val model: GenerativeModel? by lazy {
        val key = BuildConfig.GEMINI_API_KEY
        if (key.isBlank()) null
        else GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = key,
            systemInstruction = content {
                text(
                    "You are Jarvis of Entrion, an intelligent personal AI operating system. " +
                    "Respond concisely, clearly, and naturally for voice playback. " +
                    "Never claim an action succeeded unless confirmed by the system."
                )
            }
        )
    }

    suspend fun generateResponse(prompt: String): Result<String> = withContext(Dispatchers.IO) {
        val activeModel = model ?: return@withContext Result.failure(
            IllegalStateException("GEMINI_API_KEY is not configured in gradle.properties.")
        )
        runCatching {
            val response = activeModel.generateContent(prompt)
            response.text?.trim() ?: throw IllegalStateException("Empty response from Gemini.")
        }
    }
}
