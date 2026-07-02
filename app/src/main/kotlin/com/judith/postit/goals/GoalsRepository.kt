package com.judith.postit.goals

import kotlinx.coroutines.flow.Flow

class GoalsRepository(private val goalDao: GoalDao, private val actionStepDao: ActionStepDao) {

    fun observeGoals(): Flow<List<GoalEntity>> = goalDao.observeAll()

    fun observeActionSteps(): Flow<List<GoalActionStepEntity>> = actionStepDao.observeAll()

    suspend fun addGoal(specific: String): Long {
        val nextOrder = goalDao.maxSortOrder() + 1
        val id = goalDao.insert(
            GoalEntity(
                specific = specific,
                createdAt = System.currentTimeMillis(),
                sortOrder = nextOrder
            )
        )
        repeat(4) { index ->
            actionStepDao.insert(GoalActionStepEntity(goalId = id, stepNumber = index + 1))
        }
        return id
    }

    suspend fun updateGoal(goal: GoalEntity) {
        goalDao.update(goal)
    }

    suspend fun toggleDone(id: Long, isDone: Boolean) {
        goalDao.setDone(id, isDone)
    }

    suspend fun deleteGoal(id: Long) {
        goalDao.delete(id)
    }

    suspend fun updateActionStep(step: GoalActionStepEntity) {
        actionStepDao.update(step)
    }
}
