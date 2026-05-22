package com.smit.financeai

import android.app.Application
import com.smit.financeai.data.local.AppDatabase
import com.smit.financeai.data.local.UserPreferencesManager
import com.smit.financeai.data.repository.BudgetRepository
import com.smit.financeai.data.repository.GoalRepository
import com.smit.financeai.data.repository.TransactionRepository

class FinanceApplication : Application() {
    private val database by lazy { AppDatabase.getDatabase(this) }
    val transactionRepository by lazy { TransactionRepository(database.transactionDao()) }
    val budgetRepository by lazy { BudgetRepository(database.budgetDao()) }
    val goalRepository by lazy { GoalRepository(database.goalDao()) }
    val userPreferencesManager by lazy { UserPreferencesManager(this) }
}
