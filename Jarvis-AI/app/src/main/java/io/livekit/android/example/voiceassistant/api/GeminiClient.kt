package io.livekit.android.example.voiceassistant.api

import android.content.Context
import io.livekit.android.example.voiceassistant.utils.ApiKeyStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

object GeminiClient {
    private val JSON = "application/json; charset=utf-8".toMediaType()

    private fun buildClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor()
        logging.level = HttpLoggingInterceptor.Level.BASIC
        return OkHttpClient.Builder()
            .callTimeout(30, TimeUnit.SECONDS)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    suspend fun queryText(ctx: Context, prompt: String): String = withContext(Dispatchers.IO) {
        val client = buildClient()

        // Try backend proxy first (emulator default to 10.0.2.2:8000)
        val endpoint = "http://10.0.2.2:8000/proxy/generate"
        val payload = "{\"prompt\":\"${prompt.replace("\"", "\\\"")}\"}"

        val body = payload.toRequestBody(JSON)
        val req = Request.Builder()
            .url(endpoint)
            .post(body)
            .addHeader("Content-Type", "application/json")
            .build()

        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                return@withContext "Error from backend proxy: ${resp.code}"
            }
            // Expect JSON { "text": "..." } or raw text
            val txt = resp.body?.string() ?: ""
            return@withContext txt
        }
    }

    // Blocking variant for callers that prefer a synchronous call on a background thread
    fun queryTextSync(ctx: Context, prompt: String): String {
        val client = buildClient()
        val endpoint = "http://10.0.2.2:8000/proxy/generate"
        val payload = "{\"prompt\":\"${prompt.replace("\"", "\\\"")}\"}"
        val body = payload.toRequestBody(JSON)
        val req = Request.Builder()
            .url(endpoint)
            .post(body)
            .addHeader("Content-Type", "application/json")
            .build()

        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                return "Error from backend proxy: ${resp.code}"
            }
            return resp.body?.string() ?: "Empty response from backend"
        }
    }
}
