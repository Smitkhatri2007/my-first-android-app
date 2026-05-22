package com.smit.financeai.ui.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smit.financeai.BuildConfig
import com.smit.financeai.data.model.Budget
import com.smit.financeai.data.model.Goal
import com.smit.financeai.data.model.GroqMessage
import com.smit.financeai.data.model.GroqRequest
import com.smit.financeai.data.model.Transaction
import com.smit.financeai.data.repository.BudgetRepository
import com.smit.financeai.data.repository.GoalRepository
import com.smit.financeai.data.repository.TransactionRepository
import com.smit.financeai.network.RetrofitClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.*

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class AiUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage("Hello! I'm FinanceAI, powered by Groq. How can I assist with your finances today?", isUser = false)
    ),
    val isLoading: Boolean = false
)

class AiViewModel(
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val goalRepository: GoalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiUiState())
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    private var chatJob: Job? = null

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        chatJob?.cancel()
        val userMessage = ChatMessage(text, isUser = true)
        _uiState.update { it.copy(messages = it.messages + userMessage, isLoading = true) }

        chatJob = viewModelScope.launch {
            try {
                val transactions = transactionRepository.allTransactions.first().take(5)
                val context = "User financial data: ${transactions.joinToString { "${it.description}: ₹${it.amount}" }}"
                
                val messages = mutableListOf<GroqMessage>()
                messages.add(GroqMessage("system", "You are a helpful personal finance assistant. Use Indian Rupee (₹). Context: $context"))
                
                // Add chat history
                _uiState.value.messages.takeLast(6).dropLast(1).forEach {
                    messages.add(GroqMessage(if (it.isUser) "user" else "assistant", it.text))
                }
                messages.add(GroqMessage("user", text))

                val request = GroqRequest(
                    model = "auto", // Using auto-select model for Unified API
                    messages = messages
                )

                val response = RetrofitClient.groqApiService.getChatCompletion(
                    apiKey = "Bearer ${BuildConfig.GROQ_API_KEY}",
                    request = request
                )

                if (response.isSuccessful) {
                    val aiText = response.body()?.choices?.firstOrNull()?.message?.content ?: "No response from Groq."
                    _uiState.update { it.copy(messages = it.messages + ChatMessage(aiText, isUser = false), isLoading = false) }
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    _uiState.update { it.copy(messages = it.messages + ChatMessage("Error: $errorBody", isUser = false), isLoading = false) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(messages = it.messages + ChatMessage("Error: ${e.message}", isUser = false), isLoading = false) }
            }
        }
    }
}

class AiViewModelFactory(
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val goalRepository: GoalRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AiViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AiViewModel(transactionRepository, budgetRepository, goalRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
