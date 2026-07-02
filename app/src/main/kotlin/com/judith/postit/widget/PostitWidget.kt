package com.judith.postit.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import com.judith.postit.NoteRepository
import com.judith.postit.dailytasks.CalendarRepository
import com.judith.postit.dailytasks.DailyTasksWidgetContent
import com.judith.postit.goals.GoalsWidgetContent
import com.judith.postit.goals.PostitDatabase
import com.judith.postit.habits.HabitsWidgetContent
import com.judith.postit.mealplanner.MealPlannerWidgetContent
import com.judith.postit.navigation.ActiveModeRepository
import com.judith.postit.navigation.HubDestination
import com.judith.postit.notes.NotesWidgetContent
import com.judith.postit.paperColorFor
import com.judith.postit.reminders.RemindersWidgetContent
import com.judith.postit.shopping.ShoppingWidgetContent
import com.judith.postit.visionboard.VisionBoardWidgetContent
import kotlinx.coroutines.flow.first

class PostitWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = PostitDatabase.getInstance(context)
        when (ActiveModeRepository.getActiveMode(context)) {
            HubDestination.DailyTasks.route -> {
                val reminders = db.reminderDao().observeAll().first()
                val goals = db.goalDao().observeAll().first()
                val events = CalendarRepository.getTodaysEvents(context)
                provideContent { DailyTasksWidgetContent(reminders, goals, events) }
            }
            HubDestination.VisionBoard.route -> {
                val items = db.visionItemDao().observeAll().first()
                provideContent { VisionBoardWidgetContent(items) }
            }
            HubDestination.Goals.route -> {
                val goals = db.goalDao().observeAll().first()
                provideContent { GoalsWidgetContent(goals) }
            }
            HubDestination.Habits.route -> {
                val habits = db.habitDao().observeAll().first()
                provideContent { HabitsWidgetContent(habits) }
            }
            HubDestination.Shopping.route -> {
                val items = db.shoppingItemDao().observeAll().first()
                provideContent { ShoppingWidgetContent(items) }
            }
            HubDestination.Reminders.route -> {
                val reminders = db.reminderDao().observeAll().first()
                provideContent { RemindersWidgetContent(reminders) }
            }
            HubDestination.MealPlanner.route -> {
                val meals = db.mealDao().observeAll().first()
                provideContent { MealPlannerWidgetContent(meals) }
            }
            else -> {
                val noteText = NoteRepository.readNote(context)
                val paperColor = paperColorFor(NoteRepository.readPaperColorIndex(context))
                provideContent { NotesWidgetContent(noteText, paperColor) }
            }
        }
    }
}
