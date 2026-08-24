package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private val CANDIDATE_MODELS = listOf(
        "gemini-2.5-flash",
        "gemini-2.0-flash",
        "gemini-1.5-flash",
        "gemini-2.5-pro"
    )
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun generateContent(
        systemInstruction: String,
        prompt: String
    ): String? = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            Log.d(TAG, "Gemini API key is not configured or is placeholder, using local intelligent engine")
            return@withContext null
        }

        val root = JSONObject()

        // System instruction
        val sysInstructionObj = JSONObject()
        val sysPartsArray = JSONArray().put(JSONObject().put("text", systemInstruction))
        sysInstructionObj.put("parts", sysPartsArray)
        root.put("systemInstruction", sysInstructionObj)

        // Contents
        val contentsArray = JSONArray()
        val userContent = JSONObject()
        val partsArray = JSONArray().put(JSONObject().put("text", prompt))
        userContent.put("parts", partsArray)
        contentsArray.put(userContent)
        root.put("contents", contentsArray)

        // Generation config
        val genConfig = JSONObject()
        genConfig.put("temperature", 0.8)
        genConfig.put("topP", 0.95)
        root.put("generationConfig", genConfig)

        val requestBody = root.toString().toRequestBody("application/json".toMediaType())

        // Try candidate models in order until one succeeds
        for (model in CANDIDATE_MODELS) {
            try {
                val url = "$BASE_URL/$model:generateContent?key=$apiKey"
                val request = Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()

                if (response.isSuccessful && !responseBody.isNullOrBlank()) {
                    val responseJson = JSONObject(responseBody)
                    val candidates = responseJson.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val candidate = candidates.getJSONObject(0)
                        val content = candidate.optJSONObject("content")
                        val parts = content?.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val text = parts.getJSONObject(0).optString("text", "").trim()
                            if (text.isNotBlank()) {
                                return@withContext text
                            }
                        }
                    }
                } else {
                    Log.w(TAG, "Model $model returned code: ${response.code}, body: $responseBody")
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error calling model $model: ${e.message}")
            }
        }
        null
    }
}

