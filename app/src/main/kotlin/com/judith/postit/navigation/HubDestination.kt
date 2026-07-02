package com.judith.postit.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

sealed class HubDestination(val route: String, val label: String, val icon: ImageVector) {
    data object DailyTasks : HubDestination("daily_tasks", "Daily Tasks", Icons.Filled.Home)
    data object Notes : HubDestination("notes", "Notes", Icons.Filled.Edit)
    data object Goals : HubDestination("goals", "Goals", Icons.Filled.Check)
    data object Habits : HubDestination("habits", "Habits", Icons.Filled.Refresh)
    data object Shopping : HubDestination("shopping", "Shopping List", Icons.Filled.ShoppingCart)
    data object Reminders : HubDestination("reminders", "Reminders", Icons.Filled.Notifications)
    data object MealPlanner : HubDestination("meal_planner", "Meal Planner", Icons.Filled.DateRange)
    data object VisionBoard : HubDestination("vision_board", "Vision Board", Icons.Filled.Star)
}

val hubDestinations = listOf(
    HubDestination.DailyTasks,
    HubDestination.Notes,
    HubDestination.Goals,
    HubDestination.Habits,
    HubDestination.Shopping,
    HubDestination.Reminders,
    HubDestination.MealPlanner,
    HubDestination.VisionBoard
)
