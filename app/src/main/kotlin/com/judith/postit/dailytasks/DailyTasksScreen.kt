package com.judith.postit.dailytasks

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.judith.postit.gmail.GmailRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PageBg = Color(0xFFF4F3FA)
private val CardWhite = Color.White
private val AccentPurple = Color(0xFF6C5CE7)
private val AccentPurpleLight = Color(0xFFEDEAFB)
private val InkDark = Color(0xFF1E1B2E)
private val InkMuted = Color(0xFF8B879E)
private val PriorityHigh = Color(0xFFE85C5C)
private val PriorityMedium = Color(0xFFE0924A)
private val PriorityLow = Color(0xFF4CAF6D)
private val ActiveGreen = Color(0xFF4CAF6D)

@Composable
fun DailyTasksScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val viewModel: DailyTasksViewModel = viewModel(factory = DailyTasksViewModelFactory(context))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) viewModel.refreshCalendar() }

    val gmailSignInLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { viewModel.refreshGmail() }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR)
        if (granted == PackageManager.PERMISSION_GRANTED) viewModel.refreshCalendar()
        if (GmailRepository.isConnected(context)) viewModel.refreshGmail()
    }

    LazyColumn(modifier = modifier.fillMaxSize().background(PageBg).padding(16.dp)) {
        item {
            Text(text = "Good morning, Judith 👋", color = InkMuted, fontSize = 14.sp)
            Text(text = "Your Daily Tasks", color = InkDark, fontWeight = FontWeight.Black, fontSize = 26.sp)
            Text(text = "AI-powered. Always on top of what matters.", color = InkMuted, fontSize = 13.sp, modifier = Modifier.padding(bottom = 16.dp))
        }

        item {
            AiAssistantCard(
                gmailConnected = uiState.gmailConnected,
                calendarConnected = uiState.calendarConnected,
                onRescan = {
                    viewModel.refreshCalendar()
                    viewModel.refreshGmail()
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            Text(text = "Today at a glance", color = InkDark, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(Icons.Filled.Check, AccentPurple, AccentPurpleLight, "${uiState.greetingTasks.size}", "Tasks")
                StatTile(Icons.Filled.DateRange, Color(0xFF4A90D9), Color(0xFFE3EEFC), "${uiState.events.size}", "Events")
                StatTile(Icons.Filled.Notifications, PriorityHigh, Color(0xFFFBE3E3), "${uiState.greetingTasks.count { it.priority == TaskPriority.HIGH }}", "High pri.")
                StatTile(Icons.Filled.Refresh, PriorityLow, Color(0xFFE3F5E8), "${uiState.habitsDoneToday}/${uiState.habitsTotal}", "Habits")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            ConnectedSourcesCard(
                calendarConnected = uiState.calendarConnected,
                gmailConnected = uiState.gmailConnected,
                onToggleCalendar = { enabled ->
                    if (enabled) calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                },
                onToggleGmail = { enabled ->
                    if (enabled) {
                        gmailSignInLauncher.launch(GmailRepository.getSignInClient(context).signInIntent)
                    } else {
                        GmailRepository.signOut(context)
                        viewModel.refreshGmail()
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            Text(text = "Tasks for Today", color = InkDark, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 8.dp))
        }

        if (uiState.greetingTasks.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = CardWhite), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Nothing due today — connect a source above or add one manually.", color = InkMuted, fontSize = 13.sp, modifier = Modifier.padding(16.dp))
                }
            }
        } else {
            TaskPriority.entries.forEach { priority ->
                val tasksInGroup = uiState.greetingTasks.filter { it.priority == priority }
                if (tasksInGroup.isNotEmpty()) {
                    item {
                        Text(
                            text = "${priority.name} PRIORITY",
                            color = when (priority) {
                                TaskPriority.HIGH -> PriorityHigh
                                TaskPriority.MEDIUM -> PriorityMedium
                                TaskPriority.LOW -> PriorityLow
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
                        )
                    }
                    items(tasksInGroup) { task ->
                        TaskRow(task = task, onToggle = { viewModel.toggleTask(task) })
                    }
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(AccentPurpleLight)
                    .clickable { showAddDialog = true }
                    .padding(vertical = 12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Add, contentDescription = "Add manual task", tint = AccentPurple, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Add Manual Task", color = AccentPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            UpcomingEventsCard(events = uiState.events)
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AccentPurpleLight),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "✨ You've got this, Judith! ✨", color = InkDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(text = "Stay focused, one task at a time.", color = InkMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New task") },
            text = {
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = TextStyle(color = InkDark, fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = { viewModel.addManualTask(title); showAddDialog = false }) { Text("Add") }
            },
            dismissButton = {
                Button(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AiAssistantCard(gmailConnected: Boolean, calendarConnected: Boolean, onRescan: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AccentPurpleLight),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "✨", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "AI Assistant", color = InkDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFDCF3E1)).padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(ActiveGreen))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Active", color = ActiveGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(
                    text = "I've scanned your connected accounts and found tasks for today.",
                    color = InkMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 6.dp, bottom = 10.dp)
                )
                Row {
                    if (calendarConnected) SourcePill("📅 Calendar")
                    if (gmailConnected) SourcePill("📧 Gmail")
                    if (!calendarConnected && !gmailConnected) {
                        Text(text = "No sources connected yet", color = InkMuted, fontSize = 11.sp)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AccentPurple)
                        .clickable(onClick = onRescan)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(text = "🔄 Rescan Now", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            Text(text = "🤖", fontSize = 48.sp)
        }
    }
}

@Composable
private fun SourcePill(label: String) {
    Box(
        modifier = Modifier
            .padding(end = 6.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text = label, color = InkDark, fontSize = 11.sp)
    }
}

@Composable
private fun StatTile(icon: androidx.compose.ui.graphics.vector.ImageVector, iconColor: Color, bgColor: Color, value: String, label: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.width(80.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
            Text(text = value, color = InkDark, fontWeight = FontWeight.Black, fontSize = 17.sp, modifier = Modifier.padding(top = 6.dp))
            Text(text = label, color = InkMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun ConnectedSourcesCard(
    calendarConnected: Boolean,
    gmailConnected: Boolean,
    onToggleCalendar: (Boolean) -> Unit,
    onToggleGmail: (Boolean) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = CardWhite), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Connected Sources", color = InkDark, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
            SourceRow("📧", "Gmail", gmailConnected, onToggleGmail)
            SourceRow("📅", "Google Calendar", calendarConnected, onToggleCalendar)
        }
    }
}

@Composable
private fun SourceRow(emoji: String, label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = emoji, fontSize = 16.sp)
        Text(text = label, color = InkDark, fontSize = 13.sp, modifier = Modifier.padding(start = 10.dp).weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = ActiveGreen)
        )
    }
}

@Composable
private fun TaskRow(task: DailyTask, onToggle: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (task.isDone) AccentPurple else Color.Transparent)
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                if (task.isDone) {
                    Icon(Icons.Filled.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(14.dp))
                } else {
                    Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(Color.White))
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = task.title, color = InkDark, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                Text(text = task.subtitle, color = InkMuted, fontSize = 11.sp)
            }
            if (task.timeLabel.isNotBlank()) {
                Text(text = task.timeLabel, color = InkMuted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun UpcomingEventsCard(events: List<CalendarEvent>) {
    Card(colors = CardDefaults.cardColors(containerColor = CardWhite), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Upcoming Events", color = InkDark, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
            if (events.isEmpty()) {
                Text(text = "No events today, or Calendar isn't connected yet.", color = InkMuted, fontSize = 12.sp)
            } else {
                val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
                events.forEach { event ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(text = timeFormat.format(Date(event.startMillis)), color = AccentPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.width(72.dp))
                        Text(text = event.title, color = InkDark, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
