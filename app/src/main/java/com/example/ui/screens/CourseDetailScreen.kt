package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CatalogCourse
import com.example.model.Certificate
import com.example.model.Enrollment
import com.example.ui.components.NexoraBadge
import com.example.ui.components.NexoraCard
import com.example.ui.theme.NexoraAccentCyan
import com.example.ui.theme.NexoraMidnightBg
import com.example.ui.theme.NexoraPrimaryBlue
import com.example.ui.theme.NexoraSuccess
import com.example.ui.theme.NexoraWarning

@Composable
fun CourseDetailScreen(
    course: CatalogCourse,
    enrollment: Enrollment?,
    certificate: Certificate?,
    bookmarked: Boolean,
    onBack: () -> Unit,
    onEnroll: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onStartQuiz: () -> Unit,
    onClaimCertificate: () -> Unit
) {
    val completedLessons = enrollment?.completedLessonIds.orEmpty()
    val progressPercent = enrollment?.progressPercent?.toInt() ?: 0

    LazyColumn(
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            ) {
                Image(
                    painter = painterResource(id = course.thumbnailRes),
                    contentDescription = course.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    NexoraMidnightBg.copy(alpha = 0.45f),
                                    NexoraMidnightBg.copy(alpha = 0.95f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = NexoraMidnightBg.copy(alpha = 0.65f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    }
                    Surface(
                        onClick = onToggleBookmark,
                        shape = CircleShape,
                        color = NexoraMidnightBg.copy(alpha = 0.65f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (bookmarked) NexoraAccentCyan else Color.White
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NexoraBadge(text = course.category)
                        NexoraBadge(text = course.difficulty)
                        NexoraBadge(text = course.requiredPlan)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = course.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "By ${course.instructorName} • ${course.durationLabel} • ${course.lessons.size} lessons",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )
                }
            }
        }

        // Actions & Progress
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (enrollment != null) {
                    NexoraCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Your Progress", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "$progressPercent% (${completedLessons.size}/${course.lessons.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NexoraAccentCyan
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (progressPercent / 100f).coerceIn(0f, 1f) },
                                color = NexoraAccentCyan,
                                trackColor = MaterialTheme.colorScheme.outline,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (enrollment == null) {
                                onEnroll()
                            } else {
                                val nextLesson = course.lessons.firstOrNull { it.id !in completedLessons }
                                    ?: course.lessons.first()
                                onOpenLesson(nextLesson.id)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NexoraPrimaryBlue),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("course_enroll_continue_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (enrollment == null) "Enroll Now" else "Continue Learning")
                    }

                    OutlinedButton(
                        onClick = onStartQuiz,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NexoraAccentCyan),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("course_take_quiz_button")
                    ) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, tint = NexoraAccentCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Exam", color = NexoraAccentCyan)
                    }
                }

                if (certificate != null) {
                    Surface(
                        color = NexoraSuccess.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NexoraSuccess.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = NexoraSuccess)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Certificate Earned", style = MaterialTheme.typography.titleSmall, color = NexoraSuccess)
                                Text(
                                    "ID: ${certificate.certificateCode} • ${certificate.completionDateLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                } else if (progressPercent >= 100) {
                    Button(
                        onClick = onClaimCertificate,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NexoraSuccess),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Claim Verified Certificate")
                    }
                }
            }
        }

        // About & Learning Objectives
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("About This Course", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = course.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text("Learning Objectives", style = MaterialTheme.typography.titleMedium)
                NexoraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        course.objectives.forEach { obj ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = NexoraAccentCyan,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = obj,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Curriculum Header
        item {
            Text(
                text = "Course Curriculum (${course.lessons.size} Lessons)",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Curriculum Lessons
        items(course.lessons, key = { it.id }) { lesson ->
            val done = lesson.id in completedLessons
            NexoraCard(
                onClick = { onOpenLesson(lesson.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("lesson_item_${lesson.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                if (done) NexoraSuccess.copy(alpha = 0.2f)
                                else NexoraPrimaryBlue.copy(alpha = 0.18f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (done) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = NexoraSuccess)
                        } else {
                            Text(
                                text = lesson.number.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                color = NexoraAccentCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${lesson.durationMinutes} min • ${lesson.resources.size} resources",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = "Open lesson",
                        tint = NexoraAccentCyan
                    )
                }
            }
        }

        // Student Reviews
        if (course.reviews.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Student Reviews", style = MaterialTheme.typography.titleLarge)
                    course.reviews.forEach { review ->
                        NexoraCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(review.reviewerName, style = MaterialTheme.typography.titleSmall)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = NexoraWarning,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("${review.rating} • ${review.dateLabel}", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = review.comment,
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
}
