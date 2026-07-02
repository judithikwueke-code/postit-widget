package com.judith.postit.habits

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.judith.postit.goals.PostitDatabase
import com.judith.postit.widget.PostitWidget

class MarkHabitDoneAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = parameters[habitIdKey] ?: return
        val dao = PostitDatabase.getInstance(context).habitDao()
        HabitsRepository(dao).markDoneToday(id)
        PostitWidget().updateAll(context)
    }

    companion object {
        val habitIdKey = ActionParameters.Key<Long>("habit_id")
    }
}
