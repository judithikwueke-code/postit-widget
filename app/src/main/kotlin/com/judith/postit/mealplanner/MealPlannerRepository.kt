package com.judith.postit.mealplanner

import kotlinx.coroutines.flow.Flow

val mealSlots = listOf("Breakfast", "Lunch", "Dinner", "Snacks", "Notes / Prep")
val dayLabels = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

class MealPlannerRepository(private val mealDao: MealDao) {

    fun observeMeals(): Flow<List<MealEntity>> = mealDao.observeAll()

    suspend fun setMeal(day: Int, slot: String, text: String) {
        if (text.isBlank()) {
            mealDao.clearMeal(day, slot)
        } else {
            mealDao.setMeal(MealEntity(day, slot, text))
        }
    }
}
