package com.smit.financeai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import com.smit.financeai.data.local.UserPreferences
import com.smit.financeai.ui.navigation.AppNavigation
import com.smit.financeai.ui.theme.FinanceAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as FinanceApplication
        enableEdgeToEdge()
        setContent {
            val userPreferences = app.userPreferencesManager.userPreferencesFlow
                .collectAsState(
                    initial = UserPreferences(
                        userName = "User",
                        currency = "INR",
                        isDarkMode = false
                    )
                )
            FinanceAITheme(darkTheme = userPreferences.value.isDarkMode) {
                AppNavigation(app)
            }
        }
    }
}
