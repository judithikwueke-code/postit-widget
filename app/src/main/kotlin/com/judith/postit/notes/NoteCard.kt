package com.judith.postit.notes

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import com.judith.postit.NoteRepository
import com.judith.postit.PaperColors
import com.judith.postit.PinRed
import com.judith.postit.R
import com.judith.postit.paperColorFor
import com.judith.postit.widget.PostitWidget
import kotlinx.coroutines.launch

internal val InkColor = Color(0xFF1A1A2E)
internal val CardShape = RoundedCornerShape(18.dp)

/**
 * The sticky-note card UI, shared between MainActivity's animated popup
 * presentation and the Hub's plain "Notes" tab presentation. Owns its own
 * note text / color state and persistence — callers only control sizing,
 * transient open/close transforms (via [modifier]), and whether a close
 * affordance is shown at all.
 */
@Composable
fun NoteCard(
    modifier: Modifier = Modifier,
    showCloseButton: Boolean = true,
    onClose: (() -> Unit)? = null,
    onSaved: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var noteText by remember { mutableStateOf(NoteRepository.DEFAULT_NOTE) }
    var paperColorIndex by remember { mutableStateOf<Int?>(null) }
    var showColorPicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        noteText = NoteRepository.readNote(context)
        paperColorIndex = NoteRepository.readPaperColorIndex(context)
    }

    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                noteText = if (noteText.isBlank()) spoken else "$noteText $spoken"
            }
        }
    }

    val handwriting = remember { FontFamily(Font(R.font.caveat_regular)) }
    val paperColor = paperColorFor(paperColorIndex)
    val cardGradient = Brush.verticalGradient(listOf(lerp(paperColor, Color.White, 0.18f), paperColor))

    Box(modifier = modifier.background(cardGradient, CardShape)) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            if (noteText.isEmpty()) {
                Text(
                    text = NoteRepository.PLACEHOLDER_TEXT,
                    color = InkColor.copy(alpha = 0.45f),
                    fontFamily = handwriting,
                    fontSize = 26.sp
                )
            }
            BasicTextField(
                value = noteText,
                onValueChange = { noteText = it },
                modifier = Modifier.fillMaxSize(),
                textStyle = TextStyle(
                    fontFamily = handwriting,
                    color = InkColor,
                    fontSize = 26.sp
                ),
                cursorBrush = SolidColor(InkColor)
            )
        }

        FilledTonalIconButton(
            onClick = {
                scope.launch {
                    NoteRepository.saveNote(context, noteText)
                    PostitWidget().updateAll(context)
                    onSaved()
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .size(36.dp)
        ) {
            Icon(Icons.Filled.Check, contentDescription = "Save", modifier = Modifier.size(18.dp))
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .size(36.dp)
                .background(Color.Black.copy(alpha = 0.08f), CircleShape)
                .clickable {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your note")
                    }
                    if (intent.resolveActivity(context.packageManager) != null) {
                        voiceLauncher.launch(intent)
                    } else {
                        Toast.makeText(context, "Voice input not available", Toast.LENGTH_SHORT).show()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🎤", fontSize = 18.sp)
        }

        if (showCloseButton) {
            FilledTonalIconButton(
                onClick = { onClose?.invoke() },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(32.dp)
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close", modifier = Modifier.size(16.dp))
            }
        }

        PaletteToggle(
            onClick = { showColorPicker = !showColorPicker },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        )

        RedPin(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-12).dp)
        )

        AnimatedVisibility(
            visible = showColorPicker,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 52.dp)
        ) {
            ColorSwatchRow(
                selectedIndex = paperColorIndex,
                onSelect = { index ->
                    paperColorIndex = index
                    showColorPicker = false
                    scope.launch {
                        NoteRepository.savePaperColorIndex(context, index)
                        PostitWidget().updateAll(context)
                    }
                }
            )
        }
    }
}

@Composable
private fun PaletteToggle(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(28.dp)
            .background(Color.Black.copy(alpha = 0.08f), CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .padding(start = 6.dp, top = 7.dp)
                .size(8.dp)
                .background(PaperColors[0], CircleShape)
        )
        Box(
            modifier = Modifier
                .padding(start = 12.dp, top = 11.dp)
                .size(8.dp)
                .background(PaperColors[2], CircleShape)
        )
        Box(
            modifier = Modifier
                .padding(start = 8.dp, top = 15.dp)
                .size(8.dp)
                .background(PaperColors[4], CircleShape)
        )
    }
}

@Composable
private fun ColorSwatchRow(selectedIndex: Int?, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
            .padding(5.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(2.dp)
                .size(20.dp)
                .background(Brush.sweepGradient(PaperColors), CircleShape)
                .clickable {
                    val choices = PaperColors.indices.filter { it != selectedIndex }
                    onSelect(choices.random())
                }
        )
        PaperColors.forEachIndexed { index, color ->
            Box(
                modifier = Modifier
                    .padding(2.dp)
                    .size(20.dp)
                    .background(color, CircleShape)
                    .border(
                        width = if (selectedIndex == index) 2.dp else 0.dp,
                        color = InkColor,
                        shape = CircleShape
                    )
                    .clickable { onSelect(index) }
            )
        }
    }
}

@Composable
private fun RedPin(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(26.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .offset(y = 2.dp)
                .size(20.dp)
                .background(Color.Black.copy(alpha = 0.28f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(PinRed, CircleShape)
        ) {
            Box(
                modifier = Modifier
                    .padding(3.dp)
                    .size(6.dp)
                    .background(Color.White.copy(alpha = 0.55f), CircleShape)
            )
        }
    }
}
