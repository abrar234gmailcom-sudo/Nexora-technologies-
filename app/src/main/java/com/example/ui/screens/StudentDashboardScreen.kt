package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CatalogCourse
import com.example.model.Certificate
import com.example.model.Enrollment
import com.example.model.QuizResult
import com.example.model.UserProfile
import com.example.ui.components.MetricStatCard
import com.example.ui.components.NexoraBadge
import com.example.ui.components.NexoraCard
import com.example.ui.components.NexoraEmptyState
import com.example.ui.components.SectionHeader
import com.example.ui.theme.NexoraAccentCyan
import com.example.ui.theme.NexoraError
import com.example.ui.theme.NexoraPrimaryBlue
import com.example.ui.theme.NexoraSuccess
import com.example.ui.theme.NexoraWarning

@Composable
fun StudentDashboardScreen(
    profile: UserProfile?,
    courses: List<CatalogCourse>,
    enrollments: List<Enrollment>,
    quizResults: List<QuizResult>,
    certificates: List<Certificate>,
    onOpenCourse: (String) -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenCertificates: () -> Unit,
    onExploreCourses: () -> Unit
) {
    val completedLessonsTotal = enrollments.sumOf { it.completedLessonIds.size }
    val totalEnrolledLessons = enrollments.sumOf { it.totalLessons.toInt() }.coerceAtLeast(1)
    val remainingLessons = (enrollments.sumOf { it.totalLessons.toInt() } - completedLessonsTotal).coerceAtLeast(0)
    val overallProgress = if (enrollments.isEmpty()) 0f else (completedLessonsTotal.toFloat() / totalEnrolledLessons).coerceIn(0f, 1f)
    val avgQuiz = if (quizResults.isEmpty()) 0 else quizResults.map { it.percent.toInt() }.average().toInt()
    val savedCourses = courses.filter { it.id in profile?.bookmarkedCourseIds.orEmpty() }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Welcome Header
        item {
            NexoraCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NexoraBadge(text = "${profile?.planTier ?: "FREE"} PLAN")
                            NexoraBadge(text = profile?.role ?: "STUDENT")
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Welcome, ${profile?.displayName ?: "Scholar"}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "@${profile?.username ?: "learner"} • ${profile?.preferredLanguage ?: "English"} Tutor",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // Circular Overall Progress Ring
                    Box(
                        modifier = Modifier.size(72.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val trackColor = MaterialTheme.colorScheme.outline
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 8.dp.toPx()
                            val inset = strokeWidth / 2f
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - strokeWidth, size.height - strokeWidth),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = NexoraAccentCyan,
                                startAngle = -90f,
                                sweepAngle = 360f * overallProgress,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - strokeWidth, size.height - strokeWidth),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "${(overallProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = NexoraAccentCyan
                        )
                    }
                }
            }
        }

        // 2x2 Analytics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricStatCard(
                        label = "Enrolled Courses",
                        value = enrollments.size.toString(),
                        icon = Icons.Filled.MenuBook,
                        accentColor = NexoraPrimaryBlue,
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatCard(
                        label = "Lessons Done",
                        value = "$completedLessonsTotal ($remainingLessons left)",
                        icon = Icons.Filled.CheckCircle,
                        accentColor = NexoraSuccess,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricStatCard(
                        label = "Avg Quiz Score",
                        value = if (quizResults.isEmpty()) "—" else "$avgQuiz%",
                        icon = Icons.Filled.Quiz,
                        accentColor = NexoraWarning,
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatCard(
                        label = "Certificates",
                        value = certificates.size.toString(),
                        icon = Icons.Filled.WorkspacePremium,
                        accentColor = NexoraAccentCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // AI Tutor Quick Shortcut
        item {
            Button(
                onClick = onOpenAiTutor,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NexoraPrimaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Ask Nexora AI Tutor (${profile?.aiPromptCount ?: 0} sessions)")
            }
        }

        // Enrolled Courses Section
        item {
            SectionHeader(
                title = "My Enrolled Courses",
                subtitle = "Cloud-synced lesson completion",
                actionLabel = "Browse",
                onActionClick = onExploreCourses
            )
        }

        if (enrollments.isEmpty()) {
            item {
                NexoraEmptyState(
                    icon = Icons.Filled.MenuBook,
                    title = "No enrolled courses yet",
                    subtitle = "Enroll in any course from the marketplace to track lessons, exams, and certificates."
                )
            }
        } else {
            items(enrollments, key = { it.courseId }) { enr ->
                NexoraCard(
                    onClick = { onOpenCourse(enr.courseId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            NexoraBadge(text = enr.category)
                            Text(
                                text = "${enr.completedLessonIds.size}/${enr.totalLessons} lessons",
                                style = MaterialTheme.typography.labelSmall,
                                color = NexoraAccentCyan
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(enr.courseTitle, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (enr.progressPercent / 100f).coerceIn(0f, 1f) },
                            color = if (enr.progressPercent >= 100) NexoraSuccess else NexoraAccentCyan,
                            trackColor = MaterialTheme.colorScheme.outline,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                    }
                }
            }
        }

        // Certificates Preview
        item {
            SectionHeader(
                title = "Certificates (${certificates.size})",
                subtitle = "Verified Nexora credentials",
                actionLabel = "Verify / View",
                onActionClick = onOpenCertificates
            )
        }

        if (certificates.isNotEmpty()) {
            items(certificates.take(3), key = { it.id }) { cert ->
                NexoraCard(
                    highlighted = true,
                    onClick = onOpenCertificates,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            tint = NexoraAccentCyan,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cert.courseTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "ID: ${cert.certificateCode} • ${cert.completionDateLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NexoraAccentCyan
                            )
                        }
                    }
                }
            }
        }

        // Quiz History
        if (quizResults.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recent Quiz & Exam Results",
                    subtitle = "Automatically graded history"
                )
            }
            items(quizResults.take(5), key = { it.id }) { res ->
                NexoraCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(res.quizTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Score: ${res.score}/${res.totalQuestions} • ${res.durationSeconds}s",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        NexoraBadge(
                            text = if (res.passed) "PASSED ${res.percent}%" else "RETRY ${res.percent}%",
                            containerColor = if (res.passed) NexoraSuccess.copy(alpha = 0.18f) else NexoraError.copy(alpha = 0.18f),
                            contentColor = if (res.passed) NexoraSuccess else NexoraError
                        )
                    }
                }
            }
        }

        // Saved Wishlist
        if (savedCourses.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Saved Courses (${savedCourses.size})",
                    subtitle = "Your bookmarked learning wishlist"
                )
            }
            items(savedCourses, key = { "saved_${it.id}" }) { c ->
                NexoraCard(
                    onClick = { onOpenCourse(c.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Bookmark, contentDescription = null, tint = NexoraAccentCyan)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(c.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${c.category} • ${c.difficulty}",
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
