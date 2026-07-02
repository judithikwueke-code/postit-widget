package com.judith.postit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.updateAll
import com.judith.postit.dailytasks.DailyTasksScreen
import com.judith.postit.goals.GoalsScreen
import com.judith.postit.habits.HabitsScreen
import com.judith.postit.mealplanner.MealPlannerScreen
import com.judith.postit.navigation.ActiveModeRepository
import com.judith.postit.navigation.HubDestination
import com.judith.postit.navigation.hubDestinations
import com.judith.postit.notes.NotesTabScreen
import com.judith.postit.reminders.RemindersScreen
import com.judith.postit.shopping.ShoppingListScreen
import com.judith.postit.visionboard.VisionBoardScreen
import com.judith.postit.widget.PostitWidget
import kotlinx.coroutines.launch

private val pagedDestinations = listOf(
    HubDestination.DailyTasks,
    HubDestination.Notes,
    HubDestination.Goals,
    HubDestination.Habits,
    HubDestination.Shopping,
    HubDestination.Reminders,
    HubDestination.MealPlanner
)

class HubActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val startTab = intent.getStringExtra(EXTRA_START_TAB) ?: HubDestination.Notes.route
        setContent {
            HubScreen(startDestination = startTab)
        }
    }

    companion object {
        const val EXTRA_START_TAB = "start_tab"
    }
}

@Composable
private fun HubScreen(startDestination: String = HubDestination.Notes.route) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val startPageIndex = pagedDestinations.indexOfFirst { it.route == startDestination }.let { if (it < 0) 0 else it }
    val pagerState = rememberPagerState(initialPage = startPageIndex) { pagedDestinations.size }
    var showVisionBoard by remember { mutableStateOf(startDestination == HubDestination.VisionBoard.route) }
    var menuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState.currentPage, showVisionBoard) {
        val route = if (showVisionBoard) {
            HubDestination.VisionBoard.route
        } else {
            pagedDestinations[pagerState.currentPage].route
        }
        ActiveModeRepository.setActiveMode(context, route)
        PostitWidget().updateAll(context)
    }

    val currentDestination = if (showVisionBoard) {
        HubDestination.VisionBoard
    } else {
        pagedDestinations.getOrNull(pagerState.currentPage) ?: HubDestination.Notes
    }

    fun selectDestination(destination: HubDestination) {
        menuExpanded = false
        if (destination == HubDestination.VisionBoard) {
            showVisionBoard = true
        } else {
            showVisionBoard = false
            val index = pagedDestinations.indexOf(destination)
            scope.launch { pagerState.animateScrollToPage(index) }
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Box {
                Row(
                    modifier = Modifier
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { menuExpanded = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Menu, contentDescription = "Switch mode")
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(currentDestination.icon, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(currentDestination.label)
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    hubDestinations.forEach { destination ->
                        DropdownMenuItem(
                            text = { Text(destination.label) },
                            leadingIcon = { Icon(destination.icon, contentDescription = null) },
                            onClick = { selectDestination(destination) }
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (showVisionBoard) {
                    VisionBoardScreen()
                } else {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        when (pagedDestinations[page]) {
                            HubDestination.DailyTasks -> DailyTasksScreen()
                            HubDestination.Notes -> NotesTabScreen()
                            HubDestination.Goals -> GoalsScreen()
                            HubDestination.Habits -> HabitsScreen()
                            HubDestination.Shopping -> ShoppingListScreen()
                            HubDestination.Reminders -> RemindersScreen()
                            HubDestination.MealPlanner -> MealPlannerScreen()
                            else -> {}
                        }
                    }
                }
            }
        }
    }
}
