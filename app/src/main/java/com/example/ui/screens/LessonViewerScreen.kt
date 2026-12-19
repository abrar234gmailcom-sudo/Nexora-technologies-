package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CatalogCourse
import com.example.model.LessonItem
import com.example.ui.components.NexoraBadge
import com.example.ui.components.NexoraCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexoraAccentCyan
import com.example.ui.theme.NexoraMidnightBg
import com.example.ui.theme.NexoraPrimaryBlue
import com.example.ui.theme.NexoraSuccess
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun LessonViewerScreen(
    course: CatalogCourse,
    initialLessonId: String,
    completedLessonIds: List<String>,
    onBack: () -> Unit,
    onToggleComplete: (String) -> Unit,
    onAskAiAboutLesson: (LessonItem) -> Unit
) {
    val startIndex = course.lessons.indexOfFirst { it.id == initialLessonId }.coerceAtLeast(0)
    var currentIndex by remember(course.id, initialLessonId) { mutableStateOf(startIndex) }
    val lesson = course.lessons.getOrElse(currentIndex) { course.lessons.first() }
    val completed = lesson.id in completedLessonIds

    var playing by remember(lesson.id) { mutableStateOf(false) }
    var progressFraction by remember(lesson.id) { mutableFloatStateOf(0.18f) }
    var playbackSpeed by remember { mutableStateOf("1.0x") }
    var waveTick by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(playing, lesson.id) {
        while (playing) {
            delay(120L)
            waveTick += 0.35f
            progressFraction = (progressFraction + 0.004f).coerceAtMost(1f)
            if (progressFraction >= 1f) playing = false
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to course")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = course.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = NexoraAccentCyan
                    )
                    Text(
                        text = "Lesson ${lesson.number} of ${course.lessons.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Surface(
                    onClick = {
                        playbackSpeed = when (playbackSpeed) {
                            "1.0x" -> "1.25x"
                            "1.25x" -> "1.5x"
                            else -> "1.0x"
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = playbackSpeed,
                        style = MaterialTheme.typography.labelMedium,
                        color = NexoraAccentCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Interactive Futuristic Video Lesson Player
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(210.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(NexoraMidnightBg, Color(0xFF102242), Color(0xFF0A1428))
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val midY = size.height * 0.48f
                    val barCount = 32
                    val stepX = size.width / (barCount + 1)
                    for (i in 1..barCount) {
                        val amp = if (playing) {
                            (0.25f + 0.65f * kotlin.math.abs(sin(waveTick + i * 0.42f))).coerceIn(0.15f, 0.9f)
                        } else {
                            (0.15f + 0.25f * kotlin.math.abs(sin(i * 0.55f)))
                        }
                        val barHeight = size.height * 0.32f * amp
                        drawLine(
                            color = if (i % 2 == 0) NexoraAccentCyan.copy(alpha = 0.55f) else NexoraPrimaryBlue.copy(alpha = 0.65f),
                            start = Offset(i * stepX, midY - barHeight / 2f),
                            end = Offset(i * stepX, midY + barHeight / 2f),
                            strokeWidth = 6f
                        )
                    }
                }

                // Center Play/Pause Button
                Surface(
                    onClick = { playing = !playing },
                    shape = CircleShape,
                    color = NexoraPrimaryBlue.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(64.dp)
                        .testTag("lesson_play_pause_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (playing) "Pause lesson" else "Play lesson",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                // Scrubber Footer
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Slider(
                        value = progressFraction,
                        onValueChange = { progressFraction = it },
                        colors = SliderDefaults.colors(
                            thumbColor = NexoraAccentCyan,
                            activeTrackColor = NexoraAccentCyan,
                            inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.height(24.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val elapsedMin = (lesson.durationMinutes * progressFraction).toInt()
                        Text(
                            text = "${elapsedMin}:00 / ${lesson.durationMinutes}:00",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFCBD5E1)
                        )
                        Text(
                            text = if (playing) "Playing HD Lecture" else "Paused • Interactive Audio/Visual",
                            style = MaterialTheme.typography.labelSmall,
                            color = NexoraAccentCyan
                        )
                    }
                }
            }
        }

        // Lesson Title, Ask AI CTA & Mark Complete
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = lesson.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Context-Aware AI Tutor Trigger
                Button(
                    onClick = { onAskAiAboutLesson(lesson) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NexoraPrimaryBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("ask_ai_about_lesson_button")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Ask AI About This Lesson", fontWeight = FontWeight.Bold)
                }

                // Mark Complete + Prev/Next Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (currentIndex > 0) currentIndex-- },
                        enabled = currentIndex > 0,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(46.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous lesson", modifier = Modifier.size(16.dp))
                    }

                    Button(
                        onClick = { onToggleComplete(lesson.id) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (completed) NexoraSuccess else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (completed) Color.White else MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("mark_lesson_complete_button")
                    ) {
                        Icon(
                            imageVector = if (completed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (completed) "Completed" else "Mark as Completed")
                    }

                    OutlinedButton(
                        onClick = { if (currentIndex < course.lessons.lastIndex) currentIndex++ },
                        enabled = currentIndex < course.lessons.lastIndex,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(46.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next lesson", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Key Concepts & Study Notes
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Key Concepts", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(lesson.keyConcepts) { concept ->
                        NexoraBadge(text = concept)
                    }
                }

                NexoraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Study Notes", style = MaterialTheme.typography.titleMedium, color = NexoraAccentCyan)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = lesson.studyNotes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                lesson.codeOrFormulaSnippet?.let { snippet ->
                    Surface(
                        color = Color(0xFF0A101E),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NexoraAccentCyan.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "CODE / FORMULA REFERENCE",
                                style = MaterialTheme.typography.labelSmall,
                                color = NexoraAccentCyan
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = snippet,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE2E8F0)
                            )
                        }
                    }
                }

                if (lesson.resources.isNotEmpty()) {
                    Text("Lesson Resources", style = MaterialTheme.typography.titleMedium)
                    lesson.resources.forEach { res ->
                        NexoraCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Description, contentDescription = null, tint = NexoraAccentCyan)
                                Spacer(Modifier.width(10.dp))
                                Text(res, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        // Course Curriculum Switcher
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Course Curriculum", style = MaterialTheme.typography.titleMedium)
                course.lessons.forEachIndexed { idx, item ->
                    val isCurrent = idx == currentIndex
                    val isDone = item.id in completedLessonIds
                    NexoraCard(
                        highlighted = isCurrent,
                        onClick = { currentIndex = idx },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = if (isDone) NexoraSuccess else NexoraAccentCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "${item.number}. ${item.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${item.durationMinutes}m",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
