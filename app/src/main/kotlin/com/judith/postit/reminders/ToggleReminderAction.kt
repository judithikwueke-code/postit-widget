package com.judith.postit.reminders

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.judith.postit.goals.PostitDatabase
import com.judith.postit.notifications.ReminderScheduler
import com.judith.postit.widget.PostitWidget

class ToggleReminderAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = parameters[reminderIdKey] ?: return
        val currentCompleted = parameters[currentCompletedKey] ?: false
        val dao = PostitDatabase.getInstance(context).reminderDao()
        val newCompleted = !currentCompleted
        dao.setCompleted(id, newCompleted)
        if (newCompleted) {
            ReminderScheduler.cancel(context, id)
        }
        PostitWidget().updateAll(context)
    }

    companion object {
        val reminderIdKey = ActionParameters.Key<Long>("reminder_id")
        val currentCompletedKey = ActionParameters.Key<Boolean>("current_completed")
    }
}
