package com.example.ui

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.*
import com.example.receiver.AlarmReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskAlarmRepository
    private val speechManager = DisciplineSpeechManager(application)

    val allTaskAlarms: StateFlow<List<TaskAlarm>>

    private val _companionMessage = MutableStateFlow(
        "Welcome, soldier! I am Sgt. Focus. Tap a task to have me persuade you, or add a new task and enable its alarm to lock in your discipline. No excuses!"
    )
    val companionMessage: StateFlow<String> = _companionMessage.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    // Streaks / Points system to incentivize discipline!
    private val _disciplinePoints = MutableStateFlow(0)
    val disciplinePoints: StateFlow<Int> = _disciplinePoints.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TaskAlarmRepository(database.taskAlarmDao())

        // Create a cold flow into a stateflow
        val tempFlow = MutableStateFlow<List<TaskAlarm>>(emptyList())
        allTaskAlarms = tempFlow.asStateFlow()

        viewModelScope.launch {
            repository.allTaskAlarms.collect { list ->
                tempFlow.value = list
                // Calculate points from completed tasks
                val completedPoints = list.filter { it.isCompleted }.sumOf { it.disciplinePoints }
                _disciplinePoints.value = completedPoints
            }
        }
    }

    fun addTask(
        title: String,
        description: String,
        hour: Int,
        minute: Int,
        isAlarmEnabled: Boolean,
        difficulty: String
    ) {
        viewModelScope.launch {
            val points = when (difficulty) {
                "Easy" -> 10
                "Medium" -> 20
                "Hard" -> 40
                else -> 20
            }
            val newTask = TaskAlarm(
                title = title,
                description = description,
                timeHour = hour,
                timeMinute = minute,
                isAlarmEnabled = isAlarmEnabled,
                difficulty = difficulty,
                disciplinePoints = points
            )
            val id = repository.insert(newTask)
            if (isAlarmEnabled) {
                scheduleAlarm(newTask.copy(id = id.toInt()))
            }
        }
    }

    fun toggleTaskCompletion(task: TaskAlarm) {
        viewModelScope.launch {
            val updated = task.copy(isCompleted = !task.isCompleted)
            repository.update(updated)
            if (updated.isCompleted) {
                _companionMessage.value = "Hooah! You completed '${task.title}'! That is what true discipline looks like. Keep the streak alive!"
                speakMessage("Mission accomplished, soldier! You crushed ${task.title}. Move on to the next objective!")
            }
        }
    }

    fun toggleAlarm(task: TaskAlarm) {
        viewModelScope.launch {
            val updated = task.copy(isAlarmEnabled = !task.isAlarmEnabled)
            repository.update(updated)
            if (updated.isAlarmEnabled) {
                scheduleAlarm(updated)
                _companionMessage.value = "Alarm locked in for '${task.title}' at ${formatTime(task.timeHour, task.timeMinute)}. No snoozing allowed!"
            } else {
                cancelAlarm(updated)
                _companionMessage.value = "Alarm disarmed for '${task.title}'. Don't let this be an excuse to slack off!"
            }
        }
    }

    fun deleteTask(task: TaskAlarm) {
        viewModelScope.launch {
            cancelAlarm(task)
            repository.delete(task)
        }
    }

    fun requestPersuasion(task: TaskAlarm) {
        viewModelScope.launch {
            _isGenerating.value = true
            val prompt = """
                You are 'Sgt. Focus', a relentless yet caring, slightly sarcastic, highly motivating AI Discipline Coach.
                The user has a task called '${task.title}' which is described as: '${task.description}'.
                Its difficulty level is ${task.difficulty} and it is scheduled for ${formatTime(task.timeHour, task.timeMinute)}.
                Generate a direct, highly energetic, punchy persuasion message (max 3 sentences) that tells them why they should stop procrastinating, points out the excuses they might make, and delivers an ultimate dose of discipline. Address them directly as 'soldier' or 'champ'. Make it extremely voice-friendly, because this will be spoken aloud using Text-To-Speech!
            """.trimIndent()

            val message = getPersuasionFromGemini(prompt)
            _companionMessage.value = message
            _isGenerating.value = false

            // Save the persuasion message to the database
            repository.update(task.copy(persuasionMessage = message))

            // Speak it out!
            speakMessage(message)
        }
    }

    fun requestGeneralPersuasion() {
        viewModelScope.launch {
            _isGenerating.value = true
            val prompt = """
                You are 'Sgt. Focus', a relentless yet caring, slightly sarcastic, highly motivating AI Discipline Coach.
                Give the user an epic, quick 3-sentence morning motivation speech or discipline check-in to get them off their couch and taking action today. Be direct, charismatic, and voice-friendly. Use terms like 'soldier' or 'champ'.
            """.trimIndent()

            val message = getPersuasionFromGemini(prompt)
            _companionMessage.value = message
            _isGenerating.value = false

            speakMessage(message)
        }
    }

    private suspend fun getPersuasionFromGemini(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w("MainViewModel", "Gemini API key is not configured. Falling back to local motivational messages.")
            return@withContext getLocalFallbackMessage()
        }

        try {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(temperature = 0.85f, maxOutputTokens = 150)
            )
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No response from Sgt. Focus. Just do it anyway!"
        } catch (e: Exception) {
            Log.e("MainViewModel", "Gemini call failed", e)
            getLocalFallbackMessage()
        }
    }

    private fun getLocalFallbackMessage(): String {
        val localPersuasions = listOf(
            "Excuses build monuments of nothingness, soldier! Stop overthinking, start executing.",
            "You want results? Then put in the work. Snoozing is for the weak, champions take action!",
            "Your future self is either thanking you or cursing you right now. Make the right choice and do your task!",
            "There are thousands of people who would kill to have your opportunities. Don't waste today slacking off."
        )
        return localPersuasions.random()
    }

    fun speakMessage(text: String) {
        speechManager.speak(
            text = text,
            onStart = { _isSpeaking.value = true },
            onDone = { _isSpeaking.value = false }
        )
    }

    fun stopSpeaking() {
        speechManager.stop()
        _isSpeaking.value = false
    }

    private fun scheduleAlarm(task: TaskAlarm) {
        val context = getApplication<Application>()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("TASK_ID", task.id)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            task.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, task.timeHour)
            set(Calendar.MINUTE, task.timeMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DATE, 1)
            }
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
            Log.d("AlarmScheduler", "Alarm scheduled for ${task.title} at ${calendar.time}")
        } catch (e: SecurityException) {
            Log.e("AlarmScheduler", "Exact alarm permission missing, using standard set", e)
            alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        }
    }

    private fun cancelAlarm(task: TaskAlarm) {
        val context = getApplication<Application>()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            task.id,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
    }

    private fun formatTime(hour: Int, minute: Int): String {
        val amPm = if (hour < 12) "AM" else "PM"
        val formattedHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format("%02d:%02d %s", formattedHour, minute, amPm)
    }

    override fun onCleared() {
        super.onCleared()
        speechManager.shutdown()
    }
}
