package com.judith.postit.mealplanner

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val PageBg = Color(0xFFFAF8F3)
private val DayHeaderBg = Color(0xFF1B2A4A)
private val DayCellBg = Color(0xFFFBF6EC)
private val InkDark = Color(0xFF22324A)
private val GridLine = Color(0xFFD8D2C4)
private val ColumnDivider = Color(0xFFB8AFA0)

private data class ColumnStyle(val label: String, val icon: String, val headerColor: Color, val tintColor: Color)

private val columnStyles = listOf(
    ColumnStyle("BREAKFAST", "☀️", Color(0xFFE0924A), Color(0xFFFCEEDD)),
    ColumnStyle("LUNCH", "🥬", Color(0xFF6B9C5A), Color(0xFFEAF3E5)),
    ColumnStyle("DINNER", "🍽️", Color(0xFFD9735A), Color(0xFFFBE8E3)),
    ColumnStyle("SNACKS", "🍎", Color(0xFF9B7FC4), Color(0xFFF0EAF8)),
    ColumnStyle("NOTES / PREP", "📝", Color(0xFF3D8FA3), Color(0xFFE3F1F4))
)

private const val HEADER_HEIGHT = 48
private const val ROW_HEIGHT = 76
private const val DAY_COL_WIDTH = 68
private const val MEAL_COL_WIDTH = 138
private val GRID_HEIGHT = (HEADER_HEIGHT + ROW_HEIGHT * 7).dp

@Composable
fun MealPlannerScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val viewModel: MealPlannerViewModel = viewModel(factory = MealPlannerViewModelFactory(context))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize().background(PageBg)) {
        Text(
            text = "Weekly Meal Planner",
            color = InkDark,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp)
        ) {
            DayColumn()
            VerticalDivider()
            columnStyles.forEachIndexed { slotIndex, style ->
                val slot = mealSlots[slotIndex]
                MealColumn(
                    style = style,
                    values = dayLabels.indices.map { day -> uiState.mealsByDay.getOrNull(day)?.get(slot).orEmpty() },
                    onValueChange = { day, text -> viewModel.setMeal(day, slot, text) }
                )
                VerticalDivider()
            }
        }
    }
}

@Composable
private fun DayColumn() {
    Column {
        Box(
            modifier = Modifier
                .width(DAY_COL_WIDTH.dp)
                .height(HEADER_HEIGHT.dp)
                .background(DayHeaderBg),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "DAY", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        dayLabels.forEachIndexed { index, day ->
            Column(
                modifier = Modifier
                    .width(DAY_COL_WIDTH.dp)
                    .height(ROW_HEIGHT.dp)
                    .background(if (index % 2 == 0) DayCellBg else DayCellBg.copy(alpha = 0.5f)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer()
                Text(text = "🌿", fontSize = 12.sp)
                Text(text = day.take(3).uppercase(), color = InkDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                DashedDivider()
            }
        }
    }
}

@Composable
private fun Spacer() {
    Box(modifier = Modifier.height(10.dp))
}

@Composable
private fun MealColumn(style: ColumnStyle, values: List<String>, onValueChange: (Int, String) -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .width(MEAL_COL_WIDTH.dp)
                .height(HEADER_HEIGHT.dp)
                .background(style.headerColor)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = style.icon, fontSize = 13.sp)
            Text(
                text = style.label,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
        values.forEachIndexed { day, value ->
            var fieldValue by remember(value) { mutableStateOf(value) }
            Column(
                modifier = Modifier
                    .width(MEAL_COL_WIDTH.dp)
                    .height(ROW_HEIGHT.dp)
                    .background(if (day % 2 == 0) style.tintColor else style.tintColor.copy(alpha = 0.55f))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (fieldValue.isEmpty()) {
                        Text(text = "···", color = InkDark.copy(alpha = 0.3f), fontSize = 12.sp)
                    }
                    BasicTextField(
                        value = fieldValue,
                        onValueChange = {
                            fieldValue = it
                            onValueChange(day, it)
                        },
                        textStyle = TextStyle(color = InkDark, fontSize = 12.sp),
                        modifier = Modifier.fillMaxSize()
                    )
                }
                DashedDivider()
            }
        }
    }
}

@Composable
private fun VerticalDivider() {
    Box(modifier = Modifier.width(1.5.dp).height(GRID_HEIGHT).background(ColumnDivider))
}

@Composable
private fun DashedDivider() {
    val color = GridLine
    Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = color,
            start = Offset(4.dp.toPx(), 0f),
            end = Offset(size.width - 4.dp.toPx(), 0f),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
        )
    }
}
