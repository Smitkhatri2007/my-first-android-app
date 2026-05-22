package com.smit.financeai.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smit.financeai.BuildConfig
import com.smit.financeai.data.model.Category
import com.smit.financeai.data.model.GroqMessage
import com.smit.financeai.data.model.GroqRequest
import com.smit.financeai.data.model.Transaction
import com.smit.financeai.data.model.TransactionType
import com.smit.financeai.data.repository.TransactionRepository
import com.smit.financeai.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DashboardViewModel(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        transactionRepository.allTransactions
            .onEach { transactions ->
                val totalBalance = transactions.sumOf {
                    if (it.type == TransactionType.INCOME) it.amount else -it.amount
                }

                val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
                val currentYear = Calendar.getInstance().get(Calendar.YEAR)

                val monthTransactions = transactions.filter {
                    val cal = Calendar.getInstance().apply { timeInMillis = it.date }
                    cal.get(Calendar.MONTH) == currentMonth && cal.get(Calendar.YEAR) == currentYear
                }

                val monthlyIncome = monthTransactions
                    .filter { it.type == TransactionType.INCOME }
                    .sumOf { it.amount }

                val monthlyExpenses = monthTransactions
                    .filter { it.type == TransactionType.EXPENSE }
                    .sumOf { it.amount }

                val recentTransactions = transactions
                    .sortedByDescending { it.date }
                    .take(5)

                val categorySpending = monthTransactions
                    .filter { it.type == TransactionType.EXPENSE }
                    .groupBy { it.category }
                    .mapValues { entry -> entry.value.sumOf { it.amount } }

                val safeToSpend = (monthlyIncome * 0.7) - monthlyExpenses

                _uiState.update {
                    it.copy(
                        totalBalance = totalBalance,
                        monthlyIncome = monthlyIncome,
                        monthlyExpenses = monthlyExpenses,
                        recentTransactions = recentTransactions,
                        categorySpending = categorySpending,
                        dailyTrend = buildDailyTrend(transactions),
                        weeklyTrend = buildWeeklyTrend(transactions),
                        monthlyTrend = buildMonthlyTrend(transactions),
                        yearlyTrend = buildYearlyTrend(transactions),
                        isLoading = false,
                        error = null,
                        safeToSpend = if (safeToSpend > 0) safeToSpend else 0.0
                    )
                }

                if (
                    transactions.isNotEmpty() &&
                    _uiState.value.aiInsight == "Keep track of your spending to see AI-powered insights here!" &&
                    !_uiState.value.isAiInsightLoading
                ) {
                    fetchAiInsight(transactions)
                }
            }
            .catch { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = throwable.message ?: "Failed to load dashboard data"
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun refreshAiInsight() {
        viewModelScope.launch {
            val transactions = transactionRepository.allTransactions.first().sortedByDescending { it.date }.take(30)
            if (transactions.isNotEmpty()) {
                fetchAiInsight(transactions)
            }
        }
    }

    private fun fetchAiInsight(transactions: List<Transaction>) {
        _uiState.update { it.copy(isAiInsightLoading = true) }
        viewModelScope.launch {
            try {
                val recentData = transactions
                    .sortedByDescending { it.date }
                    .take(20)
                    .joinToString("\n") {
                        "${it.type}: ${it.amount} [${it.category.displayName}]"
                    }

                val messages = listOf(
                    GroqMessage(
                        "system",
                        "You are a witty financial advisor. Provide a single, punchy, helpful financial insight (max 2 sentences) based on the transactions. Use INR (₹)."
                    ),
                    GroqMessage("user", "Recent Transactions:\n$recentData")
                )

                val request = GroqRequest(
                    model = null,
                    messages = messages,
                    temperature = 0.7
                )

                val response = RetrofitClient.groqApiService.getChatCompletion(
                    apiKey = "Bearer ${BuildConfig.GROQ_API_KEY}",
                    request = request
                )

                if (response.isSuccessful) {
                    val insight = response.body()
                        ?.choices
                        ?.firstOrNull()
                        ?.message
                        ?.content
                        ?.trim()
                        .orEmpty()
                        .ifEmpty { _uiState.value.aiInsight }

                    _uiState.update { it.copy(aiInsight = insight, isAiInsightLoading = false) }
                } else {
                    _uiState.update { it.copy(isAiInsightLoading = false) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isAiInsightLoading = false) }
            }
        }
    }

    private fun buildDailyTrend(transactions: List<Transaction>, days: Int = 7): List<TrendDataPoint> {
        val formatter = SimpleDateFormat("d MMM", Locale("en", "IN"))
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return (days - 1 downTo 0).map { offset ->
            val start = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val end = (start.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, 1)
                add(Calendar.MILLISECOND, -1)
            }
            val dayTransactions = transactions.filter { it.date in start.timeInMillis..end.timeInMillis }
            TrendDataPoint(
                label = formatter.format(start.time),
                income = dayTransactions.sumByType(TransactionType.INCOME),
                expense = dayTransactions.sumByType(TransactionType.EXPENSE)
            )
        }
    }

    private fun buildWeeklyTrend(transactions: List<Transaction>, weeks: Int = 6): List<TrendDataPoint> {
        val currentWeekStart = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
        }

        return (weeks - 1 downTo 0).map { offset ->
            val weekStart = (currentWeekStart.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, -offset) }
            val weekEnd = (weekStart.clone() as Calendar).apply {
                add(Calendar.WEEK_OF_YEAR, 1)
                add(Calendar.MILLISECOND, -1)
            }
            val weekTransactions = transactions.filter { it.date in weekStart.timeInMillis..weekEnd.timeInMillis }
            TrendDataPoint(
                label = "W${weekStart.get(Calendar.WEEK_OF_YEAR)}",
                income = weekTransactions.sumByType(TransactionType.INCOME),
                expense = weekTransactions.sumByType(TransactionType.EXPENSE)
            )
        }
    }

    private fun buildMonthlyTrend(transactions: List<Transaction>, months: Int = 6): List<TrendDataPoint> {
        val formatter = SimpleDateFormat("MMM", Locale("en", "IN"))
        val currentMonthStart = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return (months - 1 downTo 0).map { offset ->
            val monthStart = (currentMonthStart.clone() as Calendar).apply { add(Calendar.MONTH, -offset) }
            val monthEnd = (monthStart.clone() as Calendar).apply {
                add(Calendar.MONTH, 1)
                add(Calendar.MILLISECOND, -1)
            }
            val monthTransactions = transactions.filter { it.date in monthStart.timeInMillis..monthEnd.timeInMillis }
            TrendDataPoint(
                label = formatter.format(monthStart.time),
                income = monthTransactions.sumByType(TransactionType.INCOME),
                expense = monthTransactions.sumByType(TransactionType.EXPENSE)
            )
        }
    }

    private fun buildYearlyTrend(transactions: List<Transaction>, years: Int = 5): List<TrendDataPoint> {
        val currentYearStart = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return (years - 1 downTo 0).map { offset ->
            val yearStart = (currentYearStart.clone() as Calendar).apply { add(Calendar.YEAR, -offset) }
            val yearEnd = (yearStart.clone() as Calendar).apply {
                add(Calendar.YEAR, 1)
                add(Calendar.MILLISECOND, -1)
            }
            val yearTransactions = transactions.filter { it.date in yearStart.timeInMillis..yearEnd.timeInMillis }
            TrendDataPoint(
                label = yearStart.get(Calendar.YEAR).toString(),
                income = yearTransactions.sumByType(TransactionType.INCOME),
                expense = yearTransactions.sumByType(TransactionType.EXPENSE)
            )
        }
    }
}

private fun List<Transaction>.sumByType(type: TransactionType): Double {
    return this
        .asSequence()
        .filter { it.type == type }
        .sumOf { it.amount }
}

data class TrendDataPoint(
    val label: String,
    val income: Double,
    val expense: Double
)

data class DashboardUiState(
    val totalBalance: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val monthlyExpenses: Double = 0.0,
    val recentTransactions: List<Transaction> = emptyList(),
    val categorySpending: Map<Category, Double> = emptyMap(),
    val dailyTrend: List<TrendDataPoint> = emptyList(),
    val weeklyTrend: List<TrendDataPoint> = emptyList(),
    val monthlyTrend: List<TrendDataPoint> = emptyList(),
    val yearlyTrend: List<TrendDataPoint> = emptyList(),
    val aiInsight: String = "Keep track of your spending to see AI-powered insights here!",
    val isAiInsightLoading: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
    val safeToSpend: Double = 0.0
)

class DashboardViewModelFactory(
    private val repository: TransactionRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
