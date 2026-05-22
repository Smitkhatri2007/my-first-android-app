package com.smit.financeai.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val category: Category,
    val limitAmount: Double,
    val month: Int,
    val year: Int
)
