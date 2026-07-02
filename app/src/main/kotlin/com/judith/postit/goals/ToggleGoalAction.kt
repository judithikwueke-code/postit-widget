package com.judith.postit.goals

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.judith.postit.widget.PostitWidget

class ToggleGoalAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = parameters[goalIdKey] ?: return
        val currentDone = parameters[currentDoneKey] ?: false
        val dao = PostitDatabase.getInstance(context).goalDao()
        dao.setDone(id, !currentDone)
        PostitWidget().updateAll(context)
    }

    companion object {
        val goalIdKey = ActionParameters.Key<Long>("goal_id")
        val currentDoneKey = ActionParameters.Key<Boolean>("current_done")
    }
}
