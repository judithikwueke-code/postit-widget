package com.judith.postit.reminders

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dueAt: Long,
    val isRecurring: Boolean = false,
    val recurrenceIntervalDays: Int = 0,
    val isCompleted: Boolean = false,
    val createdAt: Long
)
