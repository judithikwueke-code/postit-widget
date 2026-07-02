package com.judith.postit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.judith.postit.notes.CardShape
import com.judith.postit.notes.NoteCard
import kotlinx.coroutines.launch

private val DeskColor = Color(0xFF2B2B2E)
private const val IconScale = 0.15f

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PostitScreen(onClose = { finish() })
        }
    }
}

@Composable
private fun PostitScreen(onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    val openProgress = remember { Animatable(IconScale) }

    suspend fun closeWithAnimation() {
        openProgress.animateTo(IconScale, animationSpec = tween(220))
        onClose()
    }

    BackHandler { scope.launch { closeWithAnimation() } }

    LaunchedEffect(Unit) {
        openProgress.animateTo(
            1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    Surface(modifier = Modifier.fillMaxSize(), color = DeskColor) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            NoteCard(
                modifier = Modifier
                    .size(280.dp)
                    .scale(openProgress.value)
                    .alpha(openProgress.value.coerceIn(0f, 1f))
                    .rotate(-3f)
                    .shadow(
                        elevation = 16.dp,
                        shape = CardShape,
                        ambientColor = Color.Black.copy(alpha = 0.3f),
                        spotColor = Color.Black.copy(alpha = 0.4f)
                    ),
                showCloseButton = true,
                onClose = { scope.launch { closeWithAnimation() } },
                onSaved = onClose
            )
        }
    }
}
