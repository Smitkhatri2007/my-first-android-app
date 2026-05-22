package com.smit.financeai.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smit.financeai.network.RetrofitClient
import com.smit.financeai.data.model.GroqMessage
import com.smit.financeai.data.model.GroqRequest
import com.smit.financeai.BuildConfig
import com.smit.financeai.data.model.Category
import com.smit.financeai.data.model.Transaction
import com.smit.financeai.data.model.TransactionType
import com.smit.financeai.data.repository.TransactionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TransactionsViewModel(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionsUiState())
    val uiState: StateFlow<TransactionsUiState> = _uiState.asStateFlow()


    init {
        loadTransactions()
    }

    private fun loadTransactions() {
        transactionRepository.allTransactions
            .onEach { transactions ->
                val sortedTransactions = transactions.sortedByDescending { it.date }
                _uiState.update { it.copy(transactions = sortedTransactions, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    fun addTransaction(
        amount: Double,
        category: Category,
        description: String,
        type: TransactionType,
        date: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            val transaction = Transaction(
                amount = amount,
                category = category,
                description = description,
                date = date,
                type = type
            )
            transactionRepository.insertTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transaction)
        }
    }

    fun autoCategorize(description: String, onResult: (Category) -> Unit) {
        if (description.isBlank()) return
        
        viewModelScope.launch {
            try {
                val messages = listOf(
                    GroqMessage("system", "You are a transaction categorization expert. Return ONLY the category name in uppercase."),
                    GroqMessage("user", "Categories: ${Category.entries.joinToString { it.name }}\nDescription: \"$description\"")
                )

                val request = GroqRequest(
                    model = "auto",
                    messages = messages,
                    temperature = 0.0
                )

                val response = RetrofitClient.groqApiService.getChatCompletion(
                    apiKey = "Bearer ${BuildConfig.GROQ_API_KEY}",
                    request = request
                )

                if (response.isSuccessful) {
                    val categoryName = response.body()?.choices?.firstOrNull()?.message?.content?.trim()?.uppercase()
                    val category = Category.entries.find { it.name == categoryName } ?: Category.OTHER
                    onResult(category)
                } else {
                    onResult(Category.OTHER)
                }
            } catch (e: Exception) {
                onResult(Category.OTHER)
            }
        }
    }
}

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class TransactionsViewModelFactory(
    private val repository: TransactionRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransactionsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TransactionsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
