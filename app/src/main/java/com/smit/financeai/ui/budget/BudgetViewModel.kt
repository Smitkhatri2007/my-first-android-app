package com.smit.financeai.ui.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smit.financeai.network.RetrofitClient
import com.smit.financeai.data.model.GroqMessage
import com.smit.financeai.data.model.GroqRequest
import com.smit.financeai.BuildConfig
import com.smit.financeai.data.model.Budget
import com.smit.financeai.data.model.Category
import com.smit.financeai.data.repository.BudgetRepository
import com.smit.financeai.data.repository.TransactionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class BudgetViewModel(
    private val budgetRepository: BudgetRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()


    init {
        loadBudgetData()
    }

    private fun loadBudgetData() {
        val calendar = Calendar.getInstance()
        val month = calendar.get(Calendar.MONTH)
        val year = calendar.get(Calendar.YEAR)

        combine(
            budgetRepository.getBudgetsForMonth(month, year),
            transactionRepository.allTransactions
        ) { budgets, transactions ->
            val budgetItems = budgets.map { budget ->
                val spent = transactions
                    .filter { 
                        val cal = Calendar.getInstance().apply { timeInMillis = it.date }
                        cal.get(Calendar.MONTH) == month && cal.get(Calendar.YEAR) == year && it.category == budget.category
                    }
                    .sumOf { it.amount }
                
                BudgetItem(budget, spent)
            }
            _uiState.update { it.copy(budgets = budgetItems, isLoading = false) }
        }.launchIn(viewModelScope)
    }

    fun addBudget(category: Category, amount: Double) {
        val calendar = Calendar.getInstance()
        val month = calendar.get(Calendar.MONTH)
        val year = calendar.get(Calendar.YEAR)
        
        viewModelScope.launch {
            val budget = Budget(category = category, limitAmount = amount, month = month, year = year)
            budgetRepository.insertBudget(budget)
        }
    }

    fun getAiSuggestions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAiLoading = true) }
            try {
                val transactions = transactionRepository.allTransactions.first()
                val recentTransactions = transactions.take(50).joinToString("\n") { 
                    "${it.category}: ${it.amount} [${it.description}]"
                }

                val messages = listOf(
                    GroqMessage("system", "You are a financial advisor. Based on the user's recent transactions, suggest monthly budget limits for each category. Format: CATEGORY: AMOUNT. Only include categories with suggestions. Use INR (₹)."),
                    GroqMessage("user", "Recent Transactions:\n$recentTransactions")
                )

                val request = GroqRequest(
                    model = "auto",
                    messages = messages,
                    temperature = 0.5
                )

                val response = RetrofitClient.groqApiService.getChatCompletion(
                    apiKey = "Bearer ${BuildConfig.GROQ_API_KEY}",
                    request = request
                )

                if (response.isSuccessful) {
                    val suggestions = response.body()?.choices?.firstOrNull()?.message?.content ?: "No suggestions available."
                    _uiState.update { it.copy(aiSuggestion = suggestions, isAiLoading = false) }
                } else {
                    _uiState.update { it.copy(isAiLoading = false) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(aiSuggestion = "Error getting suggestions: ${e.message}", isAiLoading = false) }
            }
        }
    }
    
    fun clearSuggestion() {
        _uiState.update { it.copy(aiSuggestion = null) }
    }
}

data class BudgetItem(
    val budget: Budget,
    val spent: Double
) {
    val progress: Float
        get() = if (budget.limitAmount > 0) (spent / budget.limitAmount).toFloat() else 0f
}

data class BudgetUiState(
    val budgets: List<BudgetItem> = emptyList(),
    val isLoading: Boolean = true,
    val isAiLoading: Boolean = false,
    val aiSuggestion: String? = null
)

class BudgetViewModelFactory(
    private val budgetRepository: BudgetRepository,
    private val transactionRepository: TransactionRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BudgetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BudgetViewModel(budgetRepository, transactionRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
