package com.judith.postit.goals

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActionStep(
    val id: Long,
    val stepNumber: Int,
    val task: String,
    val deadline: String,
    val isDone: Boolean
)

data class Goal(
    val id: Long,
    val specific: String,
    val measurable: String,
    val achievable: Boolean?,
    val resourcesNeeded: String,
    val relevant: String,
    val startTime: String,
    val targetCompletionTime: String,
    val isDone: Boolean,
    val achievedStatus: String?,
    val whatWentWell: String,
    val challenges: String,
    val improveTomorrow: String,
    val createdAt: Long,
    val sortOrder: Int,
    val actionSteps: List<ActionStep> = emptyList()
)

data class GoalsUiState(
    val goals: List<Goal> = emptyList(),
    val completed: Int = 0,
    val total: Int = 0
)

class GoalsViewModel(private val repository: GoalsRepository) : ViewModel() {

    val uiState: StateFlow<GoalsUiState> = combine(
        repository.observeGoals(),
        repository.observeActionSteps()
    ) { goalEntities, stepEntities ->
        val stepsByGoal = stepEntities.groupBy { it.goalId }
        val goals = goalEntities.map { g ->
            Goal(
                id = g.id,
                specific = g.specific,
                measurable = g.measurable,
                achievable = g.achievable,
                resourcesNeeded = g.resourcesNeeded,
                relevant = g.relevant,
                startTime = g.startTime,
                targetCompletionTime = g.targetCompletionTime,
                isDone = g.isDone,
                achievedStatus = g.achievedStatus,
                whatWentWell = g.whatWentWell,
                challenges = g.challenges,
                improveTomorrow = g.improveTomorrow,
                createdAt = g.createdAt,
                sortOrder = g.sortOrder,
                actionSteps = (stepsByGoal[g.id] ?: emptyList())
                    .sortedBy { it.stepNumber }
                    .map { ActionStep(it.id, it.stepNumber, it.task, it.deadline, it.isDone) }
            )
        }
        GoalsUiState(
            goals = goals,
            completed = goals.count { it.isDone },
            total = goals.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GoalsUiState())

    fun addGoal(specific: String, onCreated: (Long) -> Unit) {
        if (specific.isBlank()) return
        viewModelScope.launch {
            val id = repository.addGoal(specific.trim())
            onCreated(id)
        }
    }

    fun toggleDone(id: Long, isDone: Boolean) {
        viewModelScope.launch { repository.toggleDone(id, isDone) }
    }

    fun deleteGoal(id: Long) {
        viewModelScope.launch { repository.deleteGoal(id) }
    }

    fun saveGoal(goal: Goal) {
        viewModelScope.launch {
            repository.updateGoal(
                GoalEntity(
                    id = goal.id,
                    specific = goal.specific,
                    measurable = goal.measurable,
                    achievable = goal.achievable,
                    resourcesNeeded = goal.resourcesNeeded,
                    relevant = goal.relevant,
                    startTime = goal.startTime,
                    targetCompletionTime = goal.targetCompletionTime,
                    isDone = goal.isDone,
                    achievedStatus = goal.achievedStatus,
                    whatWentWell = goal.whatWentWell,
                    challenges = goal.challenges,
                    improveTomorrow = goal.improveTomorrow,
                    createdAt = goal.createdAt,
                    sortOrder = goal.sortOrder
                )
            )
            goal.actionSteps.forEach { step ->
                repository.updateActionStep(
                    GoalActionStepEntity(
                        id = step.id,
                        goalId = goal.id,
                        stepNumber = step.stepNumber,
                        task = step.task,
                        deadline = step.deadline,
                        isDone = step.isDone
                    )
                )
            }
        }
    }
}

class GoalsViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val db = PostitDatabase.getInstance(context)
        @Suppress("UNCHECKED_CAST")
        return GoalsViewModel(GoalsRepository(db.goalDao(), db.actionStepDao())) as T
    }
}
