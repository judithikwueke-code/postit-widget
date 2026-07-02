package com.judith.postit.habits

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.habitsSeedDataStore by preferencesDataStore(name = "habits_seed")

object HabitsSeedPreference {
    private val SEEDED_KEY = booleanPreferencesKey("seeded_defaults")

    suspend fun hasSeeded(context: Context): Boolean =
        context.habitsSeedDataStore.data.first()[SEEDED_KEY] ?: false

    suspend fun markSeeded(context: Context) {
        context.habitsSeedDataStore.edit { it[SEEDED_KEY] = true }
    }
}
