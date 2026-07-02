package com.judith.postit.mealplanner

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {
    @Query("SELECT * FROM meals")
    fun observeAll(): Flow<List<MealEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setMeal(meal: MealEntity)

    @Query("DELETE FROM meals WHERE dayOfWeek = :day AND slot = :slot")
    suspend fun clearMeal(day: Int, slot: String)
}
