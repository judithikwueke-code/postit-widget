package com.judith.postit.habits

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.judith.postit.goals.PostitDatabase
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val RecommendedHabits = listOf(
    "Drink water",
    "Move your body",
    "Read for a bit",
    "Get some sunlight",
    "Sleep by 11pm",
    "Journal"
)

data class Habit(
    val id: Long,
    val name: String,
    val currentStreak: Int,
    val doneToday: Boolean
)

data class HabitsUiState(val habits: List<Habit> = emptyList())

class HabitsViewModel(private val repository: HabitsRepository, private val context: Context) : ViewModel() {

    init {
        viewModelScope.launch {
            if (!HabitsSeedPreference.hasSeeded(context)) {
                HabitsSeedPreference.markSeeded(context)
                if (repository.observeHabits().first().isEmpty()) {
                    RecommendedHabits.forEach { repository.addHabit(it) }
                }
            }
        }
    }

    val uiState: StateFlow<HabitsUiState> = repository.observeHabits()
        .map { entities ->
            val today = LocalDate.now().toEpochDay()
            HabitsUiState(
                habits = entities.map {
                    Habit(
                        id = it.id,
                        name = it.name,
                        currentStreak = it.currentStreak,
                        doneToday = it.lastCompletedEpochDay == today
                    )
                }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HabitsUiState())

    fun addHabit(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.addHabit(name.trim()) }
    }

    fun markDoneToday(id: Long) {
        viewModelScope.launch { repository.markDoneToday(id) }
    }

    fun deleteHabit(id: Long) {
        viewModelScope.launch { repository.deleteHabit(id) }
    }
}

class HabitsViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val dao = PostitDatabase.getInstance(context).habitDao()
        @Suppress("UNCHECKED_CAST")
        return HabitsViewModel(HabitsRepository(dao), context.applicationContext) as T
    }
}
