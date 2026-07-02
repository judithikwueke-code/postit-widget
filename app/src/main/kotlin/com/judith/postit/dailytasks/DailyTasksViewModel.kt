package com.judith.postit.dailytasks

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.judith.postit.gmail.GmailMessage
import com.judith.postit.gmail.GmailRepository
import com.judith.postit.goals.GoalDao
import com.judith.postit.goals.PostitDatabase
import com.judith.postit.habits.HabitDao
import com.judith.postit.reminders.ReminderDao
import com.judith.postit.reminders.ReminderEntity
import com.judith.postit.notifications.ReminderScheduler
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TaskPriority { HIGH, MEDIUM, LOW }
enum class TaskSource { REMINDER, GOAL, GMAIL }

data class DailyTask(
    val id: String,
    val title: String,
    val subtitle: String,
    val source: TaskSource,
    val priority: TaskPriority,
    val timeLabel: String,
    val isDone: Boolean,
    val sourceId: Long
)

data class DailyTasksUiState(
    val greetingTasks: List<DailyTask> = emptyList(),
    val events: List<CalendarEvent> = emptyList(),
    val habitsDoneToday: Int = 0,
    val habitsTotal: Int = 0,
    val calendarConnected: Boolean = false,
    val gmailConnected: Boolean = false
)

private data class LiveSourcesState(
    val gmail: List<GmailMessage> = emptyList(),
    val events: List<CalendarEvent> = emptyList(),
    val calendarConnected: Boolean = false
)

class DailyTasksViewModel(
    private val context: Context,
    private val reminderDao: ReminderDao,
    private val habitDao: HabitDao,
    private val goalDao: GoalDao
) : ViewModel() {

    private val liveSources = MutableStateFlow(LiveSourcesState())

    val uiState: StateFlow<DailyTasksUiState> = combine(
        reminderDao.observeAll(),
        goalDao.observeAll(),
        habitDao.observeAll(),
        liveSources
    ) { reminders, goals, habits, live ->
        val gmail = live.gmail
        val events = live.events
        val today = LocalDate.now()
        val endOfDay = today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val reminderTasks = reminders
            .filter { !it.isCompleted && it.dueAt < endOfDay }
            .map { reminder -> reminder.toDailyTask() }

        val goalTasks = goals
            .filter { !it.isDone }
            .map { goal ->
                DailyTask(
                    id = "goal_${goal.id}",
                    title = goal.specific.ifBlank { "Untitled goal" },
                    subtitle = "Goal",
                    source = TaskSource.GOAL,
                    priority = TaskPriority.MEDIUM,
                    timeLabel = goal.targetCompletionTime,
                    isDone = goal.isDone,
                    sourceId = goal.id
                )
            }

        val gmailTasks = gmail.map { message ->
            DailyTask(
                id = "gmail_${message.id}",
                title = "Reply: ${message.subject}",
                subtitle = "From ${message.from}",
                source = TaskSource.GMAIL,
                priority = if (message.isStarred) TaskPriority.HIGH else TaskPriority.MEDIUM,
                timeLabel = "",
                isDone = false,
                sourceId = 0
            )
        }

        val allTasks = (reminderTasks + goalTasks + gmailTasks)
            .sortedWith(compareBy({ it.priority.ordinal }, { it.timeLabel }))

        DailyTasksUiState(
            greetingTasks = allTasks,
            events = events,
            habitsDoneToday = habits.count { it.lastCompletedEpochDay == today.toEpochDay() },
            habitsTotal = habits.size,
            calendarConnected = live.calendarConnected,
            gmailConnected = gmail.isNotEmpty() || GmailRepository.isConnected(context)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyTasksUiState())

    private fun ReminderEntity.toDailyTask(): DailyTask {
        val now = System.currentTimeMillis()
        val twoHoursMillis = 2 * 60 * 60 * 1000
        val priority = if (dueAt <= now + twoHoursMillis) TaskPriority.HIGH else TaskPriority.MEDIUM
        val timeLabel = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault()).format(java.util.Date(dueAt))
        return DailyTask(
            id = "reminder_$id",
            title = title,
            subtitle = "Reminder",
            source = TaskSource.REMINDER,
            priority = priority,
            timeLabel = timeLabel,
            isDone = isCompleted,
            sourceId = id
        )
    }

    fun refreshCalendar() {
        val events = CalendarRepository.getTodaysEvents(context)
        liveSources.value = liveSources.value.copy(events = events, calendarConnected = true)
    }

    fun refreshGmail() {
        viewModelScope.launch {
            val messages = GmailRepository.fetchUnreadMessages(context)
            liveSources.value = liveSources.value.copy(gmail = messages)
        }
    }

    fun toggleTask(task: DailyTask) {
        viewModelScope.launch {
            when (task.source) {
                TaskSource.REMINDER -> {
                    reminderDao.setCompleted(task.sourceId, !task.isDone)
                    if (!task.isDone) ReminderScheduler.cancel(context, task.sourceId)
                }
                TaskSource.GOAL -> {
                    goalDao.setDone(task.sourceId, !task.isDone)
                }
                TaskSource.GMAIL -> Unit
            }
        }
    }

    fun addManualTask(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val dueAt = System.currentTimeMillis() + 60 * 60 * 1000
            val id = reminderDao.insert(
                ReminderEntity(title = title.trim(), dueAt = dueAt, createdAt = System.currentTimeMillis())
            )
            ReminderScheduler.schedule(context, id, title.trim(), dueAt, isRecurring = false, recurrenceIntervalDays = 0)
        }
    }
}

class DailyTasksViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val db = PostitDatabase.getInstance(context)
        @Suppress("UNCHECKED_CAST")
        return DailyTasksViewModel(context.applicationContext, db.reminderDao(), db.habitDao(), db.goalDao()) as T
    }
}
