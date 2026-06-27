package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskAlarmDao {
    @Query("SELECT * FROM task_alarms ORDER BY timeHour ASC, timeMinute ASC")
    fun getAllTaskAlarms(): Flow<List<TaskAlarm>>

    @Query("SELECT * FROM task_alarms WHERE id = :id")
    suspend fun getTaskAlarmById(id: Int): TaskAlarm?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(taskAlarm: TaskAlarm): Long

    @Update
    suspend fun update(taskAlarm: TaskAlarm)

    @Delete
    suspend fun delete(taskAlarm: TaskAlarm)

    @Query("DELETE FROM task_alarms WHERE id = :id")
    suspend fun deleteById(id: Int)
}
