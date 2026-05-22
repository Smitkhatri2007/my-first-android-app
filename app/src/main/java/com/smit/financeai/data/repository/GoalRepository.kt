package com.smit.financeai.data.repository

import com.smit.financeai.data.local.GoalDao
import com.smit.financeai.data.model.Goal
import kotlinx.coroutines.flow.Flow

class GoalRepository(private val goalDao: GoalDao) {
    val allGoals: Flow<List<Goal>> = goalDao.getAllGoals()

    suspend fun getGoalById(id: Long): Goal? = goalDao.getGoalById(id)

    suspend fun insertGoal(goal: Goal) = goalDao.insertGoal(goal)

    suspend fun updateGoal(goal: Goal) = goalDao.updateGoal(goal)

    suspend fun deleteGoal(goal: Goal) = goalDao.deleteGoal(goal)

    suspend fun deleteAllGoals() = goalDao.deleteAllGoals()
}
