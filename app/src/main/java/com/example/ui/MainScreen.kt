package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.TaskAlarm
import java.util.Calendar

// Gorgeous, polished Professional Polish theme colors
val BgTheme = Color(0xFFFEF7FF)
val CardBg = Color(0xFFFFFFFF)
val PrimaryPurple = Color(0xFF6750A4)
val LightPurple = Color(0xFFEADDFF)
val MediumPurple = Color(0xFFD0BCFF)
val BorderColor = Color(0xFFCAC4D0)
val DarkText = Color(0xFF1D1B20)
val GrayText = Color(0xFF49454F)
val AlertBg = Color(0xFFF2B8B5)
val AlertText = Color(0xFF601410)

val SoftCyan = Color(0xFF00B8D4)
val NeonEmerald = Color(0xFF2E7D32)
val BrightGold = Color(0xFFE0A900)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val taskAlarms by viewModel.allTaskAlarms.collectAsState()
    val companionMsg by viewModel.companionMessage.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()
    val points by viewModel.disciplinePoints.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    val calendar = remember { Calendar.getInstance() }
    val days = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val dayOfWeek = days[calendar.get(Calendar.DAY_OF_WEEK) - 1]
    val month = months[calendar.get(Calendar.MONTH)]
    val dateStr = "$dayOfWeek, $month ${calendar.get(Calendar.DAY_OF_MONTH)}"

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BgTheme,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PrimaryPurple,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 16.dp, end = 8.dp)
                    .testTag("add_task_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Task or Alarm",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(BgTheme, Color(0xFFF3EDF7))
                    )
                )
        ) {
            // --- TOP HEADER: Title & Streak Score ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = dateStr.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GrayText,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Sgt. Focus",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkText,
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                // DP (Discipline Points) Badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = LightPurple,
                    border = BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.4f)),
                    modifier = Modifier.testTag("score_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "⚡",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(end = 4.dp),
                            color = PrimaryPurple
                        )
                        Text(
                            text = "$points DP",
                            color = PrimaryPurple,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // --- MAIN CONTENT ---
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // AI Coach interactive Card at top
                item {
                    AICoachSection(
                        companionMsg = companionMsg,
                        isGenerating = isGenerating,
                        isSpeaking = isSpeaking,
                        onSpeakStop = { viewModel.stopSpeaking() },
                        onInstantMotivation = { viewModel.requestGeneralPersuasion() }
                    )
                }

                // Subheader for active duties
                item {
                    Text(
                        text = "ACTIVE DUTIES & ALARMS",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GrayText,
                        modifier = Modifier
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                            .testTag("active_duties_header"),
                        letterSpacing = 1.5.sp
                    )
                }

                // Empty state if no tasks
                if (taskAlarms.isEmpty()) {
                    item {
                        EmptyStateView { showAddDialog = true }
                    }
                } else {
                    items(taskAlarms, key = { it.id }) { task ->
                        TaskAlarmItem(
                            task = task,
                            onToggleComplete = { viewModel.toggleTaskCompletion(task) },
                            onToggleAlarm = { viewModel.toggleAlarm(task) },
                            onDelete = { viewModel.deleteTask(task) },
                            onPersuadeMe = { viewModel.requestPersuasion(task) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, desc, hour, minute, isAlarm, difficulty ->
                viewModel.addTask(title, desc, hour, minute, isAlarm, difficulty)
                showAddDialog = false
            }
        )
    }
}

// --- SUB-COMPOSABLES ---

@Composable
fun AICoachSection(
    companionMsg: String,
    isGenerating: Boolean,
    isSpeaking: Boolean,
    onSpeakStop: () -> Unit,
    onInstantMotivation: () -> Unit
) {
    // Pulsating border for the Hologram Coach avatar when speaking or loading
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by if (isSpeaking || isGenerating) {
        infiniteTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_scale"
        )
    } else {
        remember { mutableStateOf(1.0f) }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(28.dp),
        color = MediumPurple,
        border = BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.2f)),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Coach Hologram Visual
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(90.dp)
                    .scale(pulseScale)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    if (isGenerating) AlertBg.copy(alpha = 0.6f) else LightPurple.copy(alpha = 0.6f),
                                    Color.Transparent
                                )
                            ),
                            radius = size.minDimension / 1.5f
                        )
                    }
            ) {
                // Glow boundary
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                listOf(PrimaryPurple, MediumPurple)
                            )
                        )
                        .padding(3.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_coach_1782493170362),
                        contentDescription = "Sgt. Focus AI Coach",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Holographic Status Bar
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LightPurple,
                border = BorderStroke(0.5.dp, PrimaryPurple.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isGenerating) Color(0xFFB3261E) else if (isSpeaking) NeonEmerald else GrayText)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isGenerating) "SGT. FOCUS IS THINKING..." else if (isSpeaking) "SGT. FOCUS IS SPEAKING..." else "SGT. FOCUS IS WAITING",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isGenerating) Color(0xFFB3261E) else if (isSpeaking) NeonEmerald else GrayText,
                        letterSpacing = 1.2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Coach Speech Box (Styled like Minder's Voice)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFF7F2FA),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        val strokeWidth = 4.dp.toPx()
                        drawLine(
                            color = PrimaryPurple,
                            start = Offset(strokeWidth / 2, 0f),
                            end = Offset(strokeWidth / 2, size.height),
                            strokeWidth = strokeWidth
                        )
                    }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "MINDER'S VOICE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            letterSpacing = 1.sp
                        )
                    }
                    Text(
                        text = companionMsg,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkText,
                        textAlign = TextAlign.Start,
                        lineHeight = 20.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("speech_bubble_text")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Coach Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                if (isSpeaking) {
                    Button(
                        onClick = onSpeakStop,
                        colors = ButtonDefaults.buttonColors(containerColor = AlertBg),
                        border = BorderStroke(1.dp, AlertText.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("stop_speak_button")
                    ) {
                        Icon(Icons.Default.VolumeOff, contentDescription = "Stop", modifier = Modifier.size(18.dp), tint = AlertText)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("STOP SPEECH", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AlertText)
                    }
                } else {
                    Button(
                        onClick = onInstantMotivation,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("instant_motivation_button"),
                        enabled = !isGenerating
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Persuade", modifier = Modifier.size(18.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("GIVE ME DISCIPLINE!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun TaskAlarmItem(
    task: TaskAlarm,
    onToggleComplete: () -> Unit,
    onToggleAlarm: () -> Unit,
    onDelete: () -> Unit,
    onPersuadeMe: () -> Unit
) {
    // Accent color based on difficulty
    val diffColor = when (task.difficulty) {
        "Easy" -> SoftCyan
        "Medium" -> BrightGold
        "Hard" -> PrimaryPurple
        else -> BrightGold
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("task_item_${task.id}"),
        shape = RoundedCornerShape(24.dp),
        color = CardBg,
        border = BorderStroke(1.dp, BorderColor),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Status Checkbox
            IconButton(
                onClick = onToggleComplete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("complete_checkbox_${task.id}")
            ) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Toggle Complete",
                    tint = if (task.isCompleted) NeonEmerald else PrimaryPurple,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Center details
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onPersuadeMe() }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = task.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (task.isCompleted) GrayText else DarkText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Difficulty Tag
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = diffColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, diffColor.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = task.difficulty.uppercase(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = diffColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (task.description.isNotEmpty()) {
                    Text(
                        text = task.description,
                        fontSize = 13.sp,
                        color = GrayText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // Time and Points indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "⏰ ${formatTime(task.timeHour, task.timeMinute)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (task.isCompleted) GrayText else PrimaryPurple
                    )

                    Text(
                        text = "⚡ +${task.disciplinePoints} DP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (task.isCompleted) GrayText else NeonEmerald
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right Alarm Toggle and Delete buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Alarm Toggle
                IconButton(
                    onClick = onToggleAlarm,
                    modifier = Modifier.testTag("alarm_toggle_${task.id}")
                ) {
                    Icon(
                        imageVector = if (task.isAlarmEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                        contentDescription = "Toggle Alarm",
                        tint = if (task.isAlarmEnabled) PrimaryPurple else GrayText,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Delete Button
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_task_${task.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete task",
                        tint = AlertText.copy(alpha = 0.8f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(onAddTask: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CardBg,
        border = BorderStroke(1.dp, BorderColor),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("empty_state_view")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = LightPurple,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = "No duties",
                        tint = PrimaryPurple,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "NO DUTIES SCHEDULED, SOLDIER",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkText,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Are you trying to find an excuse to slither back to bed? Set a task, establish an alarm, and get locked in!",
                fontSize = 12.sp,
                color = GrayText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAddTask,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("SET FIRST OBJECTIVE", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int, Int, Boolean, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isAlarmEnabled by remember { mutableStateOf(true) }
    var difficulty by remember { mutableStateOf("Medium") }

    val calendar = Calendar.getInstance()
    var selectedHour by remember { mutableStateOf(calendar.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableStateOf(calendar.get(Calendar.MINUTE)) }

    var isTitleError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = CardBg,
            border = BorderStroke(1.dp, BorderColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("add_task_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "⏰ DEFINE NEW OBJECTIVE",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    letterSpacing = 1.2.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (isTitleError) isTitleError = false
                    },
                    label = { Text("Task Title") },
                    isError = isTitleError,
                    placeholder = { Text("E.g., Morning Cardio, Study Kotlin") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = DarkText,
                        unfocusedTextColor = DarkText,
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = BorderColor,
                        focusedLabelColor = PrimaryPurple,
                        unfocusedLabelColor = GrayText,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_task_title")
                )

                // Description Input
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short Description") },
                    placeholder = { Text("E.g., Stop scrolling social media, just work") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = DarkText,
                        unfocusedTextColor = DarkText,
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = BorderColor,
                        focusedLabelColor = PrimaryPurple,
                        unfocusedLabelColor = GrayText,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_task_description")
                )

                // Time picker row (Simple inline spinner style for reliable execution)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ALARM TIME", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GrayText)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Hour Select
                        NumberSpinner(
                            value = selectedHour,
                            range = 0..23,
                            onValueChange = { selectedHour = it },
                            label = "Hr"
                        )
                        Text(":", color = DarkText, fontWeight = FontWeight.Bold)
                        // Minute Select
                        NumberSpinner(
                            value = selectedMinute,
                            range = 0..59,
                            onValueChange = { selectedMinute = it },
                            label = "Min"
                        )
                    }
                }

                // Difficulty select segmented style
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("DIFFICULTY LEVEL", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GrayText)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Easy", "Medium", "Hard").forEach { diff ->
                            val selected = difficulty == diff
                            val activeColor = when (diff) {
                                "Easy" -> SoftCyan
                                "Medium" -> BrightGold
                                "Hard" -> PrimaryPurple
                                else -> BrightGold
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) activeColor.copy(alpha = 0.15f) else Color.Transparent,
                                border = BorderStroke(1.dp, if (selected) activeColor else BorderColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { difficulty = diff }
                                    .testTag("diff_select_$diff")
                            ) {
                                Text(
                                    text = diff.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) activeColor else GrayText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // Alarm Switch Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Alarm, contentDescription = null, tint = PrimaryPurple)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ENABLE AUDIO ALARM", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkText)
                    }
                    Switch(
                        checked = isAlarmEnabled,
                        onCheckedChange = { isAlarmEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PrimaryPurple,
                            checkedTrackColor = LightPurple,
                            uncheckedThumbColor = GrayText,
                            uncheckedTrackColor = BorderColor.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.testTag("input_alarm_switch")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Actions row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, BorderColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("ABANDON", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                isTitleError = true
                            } else {
                                onConfirm(title, description, selectedHour, selectedMinute, isAlarmEnabled, difficulty)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_task_button")
                    ) {
                        Text("ENGAGE", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun NumberSpinner(
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFF3EDF7),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = String.format("%02d", value),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Column {
                Icon(
                    imageVector = Icons.Default.ArrowDropUp,
                    contentDescription = "Increment",
                    tint = PrimaryPurple,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable {
                            val next = value + 1
                            onValueChange(if (next > range.last) range.first else next)
                        }
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Decrement",
                    tint = PrimaryPurple,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable {
                            val prev = value - 1
                            onValueChange(if (prev < range.first) range.last else prev)
                        }
                )
            }
        }
    }
}

fun formatTime(hour: Int, minute: Int): String {
    val amPm = if (hour < 12) "AM" else "PM"
    val formattedHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return String.format("%02d:%02d %s", formattedHour, minute, amPm)
}
