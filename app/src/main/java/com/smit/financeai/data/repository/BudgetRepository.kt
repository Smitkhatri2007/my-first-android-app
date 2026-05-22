package com.smit.financeai.data.repository

import com.smit.financeai.data.local.BudgetDao
import com.smit.financeai.data.model.Budget
import com.smit.financeai.data.model.Category
import kotlinx.coroutines.flow.Flow

class BudgetRepository(private val budgetDao: BudgetDao) {
    fun getBudgetsForMonth(month: Int, year: Int): Flow<List<Budget>> =
        budgetDao.getBudgetsForMonth(month, year)

    suspend fun getBudgetByCategoryAndMonth(category: Category, month: Int, year: Int): Budget? =
        budgetDao.getBudgetByCategoryAndMonth(category, month, year)

    suspend fun insertBudget(budget: Budget) = budgetDao.insertBudget(budget)

    suspend fun updateBudget(budget: Budget) = budgetDao.updateBudget(budget)

    suspend fun deleteBudget(budget: Budget) = budgetDao.deleteBudget(budget)

    suspend fun deleteAllBudgets() = budgetDao.deleteAllBudgets()
}
