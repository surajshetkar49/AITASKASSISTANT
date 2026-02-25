package com.example.aitaskassistant.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.aitaskassistant.model.TaskEntity

/**
 * The Room database for the application.
 * This class is abstract and is implemented by Room at compile time.
 * It provides a singleton instance of the database to the rest of the app.
 */
@Database(entities = [TaskEntity::class], version = 1, exportSchema = false)
abstract class TaskDatabase : RoomDatabase() {

    /**
     * Abstract method to get the Data Access Object (DAO) for tasks.
     * Room will generate the implementation for this method.
     *
     * @return The TaskDao instance.
     */
    abstract fun taskDao(): TaskDao

}
