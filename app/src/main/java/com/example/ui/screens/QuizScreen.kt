package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CatalogCourse
import com.example.ui.components.NexoraBadge
import com.example.ui.components.NexoraCard
import com.example.ui.theme.NexoraAccentCyan
import com.example.ui.theme.NexoraError
import com.example.ui.theme.NexoraPrimaryBlue
import com.example.ui.theme.NexoraSuccess
import kotlinx.coroutines.delay

@Composable
fun QuizScreen(
    course: CatalogCourse,
    onBack: () -> Unit,
    onSubmitQuiz: (score: Int, total: Int, durationSeconds: Int) -> Unit
) {
    val questions = course.quizQuestions
    val totalTimeSeconds = (questions.size * 60).coerceAtLeast(120)
    var remainingSeconds by remember(course.id) { mutableIntStateOf(totalTimeSeconds) }
    var currentIndex by remember(course.id) { mutableIntStateOf(0) }
    val selectedAnswers = remember(course.id) { mutableStateMapOf<Int, Int>() }
    var submitted by remember(course.id) { mutableStateOf(false) }

    fun finishExam() {
        if (submitted) return
        submitted = true
        val score = questions.indices.count { idx -> selectedAnswers[idx] == questions[idx].correctIndex }
        val elapsed = (totalTimeSeconds - remainingSeconds).coerceAtLeast(1)
        onSubmitQuiz(score, questions.size, elapsed)
    }

    LaunchedEffect(submitted) {
        while (!submitted && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
            if (remainingSeconds == 0) {
                finishExam()
            }
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val timerLabel = String.format("%02d:%02d", mins, secs)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit exam")
                }
                Column {
                    Text(course.title, style = MaterialTheme.typography.labelSmall, color = NexoraAccentCyan)
                    Text("Course Examination", style = MaterialTheme.typography.titleMedium)
                }
            }
            if (!submitted) {
                Surface(
                    color = if (remainingSeconds <= 30) NexoraError.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Timer,
                            contentDescription = "Remaining time",
                            tint = if (remainingSeconds <= 30) NexoraError else NexoraAccentCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = timerLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (remainingSeconds <= 30) NexoraError else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (!submitted) {
            val question = questions[currentIndex]
            val selectedOpt = selectedAnswers[currentIndex]

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Question ${currentIndex + 1} of ${questions.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = NexoraAccentCyan
                        )
                        NexoraBadge(text = if (question.questionType == "TRUE_FALSE") "True / False" else "Multiple Choice")
                    }
                    LinearProgressIndicator(
                        progress = { ((currentIndex + 1).toFloat() / questions.size).coerceIn(0f, 1f) },
                        color = NexoraAccentCyan,
                        trackColor = MaterialTheme.colorScheme.outline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                    NexoraCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(18.dp)
                        )
                    }

                    question.options.forEachIndexed { optIdx, optionText ->
                        val isSelected = selectedOpt == optIdx
                        Surface(
                            onClick = { selectedAnswers[currentIndex] = optIdx },
                            color = if (isSelected) NexoraPrimaryBlue.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) NexoraAccentCyan else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_option_${currentIndex}_$optIdx")
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ('A' + optIdx).toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) NexoraAccentCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (currentIndex > 0) currentIndex-- },
                        enabled = currentIndex > 0,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("Previous")
                    }
                    if (currentIndex < questions.lastIndex) {
                        Button(
                            onClick = { currentIndex++ },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NexoraPrimaryBlue),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("quiz_next_button")
                        ) {
                            Text("Next")
                        }
                    } else {
                        Button(
                            onClick = { finishExam() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NexoraSuccess),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("quiz_submit_button")
                        ) {
                            Text("Submit Exam")
                        }
                    }
                }
            }
        } else {
            val score = questions.indices.count { idx -> selectedAnswers[idx] == questions[idx].correctIndex }
            val percent = if (questions.isNotEmpty()) (score * 100) / questions.size else 0
            val passed = percent >= 60

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    NexoraCard(highlighted = passed, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (passed) Icons.Filled.WorkspacePremium else Icons.Filled.Close,
                                contentDescription = null,
                                tint = if (passed) NexoraSuccess else NexoraError,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (passed) "Examination Passed!" else "Keep Practicing!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (passed) NexoraSuccess else NexoraError
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Score: $score / ${questions.size} ($percent%)",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (passed) {
                                    "Your result is saved to Cloud Firestore and your verified Nexora Certificate has been unlocked."
                                } else {
                                    "You need 60% or higher to pass. Review the explanations below and retry anytime."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        selectedAnswers.clear()
                                        currentIndex = 0
                                        remainingSeconds = totalTimeSeconds
                                        submitted = false
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Retake Exam")
                                }
                                Button(
                                    onClick = onBack,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = NexoraPrimaryBlue)
                                ) {
                                    Text("Back to Course")
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Answer Review & Explanations", style = MaterialTheme.typography.titleLarge)
                }

                itemsIndexed(questions) { idx, q ->
                    val picked = selectedAnswers[idx]
                    val correct = picked == q.correctIndex
                    NexoraCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (correct) Icons.Filled.CheckCircle else Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = if (correct) NexoraSuccess else NexoraError,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Q${idx + 1}: ${q.prompt}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Text(
                                text = "Your Answer: ${picked?.let { q.options.getOrNull(it) } ?: "Unanswered"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (correct) NexoraSuccess else NexoraError
                            )
                            if (!correct) {
                                Text(
                                    text = "Correct Answer: ${q.options[q.correctIndex]}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexoraSuccess,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = "Explanation: ${q.explanation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
