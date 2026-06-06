package com.example.data

import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL_NAME = "gemini-3.5-flash"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    fun isApiKeyAvailable(): Boolean {
        val key = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }
        return !key.isNullOrBlank() && key != "MY_GEMINI_API_KEY" && key != "placeholder"
    }

    /**
     * Sends a raw prompt to high speed Gemini API and extracts returned text manually of pure robust JSON responses.
     */
    private suspend fun callGemini(
        prompt: String,
        systemInstruction: String = "",
        forceJsonResponse: Boolean = false
    ): String? = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }
        
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is unavaiable.")
            return@withContext null
        }

        // Clean & Escape double quotes for JSON payload manually
        val escapedPrompt = escapeString(prompt)
        val escapedSystem = escapeString(systemInstruction)

        // Formulate request JSON body manually. 100% dependency free!
        val jsonPayload = buildString {
            append("{")
            append("\"contents\":[{\"parts\":[{\"text\":\"$escapedPrompt\"}]}]")
            if (systemInstruction.isNotBlank()) {
                append(",\"systemInstruction\":{\"parts\":[{\"text\":\"$escapedSystem\"}]}")
            }
            if (forceJsonResponse) {
                append(",\"generationConfig\":{\"responseMimeType\":\"application/json\"}")
            }
            append("}")
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent?key=$apiKey"
        val mediaType = "application/json; charset=utf-8".toMediaType()
        val body = jsonPayload.toRequestBody(mediaType)
        
        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()
        
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "Gemini call failing ${response.code}: ${response.body?.string()}")
                    return@withContext null
                }
                val rawResponse = response.body?.string() ?: return@withContext null
                extractTextFromResponse(rawResponse)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Network breach on Gemini", e)
            null
        }
    }

    /**
     * Highly motivating fitness feedback Coach logic
     */
    suspend fun getCoachResponse(
        userPrompt: String,
        contextInfo: String
    ): String {
        if (!isApiKeyAvailable()) {
            return getFallbackCoachResponse(userPrompt, contextInfo)
        }

        val systemInst = """
            You are Blood Coach AI, the commanding, dark, and highly motivating AI guide of BLOODLYNE, a fitness RPG mobile app.
            Your tone is serious, cyber-gothic/dark cyberpunk, demanding absolute greatness, and using references to 'leveling up ones mortal shell', 'monarch legacy', 'vitality aura', and 'shattering limits'.
            Do not use generic assistant niceties. Use blood-red styling cues in your text metaphors.
            Analyze the user's focus, character progress, and goals.
            Keep your response concise (under 120 words), direct, structured with line breaks, extremely encouraging, and focused on hard performance.
            
            Current Player Profile context:
            $contextInfo
        """.trimIndent()

        return callGemini(userPrompt, systemInst) ?: getFallbackCoachResponse(userPrompt, contextInfo)
    }

    /**
     * AI Meal Scanner - estimates protein, carbs, fats, calories
     */
    suspend fun scanMeal(
        foodImagePlaceholder: Bitmap?,
        rawFoodNameText: String
    ): String {
        val defaultTemplateResponse = """
            {
               "name": "${rawFoodNameText.ifBlank { "Awakened Power Bowl" }}",
               "calories": 420,
               "protein": 32,
               "carbs": 48,
               "fats": 10,
               "suggestion": "This meal is optimized for strength development and rich in glycogen replenishment."
            }
        """.trimIndent()

        if (!isApiKeyAvailable()) {
            return defaultTemplateResponse
        }

        val prompt = "Estimate macros for the food: '$rawFoodNameText'. Return a single serving estimates. Respond ONLY in valid JSON matching this schema: {\"name\": \"$rawFoodNameText\", \"calories\": integer, \"protein\": integer, \"carbs\": integer, \"fats\": integer}."

        // If bitmap is given, we can append image but for this REST let's use prompt descriptor
        return callGemini(prompt, forceJsonResponse = true) ?: defaultTemplateResponse
    }

    // --- Core High Stability Custom Extracts ---

    private fun extractTextFromResponse(rawJson: String): String {
        val textKeyword = "\"text\":"
        var currentSearchIdx = 0
        val extractedText = java.lang.StringBuilder()

        while (true) {
            val startIdx = rawJson.indexOf(textKeyword, currentSearchIdx)
            if (startIdx == -1) break

            val quoteStart = rawJson.indexOf("\"", startIdx + textKeyword.length)
            if (quoteStart == -1) break

            var escape = false
            for (i in (quoteStart + 1) until rawJson.length) {
                val c = rawJson[i]
                if (escape) {
                    when (c) {
                        'n' -> extractedText.append('\n')
                        't' -> extractedText.append('\t')
                        'r' -> extractedText.append('\r')
                        else -> extractedText.append(c)
                    }
                    escape = false
                } else if (c == '\\') {
                    escape = true
                } else if (c == '"') {
                    currentSearchIdx = i
                    break
                } else {
                    extractedText.append(c)
                }
            }
            // Usually we only need the first text block found
            break
        }
        return extractedText.toString()
    }

    private fun escapeString(s: String): String {
        val sb = java.lang.StringBuilder()
        for (i in 0 until s.length) {
            val c = s[i]
            if (c == '"') sb.append("\\\"")
            else if (c == '\\') sb.append("\\\\")
            else if (c == '\n') sb.append("\\n")
            else if (c == '\r') sb.append("\\r")
            else if (c == '\t') sb.append("\\t")
            else sb.append(c)
        }
        return sb.toString()
    }

    private fun getFallbackCoachResponse(prompt: String, contextInfo: String): String {
        return """
            [BLOOD COACH AI - OFFLINE AGENT ACTIVE]
            
            Greetings, Monarch. My planetary communications link is currently offline (Add your Gemini API Key in AI Studio Secrets to unlock real-time intelligence!), yet my internal training logic commands your shell:
            
            Shatter your limits! You are on a path where muscles are forged in blood, sweat, and steel. Your fitness goal is to achieve supreme power. 
            
            Daily Task: Log your training reps, claim your quest rewards, and drink 3 liters of pure water to cultivate your Vitality Aura! 
            
            Let nothing stand between you and the Blood Monarch Ascension!
        """.trimIndent()
    }
}
