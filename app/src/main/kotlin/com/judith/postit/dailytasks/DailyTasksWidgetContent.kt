package com.judith.postit.dailytasks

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
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.judith.postit.HubActivity
import com.judith.postit.goals.GoalEntity
import com.judith.postit.navigation.HubDestination
import com.judith.postit.reminders.ReminderEntity
import com.judith.postit.widget.WidgetBackground
import com.judith.postit.widget.WidgetInkColor
import com.judith.postit.widget.startTabKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class WidgetTaskRow(val id: String, val label: String)

@Composable
fun DailyTasksWidgetContent(
    reminders: List<ReminderEntity>,
    goals: List<GoalEntity>,
    events: List<CalendarEvent>
) {
    val context = LocalContext.current
    val openDailyTasksTab = actionStartActivity(
        ComponentName(context, HubActivity::class.java),
        actionParametersOf(startTabKey to HubDestination.DailyTasks.route)
    )

    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    val eventRows = events.map { event ->
        WidgetTaskRow("event_${event.id}", "📅 ${timeFormat.format(Date(event.startMillis))}  ${event.title}")
    }
    val taskRows = reminders.filter { !it.isCompleted }.map { WidgetTaskRow("reminder_${it.id}", it.title) } +
        goals.filter { !it.isDone }.map { WidgetTaskRow("goal_${it.id}", it.specific.ifBlank { "Untitled goal" }) }
    val rows = eventRows + taskRows

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(WidgetBackground)
            .cornerRadius(12.dp)
            .clickable(openDailyTasksTab)
    ) {
        Column(modifier = GlanceModifier.fillMaxSize().padding(8.dp)) {
            Text(
                text = "Daily Tasks  ${taskRows.size} due",
                style = TextStyle(color = ColorProvider(day = WidgetInkColor, night = WidgetInkColor), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            )
            if (rows.isEmpty()) {
                Text(
                    text = "Nothing due today",
                    style = TextStyle(color = ColorProvider(day = WidgetInkColor, night = WidgetInkColor), fontSize = 13.sp)
                )
            } else {
                LazyColumn(modifier = GlanceModifier.fillMaxWidth()) {
                    items(rows, itemId = { it.id.hashCode().toLong() }) { row ->
                        Text(
                            text = row.label,
                            style = TextStyle(color = ColorProvider(day = WidgetInkColor, night = WidgetInkColor), fontSize = 13.sp),
                            modifier = GlanceModifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
