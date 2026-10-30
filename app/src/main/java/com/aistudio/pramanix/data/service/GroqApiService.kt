package com.aistudio.pramanix.data.service

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class GroqApiService(context: Context) {
    private val prefs = context.getSharedPreferences("pramanix_groq_prefs", Context.MODE_PRIVATE)
    companion object {
        const val PREF_KEY_GROQ_API_KEY = "groq_api_key"
        const val PREF_KEY_GROQ_MODEL = "groq_model"
        const val DEFAULT_MODEL = "llama-3.3-70b-versatile"
        const val FAST_MODEL = "llama-3.1-8b-instant"
        private const val ENDPOINT = "https://api.groq.com/openai/v1/chat/completions"
    }
    private fun encryptionKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val alias = "pramanix_groq_key_v2"
        (store.getKey(alias, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
        }.generateKey()
    }
    fun getApiKey(): String {
        val legacy = prefs.getString(PREF_KEY_GROQ_API_KEY, "").orEmpty()
        if (legacy.isNotBlank()) { setApiKey(legacy); return legacy.trim() }
        return runCatching {
            val encrypted = prefs.getString("encrypted_key", null) ?: return ""
            val iv = Base64.decode(prefs.getString("key_iv", ""), Base64.NO_WRAP)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, encryptionKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(Base64.decode(encrypted, Base64.NO_WRAP)), Charsets.UTF_8)
        }.getOrDefault("")
    }
    fun setApiKey(apiKey: String) {
        if (apiKey.isBlank()) { prefs.edit().remove(PREF_KEY_GROQ_API_KEY).remove("encrypted_key").remove("key_iv").apply(); return }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, encryptionKey())
        prefs.edit().remove(PREF_KEY_GROQ_API_KEY)
            .putString("encrypted_key", Base64.encodeToString(cipher.doFinal(apiKey.trim().toByteArray(Charsets.UTF_8)), Base64.NO_WRAP))
            .putString("key_iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP)).apply()
    }
    fun getSelectedModel(): String = prefs.getString(PREF_KEY_GROQ_MODEL, DEFAULT_MODEL)?.takeIf { it in listOf(DEFAULT_MODEL, FAST_MODEL) } ?: DEFAULT_MODEL
    fun setSelectedModel(model: String) { require(model in listOf(DEFAULT_MODEL, FAST_MODEL)); prefs.edit().putString(PREF_KEY_GROQ_MODEL, model).apply() }
    fun isConfigured(): Boolean = getApiKey().isNotBlank()

    private suspend fun request(apiKey: String, payload: JSONObject): String = withContext(Dispatchers.IO) {
        require(apiKey.isNotBlank()) { "Connect your Groq key in Settings to run the agent." }
        val conn = URL(ENDPOINT).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"; conn.connectTimeout = 15000; conn.readTimeout = 45000; conn.doOutput = true
            conn.setRequestProperty("Authorization", "Bearer $apiKey")
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conn.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(payload.toString()) }
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException(when(code) { 401 -> "Groq rejected the key. Update it in Settings."; 429 -> "Groq rate limit reached. Wait a moment and retry."; else -> "Groq returned HTTP $code. Check model access and retry." })
            val data = conn.inputStream.bufferedReader(Charsets.UTF_8).use { JSONObject(it.readText()) }
            currentCoroutineContext().ensureActive()
            val content = data.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
            require(content.isNotBlank()) { "The model returned an empty response." }; content
        } finally { conn.disconnect() }
    }
    suspend fun generateChat(systemPrompt: String, userPrompt: String, temperature: Double = 0.3, maxTokens: Int = 4000, history: List<Pair<String, String>> = emptyList()): Result<String> {
        return try {
            val messages = JSONArray()
            if (systemPrompt.isNotBlank()) messages.put(JSONObject().put("role", "system").put("content", systemPrompt))
            history.takeLast(23).forEach { (role, content) -> require(role in listOf("user", "assistant")); messages.put(JSONObject().put("role", role).put("content", content)) }
            if (userPrompt.isNotBlank()) messages.put(JSONObject().put("role", "user").put("content", userPrompt))
            Result.success(request(getApiKey(), JSONObject().put("model", getSelectedModel()).put("messages", messages).put("temperature", temperature).put("max_tokens", maxTokens)))
        } catch (e: CancellationException) { throw e } catch(e: Exception) { Result.failure(e) }
    }
    suspend fun testConnection(testKey: String): Result<Long> {
        val started = System.nanoTime()
        return try {
            request(testKey.trim(), JSONObject().put("model", getSelectedModel()).put("max_tokens", 10).put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", "Reply OK."))))
            Result.success((System.nanoTime() - started) / 1000000)
        } catch(e: CancellationException) { throw e } catch(e: Exception) { Result.failure(e) }
    }
}
