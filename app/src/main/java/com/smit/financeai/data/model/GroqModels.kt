package com.smit.financeai.data.model

import com.google.gson.annotations.SerializedName

data class GroqRequest(
    val model: String? = null,
    val messages: List<GroqMessage>,
    val temperature: Double = 1.0,
    @SerializedName("max_tokens") val maxTokens: Int = 8192,
    @SerializedName("top_p") val topP: Double = 1.0,
    val stream: Boolean = false
)

data class GroqMessage(
    val role: String,
    val content: String
)

data class GroqResponse(
    val id: String,
    @SerializedName("object") val obj: String,
    val created: Long,
    val model: String,
    val choices: List<GroqChoice>,
    val usage: GroqUsage?
)

data class GroqChoice(
    val index: Int,
    val message: GroqMessage?,
    val delta: GroqDelta?,
    @SerializedName("finish_reason") val finishReason: String?
)

data class GroqDelta(
    val content: String?
)

data class GroqUsage(
    @SerializedName("prompt_tokens") val promptTokens: Int,
    @SerializedName("completion_tokens") val completionTokens: Int,
    @SerializedName("total_tokens") val totalTokens: Int
)
