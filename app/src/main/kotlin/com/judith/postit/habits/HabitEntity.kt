package com.judith.postit.habits

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long,
    val sortOrder: Int,
    val lastCompletedEpochDay: Long = -1,
    val currentStreak: Int = 0
)
