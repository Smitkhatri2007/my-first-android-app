package com.smit.financeai.data.repository

import com.smit.financeai.data.local.TransactionDao
import com.smit.financeai.data.model.Category
import com.smit.financeai.data.model.Transaction
import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val transactionDao: TransactionDao) {
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()
    val recentTransactions: Flow<List<Transaction>> = transactionDao.getRecentTransactions()

    suspend fun getTransactionById(id: Long): Transaction? = transactionDao.getTransactionById(id)

    fun getTransactionsInRange(startDate: Long, endDate: Long): Flow<List<Transaction>> =
        transactionDao.getTransactionsInRange(startDate, endDate)

    fun getTransactionsByCategory(category: Category): Flow<List<Transaction>> =
        transactionDao.getTransactionsByCategory(category)

    suspend fun insertTransaction(transaction: Transaction) = transactionDao.insertTransaction(transaction)

    suspend fun updateTransaction(transaction: Transaction) = transactionDao.updateTransaction(transaction)

    suspend fun deleteTransaction(transaction: Transaction) = transactionDao.deleteTransaction(transaction)

    suspend fun deleteAllTransactions() = transactionDao.deleteAllTransactions()
}
