package com.judith.postit.visionboard

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VisionItemDao {
    @Query("SELECT * FROM vision_items ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<VisionItemEntity>>

    @Query("SELECT * FROM vision_items WHERE id = :id")
    suspend fun getById(id: Long): VisionItemEntity?

    @Insert
    suspend fun insert(item: VisionItemEntity): Long

    @Query("DELETE FROM vision_items WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE vision_items SET text = :text WHERE id = :id")
    suspend fun updateText(id: Long, text: String)

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM vision_items")
    suspend fun maxSortOrder(): Int
}
