package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val username: String = "",
    val email: String? = null,
    val bio: String? = null,
    val role: String = "STUDENT",
    val planTier: String = "FREE",
    val preferredLanguage: String = "English",
    val darkModeEnabled: Boolean = true,
    val bookmarkedCourseIds: List<String> = emptyList(),
    val aiPromptCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Enrollment(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val category: String = "",
    val completedLessonIds: List<String> = emptyList(),
    val totalLessons: Long = 1L,
    val progressPercent: Long = 0L,
    @ServerTimestamp val enrolledAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizResult(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val quizTitle: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val percent: Long = 0L,
    val passed: Boolean = false,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Certificate(
    @DocumentId val id: String = "",
    val certificateCode: String = "",
    val studentName: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val instructorName: String = "",
    val completionDateLabel: String = "",
    @ServerTimestamp val issuedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CertificateVerification(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val certificateCode: String = "",
    val studentName: String = "",
    val courseTitle: String = "",
    val completionDateLabel: String = "",
    @ServerTimestamp val issuedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiConversation(
    @DocumentId val id: String = "",
    val title: String = "New Learning Session",
    val language: String = "English",
    val subject: String = "General",
    val courseContextTitle: String? = null,
    val lastMessagePreview: String = "",
    val messageCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiMessage(
    @DocumentId val id: String = "",
    val role: String = "user",
    val text: String = "",
    val language: String = "English",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "SYSTEM",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CourseDoc(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Web Development",
    val difficulty: String = "Beginner",
    val durationLabel: String = "4h 00m",
    val lessonCount: Long = 4L,
    val approvalStatus: String = "PENDING",
    val objectives: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderName: String = "",
    val senderEmail: String = "",
    val topic: String = "",
    val message: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- RICH CATALOG DOMAIN MODELS ---

data class LessonItem(
    val id: String,
    val number: Int,
    val title: String,
    val durationMinutes: Int,
    val summary: String,
    val keyConcepts: List<String>,
    val studyNotes: String,
    val codeOrFormulaSnippet: String? = null,
    val resources: List<String> = emptyList()
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val questionType: String = "MCQ"
)

data class CourseReview(
    val reviewerName: String,
    val rating: Float,
    val comment: String,
    val dateLabel: String
)

data class CatalogCourse(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val category: String,
    val instructorName: String,
    val instructorRole: String,
    val difficulty: String,
    val durationLabel: String,
    val rating: Float,
    val studentsCount: Int,
    val requiredPlan: String,
    @DrawableRes val thumbnailRes: Int,
    val objectives: List<String>,
    val lessons: List<LessonItem>,
    val quizQuestions: List<QuizQuestion>,
    val reviews: List<CourseReview>,
    val customAuthorId: String? = null,
    val approvalStatus: String = "APPROVED"
)

data class InstructorProfile(
    val id: String,
    val name: String,
    val title: String,
    val specialty: String,
    val bio: String,
    val coursesCount: Int,
    val rating: Float
)

data class BlogArticle(
    val id: String,
    val title: String,
    val category: String,
    val readTimeMinutes: Int,
    val author: String,
    val dateLabel: String,
    val excerpt: String,
    val bodyParagraphs: List<String>,
    @DrawableRes val coverRes: Int
)

data class PricingPlan(
    val id: String,
    val name: String,
    val priceMonthly: String,
    val tagline: String,
    val aiQuotaLabel: String,
    val features: List<String>,
    val highlighted: Boolean = false
)

data class FaqItem(
    val question: String,
    val answer: String
)
