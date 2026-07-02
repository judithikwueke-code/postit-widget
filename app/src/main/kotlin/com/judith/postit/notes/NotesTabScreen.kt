package com.judith.postit.notes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DeskColor = Color(0xFF2B2B2E)

@Composable
fun NotesTabScreen(modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxSize(), color = DeskColor) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            NoteCard(
                modifier = Modifier
                    .size(280.dp)
                    .rotate(-3f)
                    .shadow(
                        elevation = 16.dp,
                        shape = CardShape,
                        ambientColor = Color.Black.copy(alpha = 0.3f),
                        spotColor = Color.Black.copy(alpha = 0.4f)
                    ),
                showCloseButton = false
            )
        }
    }
}
