package com.judith.postit.mealplanner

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

data class MealPlannerUiState(
    val mealsByDay: List<Map<String, String>> = List(dayLabels.size) { emptyMap() }
)

class MealPlannerViewModel(private val repository: MealPlannerRepository) : ViewModel() {

    val uiState: StateFlow<MealPlannerUiState> = repository.observeMeals()
        .map { entities ->
            val grouped = List(dayLabels.size) { day ->
                entities.filter { it.dayOfWeek == day }.associate { it.slot to it.text }
            }
            MealPlannerUiState(grouped)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MealPlannerUiState())

    fun setMeal(day: Int, slot: String, text: String) {
        viewModelScope.launch { repository.setMeal(day, slot, text) }
    }
}

class MealPlannerViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val dao = PostitDatabase.getInstance(context).mealDao()
        @Suppress("UNCHECKED_CAST")
        return MealPlannerViewModel(MealPlannerRepository(dao)) as T
    }
}
