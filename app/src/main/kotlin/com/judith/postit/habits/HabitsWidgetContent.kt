package com.judith.postit.habits

import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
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
fun HabitsWidgetContent(habits: List<HabitEntity>) {
    val context = LocalContext.current
    val today = LocalDate.now().toEpochDay()
    val openHabitsTab = actionStartActivity(
        ComponentName(context, HubActivity::class.java),
        actionParametersOf(startTabKey to HubDestination.Habits.route)
    )

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(WidgetBackground)
            .cornerRadius(12.dp)
            .clickable(openHabitsTab)
    ) {
        Column(modifier = GlanceModifier.fillMaxSize().padding(8.dp)) {
            Text(
                text = "Habits",
                style = TextStyle(color = ColorProvider(day = WidgetInkColor, night = WidgetInkColor), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            )
            if (habits.isEmpty()) {
                Text(
                    text = "No habits yet",
                    style = TextStyle(color = ColorProvider(day = WidgetInkColor, night = WidgetInkColor), fontSize = 13.sp)
                )
            } else {
                LazyColumn(modifier = GlanceModifier.fillMaxWidth()) {
                    items(habits, itemId = { it.id }) { habit ->
                        val doneToday = habit.lastCompletedEpochDay == today
                        val markDoneAction = actionRunCallback<MarkHabitDoneAction>(
                            actionParametersOf(MarkHabitDoneAction.habitIdKey to habit.id)
                        )
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .let { if (doneToday) it else it.clickable(markDoneAction) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${if (doneToday) "✓" else "○"} ${habit.name} · 🔥${habit.currentStreak}d",
                                style = TextStyle(color = ColorProvider(day = WidgetInkColor, night = WidgetInkColor), fontSize = 13.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}
