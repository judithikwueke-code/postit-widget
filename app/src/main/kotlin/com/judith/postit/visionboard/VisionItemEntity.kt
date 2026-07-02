package com.judith.postit.visionboard

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class VisionItemType { IMAGE, QUOTE, GOAL }

@Entity(tableName = "vision_items")
data class VisionItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val text: String? = null,
    val imagePath: String? = null,
    val createdAt: Long,
    val sortOrder: Int
)
