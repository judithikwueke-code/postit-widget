package com.judith.postit.goals

import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.CheckBox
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

@Composable
fun GoalsWidgetContent(goals: List<GoalEntity>) {
    val context = LocalContext.current
    val completed = goals.count { it.isDone }
    val openGoalsTab = actionStartActivity(
        ComponentName(context, HubActivity::class.java),
        actionParametersOf(startTabKey to HubDestination.Goals.route)
    )

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(WidgetBackground)
            .cornerRadius(12.dp)
            .clickable(openGoalsTab)
    ) {
        Column(modifier = GlanceModifier.fillMaxSize().padding(8.dp)) {
            Text(
                text = "Goals  $completed/${goals.size}",
                style = TextStyle(color = ColorProvider(day = WidgetInkColor, night = WidgetInkColor), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            )
            if (goals.isEmpty()) {
                Text(
                    text = "No goals yet",
                    style = TextStyle(color = ColorProvider(day = WidgetInkColor, night = WidgetInkColor), fontSize = 13.sp)
                )
            } else {
                LazyColumn(modifier = GlanceModifier.fillMaxWidth()) {
                    items(goals, itemId = { it.id }) { goal ->
                        val toggleAction = actionRunCallback<ToggleGoalAction>(
                            actionParametersOf(
                                ToggleGoalAction.goalIdKey to goal.id,
                                ToggleGoalAction.currentDoneKey to goal.isDone
                            )
                        )
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable(toggleAction),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CheckBox(checked = goal.isDone, onCheckedChange = toggleAction)
                            Text(
                                text = goal.specific,
                                style = TextStyle(color = ColorProvider(day = WidgetInkColor, night = WidgetInkColor), fontSize = 13.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}
