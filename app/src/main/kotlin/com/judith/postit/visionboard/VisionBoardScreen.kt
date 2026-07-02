package com.judith.postit.visionboard

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.judith.postit.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val WallPlaster = Color(0xFFDCD3C2)
private val WallPlasterLight = Color(0xFFE9E0CE)
private val FrameGoldDeep = Color(0xFF5E4316)
private val FrameGoldBright = Color(0xFFC9A227)
private val FrameGoldGroove = Color(0xFF42300F)
private val FrameGoldHighlight = Color(0xFFEAD08C)
private val MatVelvet = Color(0xFF5A1B2A)
private val ParchmentBackground = Color(0xFFF6EFE2)
private val InkBrown = Color(0xFF3F3226)
private val MutedBrown = Color(0xFF6B5B4B)
private val BranchBrown = Color(0xFFB08968)
private val BubbleFill = Color(0xFFFBF6EC)
private val SaveGreen = Color(0xFF466238)
private val DeleteRust = Color(0xFF8B3A2B)

@Composable
fun VisionBoardScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val viewModel: VisionBoardViewModel = viewModel(factory = VisionBoardViewModelFactory(context))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showAddMenu by remember { mutableStateOf(false) }
    var showTextDialog by remember { mutableStateOf<VisionItemType?>(null) }
    var selectedImage by remember { mutableStateOf<VisionItem?>(null) }
    var editingItemId by remember { mutableStateOf<Long?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { viewModel.addImage(it) } }

    val textItems = uiState.items.filter { it.type != VisionItemType.IMAGE }
    val imageItems = uiState.items.filter { it.type == VisionItemType.IMAGE }

    Box(
        modifier = modifier.fillMaxSize().background(
            Brush.radialGradient(colors = listOf(WallPlasterLight, WallPlaster), radius = 1100f)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(8.dp)
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // The frame: a gilded, multi-banded gold molding over a velvet mat, like a real hung portrait frame.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 20.dp, shape = RoundedCornerShape(4.dp), clip = false)
                    .background(FrameGoldDeep, RoundedCornerShape(4.dp))
                    .padding(3.dp)
                    .background(FrameGoldBright, RoundedCornerShape(3.dp))
                    .padding(8.dp)
                    .background(FrameGoldGroove, RoundedCornerShape(2.dp))
                    .padding(2.dp)
                    .background(FrameGoldHighlight, RoundedCornerShape(2.dp))
                    .padding(3.dp)
                    .background(MatVelvet)
                    .padding(8.dp)
                    .background(ParchmentBackground)
                    .padding(10.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Vision Board",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = InkBrown
                    )
                    Text(
                        text = "Dream it. Root it. Grow it.",
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp,
                        color = MutedBrown,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    if (textItems.isEmpty()) {
                        Text(
                            text = "Tap + to plant your first goal on the tree",
                            color = MutedBrown,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )
                    }
                    VisionTreeBoard(
                        items = textItems,
                        editingItemId = editingItemId,
                        onItemTap = { item -> editingItemId = if (editingItemId == item.id) null else item.id },
                        onSave = { id, text ->
                            viewModel.updateText(id, text)
                            editingItemId = null
                        },
                        onDelete = { id ->
                            viewModel.deleteItem(id)
                            editingItemId = null
                        },
                        onCancelEdit = { editingItemId = null },
                        modifier = Modifier.fillMaxWidth().aspectRatio(0.85f)
                    )

                    if (imageItems.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Inspiration",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = InkBrown,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(imageItems, key = { it.id }) { item ->
                                ImagePolaroid(item = item, onClick = { selectedImage = item })
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }

        Box(modifier = Modifier.align(Alignment.TopEnd).padding(top = 20.dp, end = 20.dp)) {
            IconButton(
                onClick = { showAddMenu = true },
                modifier = Modifier
                    .shadow(elevation = 6.dp, shape = RoundedCornerShape(50))
                    .background(FrameGoldDeep, RoundedCornerShape(50))
                    .border(1.dp, FrameGoldBright, RoundedCornerShape(50))
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add to vision board", tint = FrameGoldHighlight)
            }
            DropdownMenu(expanded = showAddMenu, onDismissRequest = { showAddMenu = false }) {
                DropdownMenuItem(text = { Text("Add image") }, onClick = {
                    showAddMenu = false
                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                })
                DropdownMenuItem(text = { Text("Add quote") }, onClick = {
                    showAddMenu = false
                    showTextDialog = VisionItemType.QUOTE
                })
                DropdownMenuItem(text = { Text("Add goal") }, onClick = {
                    showAddMenu = false
                    showTextDialog = VisionItemType.GOAL
                })
            }
        }
    }

    val pendingType = showTextDialog
    if (pendingType != null) {
        TextItemDialog(
            type = pendingType,
            onDismiss = { showTextDialog = null },
            onConfirm = { text ->
                if (pendingType == VisionItemType.QUOTE) viewModel.addQuote(text) else viewModel.addGoal(text)
                showTextDialog = null
            }
        )
    }

    selectedImage?.let { item ->
        ImageDetailDialog(
            item = item,
            onDismiss = { selectedImage = null },
            onDelete = {
                viewModel.deleteItem(item.id)
                selectedImage = null
            }
        )
    }
}

@Composable
private fun VisionTreeBoard(
    items: List<VisionItem>,
    editingItemId: Long?,
    onItemTap: (VisionItem) -> Unit,
    onSave: (Long, String) -> Unit,
    onDelete: (Long) -> Unit,
    onCancelEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier) {
        val topPadding = maxHeight * 0.16f

        Image(
            painter = painterResource(R.drawable.tree_illustration),
            contentDescription = "Tree of goals",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topPadding, start = 6.dp, end = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowItems.forEach { item ->
                        val isEditing = item.id == editingItemId
                        VisionBubble(
                            item = item,
                            isEditing = isEditing,
                            modifier = Modifier.weight(1f).zIndex(if (isEditing) 1f else 0f),
                            onTap = { onItemTap(item) },
                            onSave = { text -> onSave(item.id, text) },
                            onDelete = { onDelete(item.id) },
                            onCancelEdit = onCancelEdit
                        )
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun VisionBubble(
    item: VisionItem,
    isEditing: Boolean,
    modifier: Modifier = Modifier,
    onTap: () -> Unit,
    onSave: (String) -> Unit,
    onDelete: () -> Unit,
    onCancelEdit: () -> Unit
) {
    if (isEditing) {
        var fieldValue by remember(item.id) { mutableStateOf(item.text.orEmpty()) }
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(item.id) { focusRequester.requestFocus() }

        Column(
            modifier = modifier
                .clip(RoundedCornerShape(18.dp))
                .background(BubbleFill)
                .border(1.5.dp, BranchBrown, RoundedCornerShape(18.dp))
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BasicTextField(
                value = fieldValue,
                onValueChange = { fieldValue = it },
                textStyle = TextStyle(fontSize = 12.sp, color = InkBrown, textAlign = TextAlign.Center),
                maxLines = 2,
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(onClick = { onSave(fieldValue) }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.Check, contentDescription = "Save", tint = SaveGreen, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = DeleteRust, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onCancelEdit, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Cancel", tint = MutedBrown, modifier = Modifier.size(16.dp))
                }
            }
        }
    } else {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(50))
                .background(BubbleFill)
                .border(1.dp, BranchBrown, RoundedCornerShape(50))
                .clickable(onClick = onTap)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.text.orEmpty(),
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                color = InkBrown
            )
        }
    }
}

@Composable
private fun ImagePolaroid(item: VisionItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(110.dp).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(
            modifier = Modifier.padding(6.dp).fillMaxWidth().aspectRatio(1f).background(Color(0xFFEAE2D2))
        ) {
            val bitmap = remember(item.imagePath) { item.imagePath?.let { BitmapFactory.decodeFile(it) } }
            bitmap?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = "Vision board image",
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun ImageDetailDialog(item: VisionItem, onDismiss: () -> Unit, onDelete: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Image") },
        text = {
            val bitmap = remember(item.imagePath) { item.imagePath?.let { BitmapFactory.decodeFile(it) } }
            bitmap?.let {
                Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { Button(onClick = onDelete) { Text("Delete") } },
        dismissButton = { Button(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun TextItemDialog(type: VisionItemType, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    val label = if (type == VisionItemType.QUOTE) "Quote" else "Goal"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add $label") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text(label) }
            )
        },
        confirmButton = { Button(onClick = { onConfirm(text) }) { Text("Add") } },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancel") } }
    )
}
