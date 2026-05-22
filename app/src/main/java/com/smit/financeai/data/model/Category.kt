package com.smit.financeai.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class Category(val displayName: String) {
    FOOD("Food"),
    TRANSPORT("Transport"),
    SHOPPING("Shopping"),
    BILLS("Bills"),
    ENTERTAINMENT("Entertainment"),
    HEALTH("Health"),
    EDUCATION("Education"),
    INCOME("Income"),
    OTHER("Other");

    fun getIcon(): ImageVector {
        return when (this) {
            FOOD -> Icons.Default.Restaurant
            TRANSPORT -> Icons.Default.DirectionsCar
            SHOPPING -> Icons.Default.ShoppingBag
            BILLS -> Icons.Default.ReceiptLong
            ENTERTAINMENT -> Icons.Default.ConfirmationNumber
            HEALTH -> Icons.Default.MedicalServices
            EDUCATION -> Icons.Default.School
            INCOME -> Icons.Default.Payments
            OTHER -> Icons.Default.Category
        }
    }
}
