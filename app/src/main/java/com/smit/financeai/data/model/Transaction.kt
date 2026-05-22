package com.smit.financeai.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
    INCOME, EXPENSE
}

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val category: Category,
    val description: String,
    val date: Long, // timestamp
    val type: TransactionType,
    val isRecurring: Boolean = false,
    val merchantName: String? = null
)
