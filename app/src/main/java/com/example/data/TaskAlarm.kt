package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_alarms")
data class TaskAlarm(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val timeHour: Int,
    val timeMinute: Int,
    val isAlarmEnabled: Boolean = false,
    val isCompleted: Boolean = false,
    val difficulty: String = "Medium", // Easy, Medium, Hard
    val disciplinePoints: Int = 10,
    val persuasionMessage: String? = null,
    val isRecurring: Boolean = false,
    val lastTriggeredTime: Long = 0L
)
