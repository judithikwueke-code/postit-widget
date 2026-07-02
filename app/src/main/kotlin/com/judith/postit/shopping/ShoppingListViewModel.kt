package com.judith.postit.shopping

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.judith.postit.goals.PostitDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShoppingItem(
    val id: Long,
    val text: String,
    val isDone: Boolean
)

data class ShoppingListUiState(val items: List<ShoppingItem> = emptyList())

class ShoppingListViewModel(private val repository: ShoppingListRepository) : ViewModel() {

    val uiState: StateFlow<ShoppingListUiState> = repository.observeItems()
        .map { entities ->
            ShoppingListUiState(entities.map { ShoppingItem(it.id, it.text, it.isDone) })
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShoppingListUiState())

    fun addItem(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch { repository.addItem(text.trim()) }
    }

    fun toggleDone(id: Long, isDone: Boolean) {
        viewModelScope.launch { repository.toggleDone(id, isDone) }
    }

    fun deleteItem(id: Long) {
        viewModelScope.launch { repository.deleteItem(id) }
    }

    fun clearCompleted() {
        viewModelScope.launch { repository.clearCompleted() }
    }
}

class ShoppingListViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val dao = PostitDatabase.getInstance(context).shoppingItemDao()
        @Suppress("UNCHECKED_CAST")
        return ShoppingListViewModel(ShoppingListRepository(dao)) as T
    }
}
