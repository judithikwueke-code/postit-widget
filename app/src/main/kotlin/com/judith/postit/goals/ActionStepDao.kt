package com.judith.postit.goals

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ActionStepDao {
    @Query("SELECT * FROM goal_action_steps")
    fun observeAll(): Flow<List<GoalActionStepEntity>>

    @Insert
    suspend fun insert(step: GoalActionStepEntity): Long

    @Update
    suspend fun update(step: GoalActionStepEntity)
}
