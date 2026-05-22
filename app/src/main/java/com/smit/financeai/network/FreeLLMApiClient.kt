package com.smit.financeai.network

import com.smit.financeai.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

/**
 * FreeLLMApiClient — Kotlin + Coroutines
 * Talks to your local FreeLLMAPI proxy (OpenAI-compatible).
 */
object FreeLLMApiClient {

    private const val BASE_URL = "http://192.168.31.166:3001/v1"
    private val API_KEY = "freellmapi-e91a6c057c66ee228d664c7ebc2c27bec7204ffa08772e55"

    /**
     * Send a message and get a reply.
     */
    suspend fun chat(
        userMessage: String,
        model: String = "auto"
    ): String = withContext(Dispatchers.IO) {

        val body = JSONObject().apply {
            put("model", model)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", userMessage)
                })
            })
        }

        val response = post("/chat/completions", body.toString())

        val json    = JSONObject(response)
        val message = json.getJSONArray("choices")
                         .getJSONObject(0)
                         .getJSONObject("message")
        message.getString("content").trim()
    }

    /**
     * Multi-turn chat — pass the full conversation history.
     */
    suspend fun chatWithHistory(
        messages: List<Pair<String, String>>,
        model: String = "auto"
    ): String = withContext(Dispatchers.IO) {

        val messagesArray = JSONArray().apply {
            messages.forEach { (role, content) ->
                put(JSONObject().apply {
                    put("role", role)
                    put("content", content)
                })
            }
        }

        val body = JSONObject().apply {
            put("model", model)
            put("messages", messagesArray)
        }

        val response = post("/chat/completions", body.toString())

        val json    = JSONObject(response)
        val message = json.getJSONArray("choices")
                         .getJSONObject(0)
                         .getJSONObject("message")
        message.getString("content").trim()
    }

    private fun post(path: String, jsonBody: String): String {
        val conn = openConnection(path, "POST")
        conn.doOutput = true
        conn.outputStream.use { it.write(jsonBody.toByteArray(StandardCharsets.UTF_8)) }
        return readResponse(conn)
    }

    private fun openConnection(path: String, method: String): HttpURLConnection {
        val conn = (URL("$BASE_URL$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $API_KEY")
            connectTimeout = 30_000
            readTimeout    = 60_000
        }
        return conn
    }

    private fun readResponse(conn: HttpURLConnection): String {
        val status = conn.responseCode
        val stream = if (status in 200..299) conn.inputStream else conn.errorStream
        val body   = BufferedReader(InputStreamReader(stream, StandardCharsets.UTF_8))
                         .use { it.readText() }

        if (status !in 200..299) {
            throw Exception("HTTP $status: $body")
        }
        return body
    }
}
