package com.judith.postit.reminders

import android.content.Context
import com.judith.postit.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow

class RemindersRepository(private val context: Context, private val dao: ReminderDao) {

    fun observeReminders(): Flow<List<ReminderEntity>> = dao.observeAll()

    suspend fun addReminder(title: String, dueAt: Long, isRecurring: Boolean, recurrenceIntervalDays: Int) {
        val id = dao.insert(
            ReminderEntity(
                title = title,
                dueAt = dueAt,
                isRecurring = isRecurring,
                recurrenceIntervalDays = recurrenceIntervalDays,
                createdAt = System.currentTimeMillis()
            )
        )
        ReminderScheduler.schedule(context, id, title, dueAt, isRecurring, recurrenceIntervalDays)
    }

    suspend fun setCompleted(id: Long, isCompleted: Boolean) {
        dao.setCompleted(id, isCompleted)
        if (isCompleted) {
            ReminderScheduler.cancel(context, id)
        }
    }

    suspend fun deleteReminder(id: Long) {
        dao.delete(id)
        ReminderScheduler.cancel(context, id)
    }
}
