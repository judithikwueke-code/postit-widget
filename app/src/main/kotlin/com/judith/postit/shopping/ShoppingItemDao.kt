package com.judith.postit.shopping

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingItemDao {
    @Query("SELECT * FROM shopping_items ORDER BY isDone ASC, sortOrder ASC")
    fun observeAll(): Flow<List<ShoppingItemEntity>>

    @Insert
    suspend fun insert(item: ShoppingItemEntity): Long

    @Query("UPDATE shopping_items SET isDone = :isDone WHERE id = :id")
    suspend fun setDone(id: Long, isDone: Boolean)

    @Query("DELETE FROM shopping_items WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM shopping_items WHERE isDone = 1")
    suspend fun deleteCompleted()

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM shopping_items")
    suspend fun maxSortOrder(): Int
}
