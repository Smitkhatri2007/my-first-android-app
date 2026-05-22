package com.smit.financeai.ui.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smit.financeai.data.model.Goal
import com.smit.financeai.data.repository.GoalRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GoalsViewModel(
    private val goalRepository: GoalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GoalsUiState())
    val uiState: StateFlow<GoalsUiState> = _uiState.asStateFlow()

    init {
        loadGoals()
    }

    private fun loadGoals() {
        goalRepository.allGoals
            .onEach { goals ->
                _uiState.update { it.copy(goals = goals, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    fun addGoal(name: String, targetAmount: Double, deadline: Long, emoji: String) {
        viewModelScope.launch {
            val goal = Goal(
                name = name,
                targetAmount = targetAmount,
                currentAmount = 0.0,
                deadline = deadline,
                emoji = emoji
            )
            goalRepository.insertGoal(goal)
        }
    }

    fun updateGoalAmount(goal: Goal, amount: Double) {
        viewModelScope.launch {
            val updatedGoal = goal.copy(currentAmount = goal.currentAmount + amount)
            goalRepository.updateGoal(updatedGoal)
        }
    }
}

data class GoalsUiState(
    val goals: List<Goal> = emptyList(),
    val isLoading: Boolean = true
)

class GoalsViewModelFactory(private val repository: GoalRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GoalsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GoalsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
