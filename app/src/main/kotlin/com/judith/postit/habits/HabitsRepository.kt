package com.judith.postit.habits

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

class HabitsRepository(private val habitDao: HabitDao) {

    fun observeHabits(): Flow<List<HabitEntity>> = habitDao.observeAll()

    suspend fun addHabit(name: String) {
        val nextOrder = habitDao.maxSortOrder() + 1
        habitDao.insert(
            HabitEntity(
                name = name,
                createdAt = System.currentTimeMillis(),
                sortOrder = nextOrder
            )
        )
    }

    suspend fun markDoneToday(id: Long) {
        val habit = habitDao.getById(id) ?: return
        val today = LocalDate.now().toEpochDay()
        if (habit.lastCompletedEpochDay == today) return // already done today

        val newStreak = if (habit.lastCompletedEpochDay == today - 1) {
            habit.currentStreak + 1
        } else {
            1
        }
        habitDao.updateStreak(id, today, newStreak)
    }

    suspend fun deleteHabit(id: Long) {
        habitDao.delete(id)
    }
}
