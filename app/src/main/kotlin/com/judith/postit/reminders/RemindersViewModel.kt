package com.judith.postit.reminders

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.judith.postit.goals.PostitDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class Reminder(
    val id: Long,
    val title: String,
    val dueAt: Long,
    val isRecurring: Boolean,
    val recurrenceIntervalDays: Int,
    val isCompleted: Boolean
)

data class RemindersUiState(val reminders: List<Reminder> = emptyList())

class RemindersViewModel(private val repository: RemindersRepository) : ViewModel() {

    val uiState: StateFlow<RemindersUiState> = repository.observeReminders()
        .map { entities ->
            RemindersUiState(
                entities.map {
                    Reminder(it.id, it.title, it.dueAt, it.isRecurring, it.recurrenceIntervalDays, it.isCompleted)
                }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RemindersUiState())

    fun addReminder(title: String, dueAt: Long, isRecurring: Boolean, recurrenceIntervalDays: Int) {
        if (title.isBlank()) return
        viewModelScope.launch { repository.addReminder(title.trim(), dueAt, isRecurring, recurrenceIntervalDays) }
    }

    fun setCompleted(id: Long, isCompleted: Boolean) {
        viewModelScope.launch { repository.setCompleted(id, isCompleted) }
    }

    fun deleteReminder(id: Long) {
        viewModelScope.launch { repository.deleteReminder(id) }
    }
}

class RemindersViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val dao = PostitDatabase.getInstance(context).reminderDao()
        @Suppress("UNCHECKED_CAST")
        return RemindersViewModel(RemindersRepository(context.applicationContext, dao)) as T
    }
}
