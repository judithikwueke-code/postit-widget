package com.judith.postit.shopping

import kotlinx.coroutines.flow.Flow

class ShoppingListRepository(private val dao: ShoppingItemDao) {

    fun observeItems(): Flow<List<ShoppingItemEntity>> = dao.observeAll()

    suspend fun addItem(text: String) {
        val nextOrder = dao.maxSortOrder() + 1
        dao.insert(
            ShoppingItemEntity(
                text = text,
                createdAt = System.currentTimeMillis(),
                sortOrder = nextOrder
            )
        )
    }

    suspend fun toggleDone(id: Long, isDone: Boolean) {
        dao.setDone(id, isDone)
    }

    suspend fun deleteItem(id: Long) {
        dao.delete(id)
    }

    suspend fun clearCompleted() {
        dao.deleteCompleted()
    }
}
