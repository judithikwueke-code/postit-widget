package com.judith.postit.goals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val PlannerNavy = Color(0xFF14123A)
private val PlannerYellow = Color(0xFFF2C14E)
private val PlannerPink = Color(0xFFF25C9B)
private val SmartPurple = Color(0xFF6C4FD6)
private val SmartBlue = Color(0xFF2F8FE0)
private val SmartGreen = Color(0xFF4CAF6D)
private val SmartOrange = Color(0xFFF2934E)
private val PageBg = Color(0xFFF7F5FB)
private val InkDark = Color(0xFF221F3D)
private val InkMuted = Color(0xFF6E6B8A)

@Composable
fun GoalsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val viewModel: GoalsViewModel = viewModel(factory = GoalsViewModelFactory(context))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var openGoalId by remember { mutableStateOf<Long?>(null) }

    val openGoal = uiState.goals.find { it.id == openGoalId }
    if (openGoal != null) {
        GoalDetailView(
            goal = openGoal,
            onBack = { openGoalId = null },
            onSave = { updated -> viewModel.saveGoal(updated) },
            onDelete = {
                viewModel.deleteGoal(openGoal.id)
                openGoalId = null
            }
        )
    } else {
        GoalsListView(
            modifier = modifier,
            uiState = uiState,
            onOpenGoal = { id -> openGoalId = id },
            onToggleDone = { id, done -> viewModel.toggleDone(id, done) },
            onDeleteGoal = { id -> viewModel.deleteGoal(id) },
            onAddGoal = { text -> viewModel.addGoal(text) { newId -> openGoalId = newId } }
        )
    }
}

@Composable
private fun GoalsListView(
    modifier: Modifier,
    uiState: GoalsUiState,
    onOpenGoal: (Long) -> Unit,
    onToggleDone: (Long, Boolean) -> Unit,
    onDeleteGoal: (Long) -> Unit,
    onAddGoal: (String) -> Unit
) {
    var newGoalText by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize().background(PageBg)) {
        Column(modifier = Modifier.fillMaxWidth().background(PlannerNavy).padding(20.dp)) {
            Text(text = "Daily", color = PlannerYellow, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text(text = "SMART GOALS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 28.sp, letterSpacing = 1.sp)
            Text(
                text = "Plan with clarity. Focus with purpose.",
                color = PlannerPink,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                text = "${uiState.completed}/${uiState.total} done today",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (uiState.goals.isEmpty()) {
            Text(
                text = "No goals yet — add one below",
                color = InkMuted,
                modifier = Modifier.weight(1f).padding(24.dp)
            )
        } else {
            LazyColumn(modifier = Modifier.weight(1f).padding(16.dp)) {
                items(uiState.goals, key = { it.id }) { goal ->
                    GoalCard(
                        goal = goal,
                        onOpen = { onOpenGoal(goal.id) },
                        onToggleDone = { onToggleDone(goal.id, !goal.isDone) },
                        onDelete = { onDeleteGoal(goal.id) }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White)
                    .border(1.dp, SmartPurple.copy(alpha = 0.3f), RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (newGoalText.isEmpty()) {
                    Text(text = "Add a goal...", color = InkMuted, fontSize = 14.sp)
                }
                BasicTextField(
                    value = newGoalText,
                    onValueChange = { newGoalText = it },
                    textStyle = TextStyle(color = InkDark, fontSize = 14.sp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            IconButton(
                onClick = {
                    if (newGoalText.isNotBlank()) {
                        onAddGoal(newGoalText)
                        newGoalText = ""
                    }
                },
                modifier = Modifier.size(40.dp).clip(CircleShape).background(PlannerNavy)
            ) {
                Text(text = "+", color = PlannerYellow, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun GoalCard(goal: Goal, onOpen: () -> Unit, onToggleDone: () -> Unit, onDelete: () -> Unit) {
    val stepsDone = goal.actionSteps.count { it.isDone }
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable(onClick = onOpen),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (goal.isDone) SmartGreen else Color.Transparent)
                    .border(2.dp, if (goal.isDone) SmartGreen else InkMuted.copy(alpha = 0.4f), CircleShape)
                    .clickable(onClick = onToggleDone),
                contentAlignment = Alignment.Center
            ) {
                if (goal.isDone) {
                    Icon(Icons.Filled.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = goal.specific.ifBlank { "Untitled goal" },
                    color = InkDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    textDecoration = if (goal.isDone) TextDecoration.LineThrough else null
                )
                Text(text = "$stepsDone/4 steps · tap to plan", color = InkMuted, fontSize = 12.sp)
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.Close, contentDescription = "Delete goal", tint = InkMuted, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun GoalDetailView(goal: Goal, onBack: () -> Unit, onSave: (Goal) -> Unit, onDelete: () -> Unit) {
    var specific by remember(goal.id) { mutableStateOf(goal.specific) }
    var measurable by remember(goal.id) { mutableStateOf(goal.measurable) }
    var achievable by remember(goal.id) { mutableStateOf(goal.achievable) }
    var resourcesNeeded by remember(goal.id) { mutableStateOf(goal.resourcesNeeded) }
    var relevant by remember(goal.id) { mutableStateOf(goal.relevant) }
    var startTime by remember(goal.id) { mutableStateOf(goal.startTime) }
    var targetTime by remember(goal.id) { mutableStateOf(goal.targetCompletionTime) }
    var achievedStatus by remember(goal.id) { mutableStateOf(goal.achievedStatus) }
    var whatWentWell by remember(goal.id) { mutableStateOf(goal.whatWentWell) }
    var challenges by remember(goal.id) { mutableStateOf(goal.challenges) }
    var improveTomorrow by remember(goal.id) { mutableStateOf(goal.improveTomorrow) }
    var steps by remember(goal.id) { mutableStateOf(goal.actionSteps) }

    fun currentGoal() = goal.copy(
        specific = specific,
        measurable = measurable,
        achievable = achievable,
        resourcesNeeded = resourcesNeeded,
        relevant = relevant,
        startTime = startTime,
        targetCompletionTime = targetTime,
        achievedStatus = achievedStatus,
        whatWentWell = whatWentWell,
        challenges = challenges,
        improveTomorrow = improveTomorrow,
        actionSteps = steps
    )

    Column(modifier = Modifier.fillMaxSize().background(PageBg)) {
        Column(modifier = Modifier.fillMaxWidth().background(PlannerNavy).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onSave(currentGoal()); onBack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Daily", color = PlannerYellow, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = "SMART GOAL PLANNER", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                }
                Text(text = "🎯✨", fontSize = 22.sp)
            }
            Text(
                text = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d")),
                color = PlannerPink,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 48.dp, top = 2.dp)
            )
        }

        LazyColumn(modifier = Modifier.weight(1f).padding(16.dp)) {
            item {
                SmartSection(letter = "S", label = "SPECIFIC", color = SmartPurple, question = "What exactly do I want to accomplish today?") {
                    PlainTextArea(value = specific, onValueChange = { specific = it }, minLines = 2)
                }
            }
            item {
                SmartSection(letter = "M", label = "MEASURABLE", color = SmartBlue, question = "How will I know I've completed it?") {
                    PlainTextArea(value = measurable, onValueChange = { measurable = it }, minLines = 2)
                }
            }
            item {
                SmartSection(letter = "A", label = "ACHIEVABLE", color = SmartGreen, question = "Is this realistic for today?") {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            YesNoOption("Yes", achievable == true) { achievable = if (achievable == true) null else true }
                            Spacer(modifier = Modifier.width(16.dp))
                            YesNoOption("No (adjust the goal)", achievable == false) { achievable = if (achievable == false) null else false }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Resources needed:", color = InkMuted, fontSize = 12.sp)
                        PlainTextArea(value = resourcesNeeded, onValueChange = { resourcesNeeded = it }, minLines = 1)
                    }
                }
            }
            item {
                SmartSection(letter = "R", label = "RELEVANT", color = SmartOrange, question = "Why is this important?") {
                    PlainTextArea(value = relevant, onValueChange = { relevant = it }, minLines = 2)
                }
            }
            item {
                SmartSection(letter = "T", label = "TIME-BOUND", color = PlannerPink, question = "When will I complete it?") {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Start time", color = InkMuted, fontSize = 12.sp)
                            PlainTextArea(value = startTime, onValueChange = { startTime = it }, minLines = 1)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Target completion", color = InkMuted, fontSize = 12.sp)
                            PlainTextArea(value = targetTime, onValueChange = { targetTime = it }, minLines = 1)
                        }
                    }
                }
            }

            item {
                SectionHeaderCard(title = "ACTION STEPS", color = SmartPurple)
                Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(12.dp)) {
                    steps.forEachIndexed { index, step ->
                        ActionStepRow(
                            step = step,
                            color = listOf(SmartPurple, SmartBlue, SmartGreen, SmartOrange).getOrElse(index) { SmartPurple },
                            onChange = { updated ->
                                steps = steps.toMutableList().also { it[index] = updated }
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                SectionHeaderCard(title = "END-OF-DAY REFLECTION", color = PlannerPink)
                Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(14.dp)) {
                    Text(text = "Did I achieve my goal?", color = InkDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        StatusPill("Yes", SmartGreen, achievedStatus == "YES") { achievedStatus = if (achievedStatus == "YES") null else "YES" }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusPill("Partially", PlannerYellow, achievedStatus == "PARTIALLY") { achievedStatus = if (achievedStatus == "PARTIALLY") null else "PARTIALLY" }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusPill("No", SmartOrange, achievedStatus == "NO") { achievedStatus = if (achievedStatus == "NO") null else "NO" }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "⭐ What went well?", color = InkDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    PlainTextArea(value = whatWentWell, onValueChange = { whatWentWell = it }, minLines = 2)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "⚠️ What challenges did I face?", color = InkDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    PlainTextArea(value = challenges, onValueChange = { challenges = it }, minLines = 2)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "📈 What will I improve tomorrow?", color = InkDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    PlainTextArea(value = improveTomorrow, onValueChange = { improveTomorrow = it }, minLines = 2)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PlannerNavy),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "\"A goal without a plan is just a wish.\"",
                        color = PlannerYellow,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        text = "Delete goal",
                        color = SmartOrange,
                        fontSize = 13.sp,
                        modifier = Modifier.clickable(onClick = onDelete)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(PlannerNavy)
                        .clickable { onSave(currentGoal()); onBack() }
                        .padding(vertical = 14.dp)
                ) {
                    Text(text = "Save plan", color = PlannerYellow, fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun SmartSection(letter: String, label: String, color: Color, question: String, content: @Composable () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Column(
            modifier = Modifier.width(64.dp).clip(RoundedCornerShape(12.dp)).background(color).padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = letter, color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp)
            Text(text = label, color = Color.White, fontSize = 8.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 2.dp))
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(color.copy(alpha = 0.08f))
                .padding(12.dp)
        ) {
            Text(text = question, color = InkDark, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(6.dp))
            content()
        }
    }
}

@Composable
private fun SectionHeaderCard(title: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            .background(color)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 1.sp)
    }
}

@Composable
private fun PlainTextArea(value: String, onValueChange: (String) -> Unit, minLines: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .border(1.dp, InkMuted.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        if (value.isEmpty()) {
            Text(text = "...", color = InkMuted.copy(alpha = 0.5f), fontSize = 13.sp)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(color = InkDark, fontSize = 13.sp),
            minLines = minLines,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun YesNoOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (selected) SmartGreen else Color.White)
                .border(1.5.dp, SmartGreen, RoundedCornerShape(3.dp))
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, color = InkDark, fontSize = 12.sp)
    }
}

@Composable
private fun StatusPill(label: String, color: Color, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) color else Color.White)
            .border(1.5.dp, color, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text = label, color = if (selected) Color.White else color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ActionStepRow(step: ActionStep, color: Color, onChange: (ActionStep) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(26.dp).clip(CircleShape).background(color),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "${step.stepNumber}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(PageBg)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            if (step.task.isEmpty()) {
                Text(text = "Task...", color = InkMuted.copy(alpha = 0.5f), fontSize = 12.sp)
            }
            BasicTextField(
                value = step.task,
                onValueChange = { onChange(step.copy(task = it)) },
                textStyle = TextStyle(color = InkDark, fontSize = 12.sp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .width(74.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(PageBg)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            if (step.deadline.isEmpty()) {
                Text(text = "Due", color = InkMuted.copy(alpha = 0.5f), fontSize = 12.sp)
            }
            BasicTextField(
                value = step.deadline,
                onValueChange = { onChange(step.copy(deadline = it)) },
                textStyle = TextStyle(color = InkDark, fontSize = 12.sp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (step.isDone) color else Color.White)
                .border(1.5.dp, color, RoundedCornerShape(4.dp))
                .clickable { onChange(step.copy(isDone = !step.isDone)) },
            contentAlignment = Alignment.Center
        ) {
            if (step.isDone) {
                Icon(Icons.Filled.Check, contentDescription = "Step done", tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
    }
}
