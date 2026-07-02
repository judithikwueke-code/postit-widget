package com.judith.postit.mealplanner

import androidx.room.Entity

@Entity(tableName = "meals", primaryKeys = ["dayOfWeek", "slot"])
data class MealEntity(
    val dayOfWeek: Int,
    val slot: String,
    val text: String
)
