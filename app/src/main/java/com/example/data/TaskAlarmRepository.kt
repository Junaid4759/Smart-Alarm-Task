package com.example.data

import kotlinx.coroutines.flow.Flow

class TaskAlarmRepository(private val taskAlarmDao: TaskAlarmDao) {
    val allTaskAlarms: Flow<List<TaskAlarm>> = taskAlarmDao.getAllTaskAlarms()

    suspend fun getTaskAlarmById(id: Int): TaskAlarm? = taskAlarmDao.getTaskAlarmById(id)

    suspend fun insert(taskAlarm: TaskAlarm): Long = taskAlarmDao.insert(taskAlarm)

    suspend fun update(taskAlarm: TaskAlarm) = taskAlarmDao.update(taskAlarm)

    suspend fun delete(taskAlarm: TaskAlarm) = taskAlarmDao.delete(taskAlarm)

    suspend fun deleteById(id: Int) = taskAlarmDao.deleteById(id)
}
