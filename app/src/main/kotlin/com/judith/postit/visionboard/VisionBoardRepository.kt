package com.judith.postit.visionboard

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID
import kotlinx.coroutines.flow.Flow

class VisionBoardRepository(private val context: Context, private val dao: VisionItemDao) {

    fun observeItems(): Flow<List<VisionItemEntity>> = dao.observeAll()

    suspend fun addQuote(text: String) = addTextItem(VisionItemType.QUOTE, text)

    suspend fun addGoal(text: String) = addTextItem(VisionItemType.GOAL, text)

    private suspend fun addTextItem(type: VisionItemType, text: String) {
        val nextOrder = dao.maxSortOrder() + 1
        dao.insert(
            VisionItemEntity(
                type = type.name,
                text = text,
                createdAt = System.currentTimeMillis(),
                sortOrder = nextOrder
            )
        )
    }

    suspend fun addImage(uri: Uri) {
        val imagesDir = File(context.filesDir, "vision_images").apply { mkdirs() }
        val destFile = File(imagesDir, "${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output -> input.copyTo(output) }
        }
        val nextOrder = dao.maxSortOrder() + 1
        dao.insert(
            VisionItemEntity(
                type = VisionItemType.IMAGE.name,
                imagePath = destFile.absolutePath,
                createdAt = System.currentTimeMillis(),
                sortOrder = nextOrder
            )
        )
    }

    suspend fun deleteItem(id: Long) {
        val item = dao.getById(id)
        dao.delete(id)
        item?.imagePath?.let { path -> File(path).delete() }
    }

    suspend fun updateText(id: Long, text: String) {
        dao.updateText(id, text)
    }
}
