package com.judith.postit.mealplanner

import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.judith.postit.HubActivity
import com.judith.postit.navigation.HubDestination
import com.judith.postit.widget.WidgetBackground
import com.judith.postit.widget.WidgetInkColor
import com.judith.postit.widget.startTabKey
import java.time.LocalDate

@Composable
fun MealPlannerWidgetContent(meals: List<MealEntity>) {
    val context = LocalContext.current
    val today = LocalDate.now().dayOfWeek.value - 1
    val todaysMeals = meals.filter { it.dayOfWeek == today }.associate { it.slot to it.text }
    val openMealPlannerTab = actionStartActivity(
        ComponentName(context, HubActivity::class.java),
        actionParametersOf(startTabKey to HubDestination.MealPlanner.route)
    )

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(WidgetBackground)
            .cornerRadius(12.dp)
            .clickable(openMealPlannerTab)
    ) {
        Column(modifier = GlanceModifier.fillMaxSize().padding(8.dp)) {
            Text(
                text = "Meals — ${dayLabels[today]}",
                style = TextStyle(color = ColorProvider(day = WidgetInkColor, night = WidgetInkColor), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            )
            mealSlots.forEach { slot ->
                Text(
                    text = "$slot: ${todaysMeals[slot]?.takeIf { it.isNotBlank() } ?: "—"}",
                    style = TextStyle(color = ColorProvider(day = WidgetInkColor, night = WidgetInkColor), fontSize = 13.sp)
                )
            }
        }
    }
}
