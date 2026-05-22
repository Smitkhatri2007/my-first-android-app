package com.smit.financeai.ui.goals

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smit.financeai.data.model.Goal
import com.smit.financeai.ui.dashboard.formatCurrency
import com.smit.financeai.ui.theme.AccentOrange
import com.smit.financeai.ui.theme.CardIndigo

import com.smit.financeai.ui.theme.FinanceAITheme
import androidx.compose.ui.tooling.preview.Preview

@Preview(showBackground = true)
@Composable
fun GoalsScreenPreview() {
    FinanceAITheme {
        GoalsScreenContent(
            uiState = GoalsUiState(
                goals = listOf(
                    Goal(name = "New Phone", targetAmount = 50000.0, currentAmount = 15000.0, deadline = 0L, emoji = "📱"),
                    Goal(name = "Vacation", targetAmount = 100000.0, currentAmount = 25000.0, deadline = 0L, emoji = "✈️")
                ),
                isLoading = false
            ),
            onAddGoal = { _, _, _, _ -> },
            onUpdateGoal = { _, _ -> }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(viewModel: GoalsViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    GoalsScreenContent(
        uiState = uiState,
        onAddGoal = { name, target, deadline, emoji -> viewModel.addGoal(name, target, deadline, emoji) },
        onUpdateGoal = { goal, amount -> viewModel.updateGoalAmount(goal, amount) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreenContent(
    uiState: GoalsUiState,
    onAddGoal: (String, Double, Long, String) -> Unit,
    onUpdateGoal: (Goal, Double) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Savings Goals", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = AccentOrange,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Goal")
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (uiState.goals.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No savings goals yet. Add one to get started!")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(uiState.goals) { goal ->
                    GoalItemRow(goal, onAddContribution = { amount ->
                        onUpdateGoal(goal, amount)
                    })
                }
            }
        }

        if (showAddDialog) {
            AddGoalDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, target, deadline, emoji ->
                    onAddGoal(name, target, deadline, emoji)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun GoalItemRow(goal: Goal, onAddContribution: (Double) -> Unit) {
    var showContributeDialog by remember { mutableStateOf(false) }
    var contributionAmount by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = goal.emoji, style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = goal.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = { showContributeDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Contribute")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            val progress = (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = CardIndigo
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${formatCurrency(goal.currentAmount)} of ${formatCurrency(goal.targetAmount)}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }

    if (showContributeDialog) {
        AlertDialog(
            onDismissRequest = { showContributeDialog = false },
            title = { Text("Add Savings") },
            text = {
                OutlinedTextField(
                    value = contributionAmount,
                    onValueChange = { contributionAmount = it },
                    label = { Text("Amount") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onAddContribution(contributionAmount.toDoubleOrNull() ?: 0.0)
                    showContributeDialog = false
                    contributionAmount = ""
                }) {
                    Text("Add")
                }
            }
        )
    }
}

@Composable
fun AddGoalDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Long, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("💰") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Goal Name") })
                OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Target Amount") })
                OutlinedTextField(value = emoji, onValueChange = { emoji = it }, label = { Text("Emoji Icon") })
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(name, target.toDoubleOrNull() ?: 0.0, System.currentTimeMillis() + 31536000000L, emoji)
            }) {
                Text("Create")
            }
        }
    )
}
