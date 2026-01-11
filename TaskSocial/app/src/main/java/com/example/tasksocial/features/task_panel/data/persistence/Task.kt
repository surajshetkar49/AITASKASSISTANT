package com.example.tasksocial.features.task_panel.data.persistence

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.tasksocial.features.calendar.data.TaskCategory
import com.example.tasksocial.features.calendar.data.TaskPriority
import com.example.tasksocial.features.calendar.data.TaskStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey val id: String,
    val title: String,
    val description: String = "",
    val category: TaskCategory,
    val priority: TaskPriority,
    val status: TaskStatus = TaskStatus.PENDING,
    val dueDate: LocalDate,
    val dueTime: LocalTime? = null,
    val reminderTime: LocalDateTime? = null,
    val estimatedDuration: Int? = null, // minutes
    val isAllDay: Boolean = false,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val completedAt: LocalDateTime? = null,
    val tags: List<String> = emptyList()
)

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): LocalDateTime? {
        return value?.let { LocalDateTime.ofEpochSecond(it, 0, java.time.ZoneOffset.UTC) }
    }

    @TypeConverter
    fun dateToTimestamp(date: LocalDateTime?): Long? {
        return date?.toEpochSecond(java.time.ZoneOffset.UTC)
    }

    @TypeConverter
    fun fromLocalDate(value: Long?): LocalDate? {
        return value?.let { LocalDate.ofEpochDay(it) }
    }

    @TypeConverter
    fun localDateToLong(date: LocalDate?): Long? {
        return date?.toEpochDay()
    }

    @TypeConverter
    fun fromLocalTime(value: Long?): LocalTime? {
        return value?.let { LocalTime.ofNanoOfDay(it) }
    }

    @TypeConverter
    fun localTimeToLong(time: LocalTime?): Long? {
        return time?.toNanoOfDay()
    }

    @TypeConverter
    fun fromStringList(value: String?): List<String>? {
        return value?.split(",")?.map { it.trim() }
    }

    @TypeConverter
    fun toStringList(list: List<String>?): String? {
        return list?.joinToString(",")
    }

    @TypeConverter
    fun fromTaskCategory(value: String?) = value?.let { TaskCategory.valueOf(it) }

    @TypeConverter
    fun toTaskCategory(value: TaskCategory?) = value?.name

    @TypeConverter
    fun fromTaskPriority(value: String?) = value?.let { TaskPriority.valueOf(it) }

    @TypeConverter
    fun toTaskPriority(value: TaskPriority?) = value?.name

    @TypeConverter
    fun fromTaskStatus(value: String?) = value?.let { TaskStatus.valueOf(it) }

    @TypeConverter
    fun toTaskStatus(value: TaskStatus?) = value?.name
}
