package com.smit.financeai.ui.navigation
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.smit.financeai.FinanceApplication
import com.smit.financeai.ui.ai.AiScreen
import com.smit.financeai.ui.ai.AiViewModel
import com.smit.financeai.ui.ai.AiViewModelFactory
import com.smit.financeai.ui.budget.BudgetScreen
import com.smit.financeai.ui.budget.BudgetViewModel
import com.smit.financeai.ui.budget.BudgetViewModelFactory
import com.smit.financeai.ui.dashboard.DashboardScreen
import com.smit.financeai.ui.dashboard.DashboardViewModel
import com.smit.financeai.ui.dashboard.DashboardViewModelFactory
import com.smit.financeai.ui.goals.GoalsScreen
import com.smit.financeai.ui.goals.GoalsViewModel
import com.smit.financeai.ui.goals.GoalsViewModelFactory
import com.smit.financeai.ui.profile.ProfileScreen
import com.smit.financeai.ui.profile.ProfileViewModel
import com.smit.financeai.ui.profile.ProfileViewModelFactory
import com.smit.financeai.ui.transactions.TransactionsScreen
import com.smit.financeai.ui.transactions.TransactionsViewModel
import com.smit.financeai.ui.transactions.TransactionsViewModelFactory
private val routeOrder = listOf(
    Screen.Dashboard.route,
    Screen.Transactions.route,
    Screen.Budget.route,
    Screen.Goals.route,
    Screen.AiChat.route,
    Screen.Profile.route
)

private fun routeIndex(route: String?): Int = routeOrder.indexOf(route).takeIf { it >= 0 } ?: 0

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(application: FinanceApplication) {
    val navController = rememberNavController()
    val navItems = bottomNavItems

    Scaffold(
        bottomBar = {
            Surface(
                color = Color.Transparent,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                NavigationBar(
                    modifier = Modifier.clip(RoundedCornerShape(24.dp)),
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination
                    navItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(
                route = Screen.Dashboard.route,
                enterTransition = {
                    val forward = routeIndex(targetState.destination.route) >= routeIndex(initialState.destination.route)
                    fadeIn(tween(260)) + slideInHorizontally(tween(260)) { if (forward) it / 4 else -it / 4 }
                },
                exitTransition = {
                    val forward = routeIndex(targetState.destination.route) >= routeIndex(initialState.destination.route)
                    fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { if (forward) -it / 6 else it / 6 }
                },
                popEnterTransition = {
                    fadeIn(tween(240)) + slideInHorizontally(tween(240)) { -it / 5 }
                },
                popExitTransition = {
                    fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { it / 5 }
                }
            ) {
                val viewModel: DashboardViewModel = viewModel(
                    factory = DashboardViewModelFactory(
                        application.transactionRepository
                    )
                )
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToTransactions = { navController.navigate(Screen.Transactions.route) }
                )
            }
            composable(
                route = Screen.Transactions.route,
                enterTransition = {
                    val forward = routeIndex(targetState.destination.route) >= routeIndex(initialState.destination.route)
                    fadeIn(tween(260)) + slideInHorizontally(tween(260)) { if (forward) it / 4 else -it / 4 }
                },
                exitTransition = {
                    val forward = routeIndex(targetState.destination.route) >= routeIndex(initialState.destination.route)
                    fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { if (forward) -it / 6 else it / 6 }
                },
                popEnterTransition = {
                    fadeIn(tween(240)) + slideInHorizontally(tween(240)) { -it / 5 }
                },
                popExitTransition = {
                    fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { it / 5 }
                }
            ) {
                val viewModel: TransactionsViewModel = viewModel(
                    factory = TransactionsViewModelFactory(
                        application.transactionRepository
                    )
                )
                TransactionsScreen(viewModel = viewModel)
            }
            composable(
                route = Screen.Budget.route,
                enterTransition = {
                    val forward = routeIndex(targetState.destination.route) >= routeIndex(initialState.destination.route)
                    fadeIn(tween(260)) + slideInHorizontally(tween(260)) { if (forward) it / 4 else -it / 4 }
                },
                exitTransition = {
                    val forward = routeIndex(targetState.destination.route) >= routeIndex(initialState.destination.route)
                    fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { if (forward) -it / 6 else it / 6 }
                },
                popEnterTransition = {
                    fadeIn(tween(240)) + slideInHorizontally(tween(240)) { -it / 5 }
                },
                popExitTransition = {
                    fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { it / 5 }
                }
            ) {
                val viewModel: BudgetViewModel = viewModel(
                    factory = BudgetViewModelFactory(
                        application.budgetRepository, 
                        application.transactionRepository
                    )
                )
                BudgetScreen(viewModel = viewModel)
            }
            composable(
                route = Screen.Goals.route,
                enterTransition = {
                    val forward = routeIndex(targetState.destination.route) >= routeIndex(initialState.destination.route)
                    fadeIn(tween(260)) + slideInHorizontally(tween(260)) { if (forward) it / 4 else -it / 4 }
                },
                exitTransition = {
                    val forward = routeIndex(targetState.destination.route) >= routeIndex(initialState.destination.route)
                    fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { if (forward) -it / 6 else it / 6 }
                },
                popEnterTransition = {
                    fadeIn(tween(240)) + slideInHorizontally(tween(240)) { -it / 5 }
                },
                popExitTransition = {
                    fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { it / 5 }
                }
            ) {
                val viewModel: GoalsViewModel = viewModel(
                    factory = GoalsViewModelFactory(application.goalRepository)
                )
                GoalsScreen(viewModel = viewModel)
            }
            composable(
                route = Screen.AiChat.route,
                enterTransition = {
                    val forward = routeIndex(targetState.destination.route) >= routeIndex(initialState.destination.route)
                    fadeIn(tween(260)) + slideInHorizontally(tween(260)) { if (forward) it / 4 else -it / 4 }
                },
                exitTransition = {
                    val forward = routeIndex(targetState.destination.route) >= routeIndex(initialState.destination.route)
                    fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { if (forward) -it / 6 else it / 6 }
                },
                popEnterTransition = {
                    fadeIn(tween(240)) + slideInHorizontally(tween(240)) { -it / 5 }
                },
                popExitTransition = {
                    fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { it / 5 }
                }
            ) {
                val viewModel: AiViewModel = viewModel(
                    factory = AiViewModelFactory(
                        application.transactionRepository,
                        application.budgetRepository,
                        application.goalRepository
                    )
                )
                AiScreen(viewModel = viewModel)
            }
            composable(
                route = Screen.Profile.route,
                enterTransition = {
                    val forward = routeIndex(targetState.destination.route) >= routeIndex(initialState.destination.route)
                    fadeIn(tween(260)) + slideInHorizontally(tween(260)) { if (forward) it / 4 else -it / 4 }
                },
                exitTransition = {
                    val forward = routeIndex(targetState.destination.route) >= routeIndex(initialState.destination.route)
                    fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { if (forward) -it / 6 else it / 6 }
                },
                popEnterTransition = {
                    fadeIn(tween(240)) + slideInHorizontally(tween(240)) { -it / 5 }
                },
                popExitTransition = {
                    fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { it / 5 }
                }
            ) {
                val viewModel: ProfileViewModel = viewModel(
                    factory = ProfileViewModelFactory(
                        application.userPreferencesManager,
                        application.transactionRepository,
                        application.budgetRepository,
                        application.goalRepository
                    )
                )
                ProfileScreen(viewModel = viewModel)
            }
        }
    }
}
