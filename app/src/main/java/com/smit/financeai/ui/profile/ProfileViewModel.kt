package com.smit.financeai.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smit.financeai.data.local.UserPreferences
import com.smit.financeai.data.local.UserPreferencesManager
import com.smit.financeai.data.repository.BudgetRepository
import com.smit.financeai.data.repository.GoalRepository
import com.smit.financeai.data.repository.TransactionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileWriter

class ProfileViewModel(
    private val preferencesManager: UserPreferencesManager,
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val goalRepository: GoalRepository
) : ViewModel() {

    val userPreferences: StateFlow<UserPreferences> = preferencesManager.userPreferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences("User", "INR", true)
        )

    fun updateUserName(name: String) {
        viewModelScope.launch {
            preferencesManager.updateUserName(name)
        }
    }

    fun updateCurrency(currency: String) {
        viewModelScope.launch {
            preferencesManager.updateCurrency(currency)
        }
    }

    fun toggleDarkMode(isDark: Boolean) {
        viewModelScope.launch {
            preferencesManager.toggleDarkMode(isDark)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            transactionRepository.deleteAllTransactions()
            budgetRepository.deleteAllBudgets()
            goalRepository.deleteAllGoals()
        }
    }

    fun exportTransactionsToCsv(filesDir: File, onComplete: (File?) -> Unit) {
        viewModelScope.launch {
            try {
                val transactions = transactionRepository.allTransactions.first()
                val file = File(filesDir, "finance_ai_transactions.csv")
                val writer = FileWriter(file)
                
                // Header
                writer.append("Date,Description,Category,Type,Amount\n")
                
                // Data
                val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                transactions.forEach {
                    val dateStr = dateFormat.format(java.util.Date(it.date))
                    writer.append("$dateStr,${it.description},${it.category.displayName},${it.type},${it.amount}\n")
                }
                
                writer.flush()
                writer.close()
                onComplete(file)
            } catch (e: Exception) {
                onComplete(null)
            }
        }
    }
}

class ProfileViewModelFactory(
    private val preferencesManager: UserPreferencesManager,
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val goalRepository: GoalRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(
                preferencesManager, 
                transactionRepository,
                budgetRepository,
                goalRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
