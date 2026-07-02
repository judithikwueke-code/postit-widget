package com.judith.postit.goals

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.judith.postit.habits.HabitDao
import com.judith.postit.habits.HabitEntity
import com.judith.postit.mealplanner.MealDao
import com.judith.postit.mealplanner.MealEntity
import com.judith.postit.reminders.ReminderDao
import com.judith.postit.reminders.ReminderEntity
import com.judith.postit.shopping.ShoppingItemDao
import com.judith.postit.shopping.ShoppingItemEntity
import com.judith.postit.visionboard.VisionItemDao
import com.judith.postit.visionboard.VisionItemEntity

@Database(
    entities = [
        GoalEntity::class,
        GoalActionStepEntity::class,
        HabitEntity::class,
        ShoppingItemEntity::class,
        ReminderEntity::class,
        VisionItemEntity::class,
        MealEntity::class
    ],
    version = 4
)
abstract class PostitDatabase : RoomDatabase() {
    abstract fun goalDao(): GoalDao
    abstract fun actionStepDao(): ActionStepDao
    abstract fun habitDao(): HabitDao
    abstract fun shoppingItemDao(): ShoppingItemDao
    abstract fun reminderDao(): ReminderDao
    abstract fun visionItemDao(): VisionItemDao
    abstract fun mealDao(): MealDao

    companion object {
        @Volatile
        private var instance: PostitDatabase? = null

        fun getInstance(context: Context): PostitDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PostitDatabase::class.java,
                    "postit.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { instance = it }
            }
    }
}
