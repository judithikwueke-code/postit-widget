package com.judith.postit.shopping

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.judith.postit.goals.PostitDatabase
import com.judith.postit.widget.PostitWidget

class ToggleShoppingItemAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = parameters[itemIdKey] ?: return
        val currentDone = parameters[currentDoneKey] ?: false
        val dao = PostitDatabase.getInstance(context).shoppingItemDao()
        dao.setDone(id, !currentDone)
        PostitWidget().updateAll(context)
    }

    companion object {
        val itemIdKey = ActionParameters.Key<Long>("item_id")
        val currentDoneKey = ActionParameters.Key<Boolean>("current_done")
    }
}
