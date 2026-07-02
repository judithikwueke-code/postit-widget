package com.judith.postit

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.noteDataStore by preferencesDataStore(name = "note")

object NoteRepository {
    private val NOTE_TEXT_KEY = stringPreferencesKey("note_text")
    private val PAPER_COLOR_INDEX_KEY = intPreferencesKey("paper_color_index")
    const val DEFAULT_NOTE = ""
    const val PLACEHOLDER_TEXT = "Tap to start typing..."

    fun noteFlow(context: Context): Flow<String> =
        context.noteDataStore.data.map { it[NOTE_TEXT_KEY] ?: DEFAULT_NOTE }

    suspend fun readNote(context: Context): String =
        noteFlow(context).first()

    suspend fun saveNote(context: Context, text: String) {
        context.noteDataStore.edit { it[NOTE_TEXT_KEY] = text }
    }

    fun paperColorIndexFlow(context: Context): Flow<Int?> =
        context.noteDataStore.data.map { it[PAPER_COLOR_INDEX_KEY] }

    suspend fun readPaperColorIndex(context: Context): Int? =
        paperColorIndexFlow(context).first()

    suspend fun savePaperColorIndex(context: Context, index: Int) {
        context.noteDataStore.edit { it[PAPER_COLOR_INDEX_KEY] = index }
    }
}
