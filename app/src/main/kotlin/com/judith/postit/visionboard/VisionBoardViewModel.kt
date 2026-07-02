package com.judith.postit.visionboard

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.judith.postit.goals.PostitDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class VisionItem(
    val id: Long,
    val type: VisionItemType,
    val text: String?,
    val imagePath: String?
)

data class VisionBoardUiState(val items: List<VisionItem> = emptyList())

class VisionBoardViewModel(private val repository: VisionBoardRepository) : ViewModel() {

    val uiState: StateFlow<VisionBoardUiState> = repository.observeItems()
        .map { entities ->
            VisionBoardUiState(
                entities.map {
                    VisionItem(it.id, VisionItemType.valueOf(it.type), it.text, it.imagePath)
                }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VisionBoardUiState())

    fun addQuote(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch { repository.addQuote(text.trim()) }
    }

    fun addGoal(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch { repository.addGoal(text.trim()) }
    }

    fun addImage(uri: Uri) {
        viewModelScope.launch { repository.addImage(uri) }
    }

    fun deleteItem(id: Long) {
        viewModelScope.launch { repository.deleteItem(id) }
    }

    fun updateText(id: Long, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch { repository.updateText(id, text.trim()) }
    }
}

class VisionBoardViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val dao = PostitDatabase.getInstance(context).visionItemDao()
        @Suppress("UNCHECKED_CAST")
        return VisionBoardViewModel(VisionBoardRepository(context.applicationContext, dao)) as T
    }
}
