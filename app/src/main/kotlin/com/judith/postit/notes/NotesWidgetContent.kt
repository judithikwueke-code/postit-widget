package com.judith.postit.notes

import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontFamily
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.judith.postit.HubActivity
import com.judith.postit.NoteRepository
import com.judith.postit.PinRed
import com.judith.postit.navigation.HubDestination
import com.judith.postit.widget.WidgetInkColor
import com.judith.postit.widget.startTabKey

@Composable
fun NotesWidgetContent(noteText: String, paperColor: Color) {
    val context = LocalContext.current
    val openNotesTab = actionStartActivity(
        ComponentName(context, HubActivity::class.java),
        actionParametersOf(startTabKey to HubDestination.Notes.route)
    )

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(paperColor)
            .cornerRadius(4.dp)
            .clickable(openNotesTab)
    ) {
        Box(
            modifier = GlanceModifier.fillMaxSize().padding(top = 6.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = GlanceModifier
                    .width(16.dp)
                    .height(16.dp)
                    .background(PinRed)
                    .cornerRadius(8.dp)
            ) {}
        }

        Box(
            modifier = GlanceModifier.fillMaxSize().padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = noteText.ifBlank { NoteRepository.PLACEHOLDER_TEXT },
                style = TextStyle(
                    color = ColorProvider(day = WidgetInkColor, night = WidgetInkColor),
                    fontFamily = FontFamily.Cursive,
                    fontSize = 18.sp
                )
            )
        }
    }
}
