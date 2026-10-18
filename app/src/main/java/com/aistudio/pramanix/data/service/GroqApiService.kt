package com.aistudio.pramanix.data.service

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class GroqApiService(private val context: Context) {

    private val prefs = context.getSharedPreferences("pramanix_groq_prefs", Context.MODE_PRIVATE)

    companion object {
        const val PREF_KEY_GROQ_API_KEY = "groq_api_key"
        const val PREF_KEY_GROQ_MODEL = "groq_model"
        const val DEFAULT_MODEL = "llama-3.3-70b-versatile"
        const val FAST_MODEL = "llama-3.1-8b-instant"
        private const val GROQ_ENDPOINT = "https://api.groq.com/openai/v1/chat/completions"
        private const val TAG = "GroqApiService"
    }

    fun getApiKey(): String {
        return prefs.getString(PREF_KEY_GROQ_API_KEY, "")?.trim() ?: ""
    }

    fun setApiKey(apiKey: String) {
        prefs.edit().putString(PREF_KEY_GROQ_API_KEY, apiKey.trim()).apply()
    }

    fun getSelectedModel(): String {
        return prefs.getString(PREF_KEY_GROQ_MODEL, DEFAULT_MODEL) ?: DEFAULT_MODEL
    }

    fun setSelectedModel(model: String) {
        prefs.edit().putString(PREF_KEY_GROQ_MODEL, model).apply()
    }

    fun isConfigured(): Boolean {
        return getApiKey().isNotEmpty()
    }

    suspend fun generateChat(
        systemPrompt: String,
        userPrompt: String,
        temperature: Double = 0.7,
        maxTokens: Int = 1500
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isEmpty()) {
            return@withContext Result.failure(
                IllegalStateException("Groq API key not configured. Please tap '⚡ Groq AI' in the header to enter your API key.")
            )
        }

        try {
            val url = URL(GROQ_ENDPOINT)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
                connectTimeout = 15000
                readTimeout = 30000
                doOutput = true
            }

            val payload = JSONObject().apply {
                put("model", getSelectedModel())
                put("temperature", temperature)
                put("max_tokens", maxTokens)

                val messages = JSONArray().apply {
                    if (systemPrompt.isNotEmpty()) {
                        put(JSONObject().apply {
                            put("role", "system")
                            put("content", systemPrompt)
                        })
                    }
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", userPrompt)
                    })
                }
                put("messages", messages)
            }

            OutputStreamWriter(conn.outputStream).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val responseCode = conn.responseCode
            if (responseCode in 200..299) {
                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                val responseStr = reader.use { it.readText() }
                val json = JSONObject(responseStr)
                val choices = json.getJSONArray("choices")
                if (choices.length() > 0) {
                    val message = choices.getJSONObject(0).getJSONObject("message")
                    val content = message.getString("content")
                    Result.success(content)
                } else {
                    Result.failure(Exception("Empty choices in Groq response"))
                }
            } else {
                val errorStream = conn.errorStream ?: conn.inputStream
                val errorMsg = BufferedReader(InputStreamReader(errorStream)).use { it.readText() }
                Log.e(TAG, "Groq HTTP Error $responseCode: $errorMsg")
                val parsedMsg = try {
                    JSONObject(errorMsg).getJSONObject("error").getString("message")
                } catch (e: Exception) {
                    "HTTP $responseCode: $errorMsg"
                }
                Result.failure(Exception("Groq Error ($responseCode): $parsedMsg"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Groq request failed", e)
            Result.failure(e)
        }
    }

    suspend fun testConnection(testKey: String): Result<Long> = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        try {
            val url = URL(GROQ_ENDPOINT)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Authorization", "Bearer ${testKey.trim()}")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
                connectTimeout = 8000
                readTimeout = 10000
                doOutput = true
            }

            val payload = JSONObject().apply {
                put("model", FAST_MODEL)
                put("max_tokens", 10)
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", "ping")
                    })
                })
            }

            OutputStreamWriter(conn.outputStream).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val code = conn.responseCode
            val latency = System.currentTimeMillis() - startTime
            if (code in 200..299) {
                Result.success(latency)
            } else {
                val errorStream = conn.errorStream ?: conn.inputStream
                val errorMsg = BufferedReader(InputStreamReader(errorStream)).use { it.readText() }
                val parsed = try {
                    JSONObject(errorMsg).getJSONObject("error").getString("message")
                } catch (e: Exception) {
                    "HTTP $code: $errorMsg"
                }
                Result.failure(Exception(parsed))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
