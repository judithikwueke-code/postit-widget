package com.judith.postit.goals

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val specific: String = "",
    val measurable: String = "",
    val achievable: Boolean? = null,
    val resourcesNeeded: String = "",
    val relevant: String = "",
    val startTime: String = "",
    val targetCompletionTime: String = "",
    val isDone: Boolean = false,
    val achievedStatus: String? = null,
    val whatWentWell: String = "",
    val challenges: String = "",
    val improveTomorrow: String = "",
    val createdAt: Long,
    val sortOrder: Int
)
