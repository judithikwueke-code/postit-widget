package com.judith.postit.habits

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val PageBlush = Color(0xFFFBE9F1)
private val CardWhite = Color(0xFFFFFFFF)
private val TitlePink = Color(0xFFF2779E)
private val TitlePurple = Color(0xFF9B6FD6)
private val InkDeep = Color(0xFF3A2E4D)
private val CircleOutline = Color(0xFFC9BEEA)
private val PillColors = listOf(
    Color(0xFF4FB8AE),
    Color(0xFFD9A93C),
    Color(0xFFF2A6C6),
    Color(0xFFB6A6E8)
)

@Composable
fun HabitsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val viewModel: HabitsViewModel = viewModel(factory = HabitsViewModelFactory(context))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var newHabitName by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxSize().background(PageBlush).padding(16.dp)
    ) {
        Text(
            text = "HEALTHY",
            color = TitlePink,
            fontWeight = FontWeight.Black,
            fontSize = 16.sp,
            letterSpacing = 3.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "HABITS",
            color = TitlePurple,
            fontWeight = FontWeight.Black,
            fontSize = 30.sp,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "🌸 🌼 💜 🌷 🌸",
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 14.dp)
        )

        Card(
            modifier = Modifier.fillMaxSize(),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                if (uiState.habits.isEmpty()) {
                    Text(
                        text = "No habits yet — add one below",
                        color = InkDeep.copy(alpha = 0.5f),
                        modifier = Modifier.weight(1f).padding(top = 24.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        itemsIndexed(uiState.habits, key = { _, habit -> habit.id }) { index, habit ->
                            HabitRow(
                                name = habit.name,
                                streak = habit.currentStreak,
                                doneToday = habit.doneToday,
                                pillColor = PillColors[index % PillColors.size],
                                onToggle = { viewModel.markDoneToday(habit.id) },
                                onDelete = { viewModel.deleteHabit(habit.id) }
                            )
                        }
                    }
                }

                AddHabitRow(
                    value = newHabitName,
                    onValueChange = { newHabitName = it },
                    onAdd = {
                        viewModel.addHabit(newHabitName)
                        newHabitName = ""
                    }
                )
            }
        }
    }
}

@Composable
private fun HabitRow(
    name: String,
    streak: Int,
    doneToday: Boolean,
    pillColor: Color,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(50))
                .background(pillColor)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            if (streak > 0) {
                Text(text = "🔥${streak}d", color = Color.White, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (doneToday) pillColor else Color.Transparent)
                .border(2.dp, if (doneToday) pillColor else CircleOutline, CircleShape)
                .clickable(enabled = !doneToday, onClick = onToggle),
            contentAlignment = Alignment.Center
        ) {
            if (doneToday) {
                Icon(Icons.Filled.Check, contentDescription = "Done today", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }

        IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Filled.Close, contentDescription = "Delete habit", tint = InkDeep.copy(alpha = 0.35f), modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun AddHabitRow(value: String, onValueChange: (String) -> Unit, onAdd: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(50))
                .background(PageBlush)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            if (value.isEmpty()) {
                Text(text = "Add a habit...", color = InkDeep.copy(alpha = 0.4f), fontSize = 14.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(color = InkDeep, fontSize = 14.sp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        IconButton(
            onClick = onAdd,
            modifier = Modifier.size(36.dp).clip(CircleShape).background(TitlePurple)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add habit", tint = Color.White)
        }
    }
}
