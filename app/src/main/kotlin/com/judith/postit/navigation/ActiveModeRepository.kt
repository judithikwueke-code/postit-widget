package com.judith.postit.navigation

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.hubStateDataStore by preferencesDataStore(name = "hub_state")

object ActiveModeRepository {
    private val ACTIVE_MODE_KEY = stringPreferencesKey("active_mode")

    suspend fun getActiveMode(context: Context): String =
        context.hubStateDataStore.data.first()[ACTIVE_MODE_KEY] ?: HubDestination.Notes.route

    suspend fun setActiveMode(context: Context, route: String) {
        context.hubStateDataStore.edit { it[ACTIVE_MODE_KEY] = route }
    }
}
