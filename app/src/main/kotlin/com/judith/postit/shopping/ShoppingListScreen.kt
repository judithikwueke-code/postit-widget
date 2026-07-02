package com.judith.postit.shopping

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val VoidBlack = Color(0xFF0E0B10)
private val GlowGreenTop = Color(0xFF223017)
private val GlowPink = Color(0xFFFF6FA0)
private val PaperCream = Color(0xFFFFFBF0)
private val InkNavy = Color(0xFF1C1B4D)
private val CheckBlue = Color(0xFF4FC3F7)
private val RuleLine = Color(0xFFEAD9B8)

@Composable
fun ShoppingListScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val viewModel: ShoppingListViewModel = viewModel(factory = ShoppingListViewModelFactory(context))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var newItemText by remember { mutableStateOf("") }

    Box(
        modifier = modifier.fillMaxSize().background(
            Brush.verticalGradient(colors = listOf(GlowGreenTop, VoidBlack, VoidBlack))
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            Box {
                Text(text = "🍒", fontSize = 30.sp, modifier = Modifier.align(Alignment.TopStart).padding(start = 4.dp))
                Text(text = "✨", fontSize = 14.sp, modifier = Modifier.align(Alignment.TopStart).padding(start = 0.dp, top = 36.dp))
                Text(text = "🍒", fontSize = 30.sp, modifier = Modifier.align(Alignment.TopEnd).padding(end = 4.dp))
                Text(text = "✨", fontSize = 14.sp, modifier = Modifier.align(Alignment.TopEnd).padding(end = 0.dp, top = 36.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 36.dp)
                        .aspectRatio(0.62f)
                        .shadow(elevation = 36.dp, shape = ArchShape(), ambientColor = GlowPink, spotColor = GlowPink)
                        .clip(ArchShape())
                        .background(GlowPink)
                        .padding(9.dp)
                        .clip(ArchShape())
                        .background(PaperCream)
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(top = 46.dp, start = 22.dp, end = 22.dp, bottom = 16.dp)) {
                        Text(
                            text = "SHOPPING\nLIST",
                            color = InkNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            letterSpacing = 2.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 26.sp,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (uiState.items.any { it.isDone }) {
                            Text(
                                text = "Clear completed",
                                color = InkNavy.copy(alpha = 0.55f),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .clickable { viewModel.clearCompleted() }
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (uiState.items.isEmpty()) {
                            Text(
                                text = "List is empty — add something below",
                                color = InkNavy.copy(alpha = 0.5f),
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f).padding(top = 12.dp)
                            )
                        } else {
                            LazyColumn(modifier = Modifier.weight(1f)) {
                                items(uiState.items, key = { it.id }) { item ->
                                    ChecklistRow(
                                        text = item.text,
                                        isDone = item.isDone,
                                        onToggle = { checked -> viewModel.toggleDone(item.id, checked) },
                                        onDelete = { viewModel.deleteItem(item.id) }
                                    )
                                }
                            }
                        }

                        AddItemRow(
                            value = newItemText,
                            onValueChange = { newItemText = it },
                            onAdd = {
                                viewModel.addItem(newItemText)
                                newItemText = ""
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun ChecklistRow(text: String, isDone: Boolean, onToggle: (Boolean) -> Unit, onDelete: () -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggle(!isDone) }
                .padding(vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .border(2.dp, CheckBlue, RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (isDone) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = CheckBlue, modifier = Modifier.size(13.dp))
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                color = InkNavy,
                fontSize = 15.sp,
                textDecoration = if (isDone) TextDecoration.LineThrough else null,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.Close, contentDescription = "Remove item", tint = InkNavy.copy(alpha = 0.35f), modifier = Modifier.size(13.dp))
            }
        }
        HorizontalDivider(color = RuleLine, thickness = 1.dp)
    }
}

@Composable
private fun AddItemRow(value: String, onValueChange: (String) -> Unit, onAdd: () -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .border(2.dp, CheckBlue.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(text = "Add item...", color = InkNavy.copy(alpha = 0.35f), fontSize = 15.sp)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = TextStyle(color = InkNavy, fontSize = 15.sp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            IconButton(onClick = onAdd, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.Add, contentDescription = "Add item", tint = CheckBlue, modifier = Modifier.size(18.dp))
            }
        }
        HorizontalDivider(color = RuleLine, thickness = 1.dp)
    }
}

private class ArchShape(private val bottomCornerRadius: Dp = 14.dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        val archRadius = w / 2f
        val corner = with(density) { bottomCornerRadius.toPx() }.coerceAtMost(archRadius)
        val path = Path().apply {
            moveTo(0f, archRadius)
            arcTo(Rect(0f, 0f, w, archRadius * 2f), 180f, 180f, false)
            lineTo(w, h - corner)
            arcTo(Rect(w - corner * 2f, h - corner * 2f, w, h), 0f, 90f, false)
            lineTo(corner, h)
            arcTo(Rect(0f, h - corner * 2f, corner * 2f, h), 90f, 90f, false)
            close()
        }
        return Outline.Generic(path)
    }
}
