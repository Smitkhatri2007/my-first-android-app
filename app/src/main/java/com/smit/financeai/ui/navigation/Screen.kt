package com.smit.financeai.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    data object Transactions : Screen("transactions", "Transactions", Icons.Default.History)
    data object Budget : Screen("budget", "Budget", Icons.Default.Wallet)
    data object Goals : Screen("goals", "Goals", Icons.Default.Savings)
    data object AiChat : Screen("ai_chat", "AI Assistant", Icons.Default.Chat)
    data object Profile : Screen("profile", "Profile", Icons.Default.Person)
}

val bottomNavItems = listOf(
    Screen.Dashboard,
    Screen.Transactions,
    Screen.Budget,
    Screen.Goals,
    Screen.AiChat,
    Screen.Profile
)
