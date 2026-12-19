package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NexoraCatalog
import com.example.data.NexoraRepository
import com.example.model.CatalogCourse
import com.example.model.Certificate
import com.example.model.CertificateVerification
import com.example.model.CourseDoc
import com.example.model.Enrollment
import com.example.model.QuizResult
import com.example.model.SupportTicket
import com.example.model.UserNotification
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface VerificationState {
    data object Idle : VerificationState
    data object Searching : VerificationState
    data class Found(val record: CertificateVerification) : VerificationState
    data class NotFound(val code: String) : VerificationState
    data class Error(val message: String) : VerificationState
}

class NexoraViewModel(
    private val repository: NexoraRepository
) : ViewModel() {

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _verificationState = MutableStateFlow<VerificationState>(VerificationState.Idle)
    val verificationState: StateFlow<VerificationState> = _verificationState.asStateFlow()

    val isAdmin: Boolean
        get() = repository.isAdminUser()

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile()
        .safeCatch(null)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val enrollments: StateFlow<List<Enrollment>> = repository.observeEnrollments()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val quizResults: StateFlow<List<QuizResult>> = repository.observeQuizResults()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val certificates: StateFlow<List<Certificate>> = repository.observeCertificates()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notifications: StateFlow<List<UserNotification>> = repository.observeNotifications()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val approvedCommunityCourses: StateFlow<List<CourseDoc>> = repository.observeApprovedCourses()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val instructorCourses: StateFlow<List<CourseDoc>> = repository.observeInstructorCourses()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminAllCourses: StateFlow<List<CourseDoc>> = repository.observeAllCoursesForAdmin()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val mySupportTickets: StateFlow<List<SupportTicket>> = repository.observeMySupportTickets()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminSupportTickets: StateFlow<List<SupportTicket>> = repository.observeAllSupportTicketsForAdmin()
        .safeCatch(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allCatalogCourses: StateFlow<List<CatalogCourse>> = combine(
        approvedCommunityCourses,
        instructorCourses
    ) { approved, authored ->
        val customDocs = (approved + authored).distinctBy { it.id }
            .filter { it.approvalStatus == "APPROVED" }
            .map { NexoraCatalog.fromFirestoreCourse(it) }
        NexoraCatalog.starterCourses + customDocs
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        NexoraCatalog.starterCourses
    )

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfile()
            if (result.isFailure) {
                emitMessage(result.exceptionOrNull()?.localizedMessage ?: "Failed to sync profile.")
            }
        }
    }

    fun findCourseById(courseId: String): CatalogCourse? {
        allCatalogCourses.value.firstOrNull { it.id == courseId }?.let { return it }
        instructorCourses.value.firstOrNull { it.id == courseId }?.let {
            return NexoraCatalog.fromFirestoreCourse(it)
        }
        return null
    }

    fun toggleDarkMode() {
        val current = userProfile.value?.darkModeEnabled ?: true
        viewModelScope.launch {
            val res = repository.updateProfilePreferences(darkModeEnabled = !current)
            if (res.isFailure) {
                emitMessage(res.exceptionOrNull()?.localizedMessage ?: "Failed to update theme.")
            }
        }
    }

    fun updateProfile(displayName: String, username: String, bio: String, preferredLanguage: String) {
        viewModelScope.launch {
            val res = repository.updateProfilePreferences(
                displayName = displayName,
                username = username,
                bio = bio,
                preferredLanguage = preferredLanguage
            )
            if (res.isSuccess) {
                emitMessage("Profile saved to cloud.")
            } else {
                emitMessage(res.exceptionOrNull()?.localizedMessage ?: "Failed to save profile.")
            }
        }
    }

    fun selectSubscriptionPlan(planTier: String) {
        viewModelScope.launch {
            val res = repository.updateProfilePreferences(planTier = planTier)
            if (res.isSuccess) {
                emitMessage("Plan updated to Nexora $planTier.")
            } else {
                emitMessage(res.exceptionOrNull()?.localizedMessage ?: "Failed to switch plan.")
            }
        }
    }

    fun toggleBookmark(courseId: String) {
        val current = userProfile.value?.bookmarkedCourseIds.orEmpty()
        val updated = if (courseId in current) current - courseId else current + courseId
        viewModelScope.launch {
            val res = repository.updateProfilePreferences(bookmarkedCourseIds = updated)
            if (res.isSuccess) {
                emitMessage(if (courseId in updated) "Saved to wishlist." else "Removed from wishlist.")
            } else {
                emitMessage(res.exceptionOrNull()?.localizedMessage ?: "Could not update bookmark.")
            }
        }
    }

    fun enrollCourse(course: CatalogCourse) {
        viewModelScope.launch {
            val res = repository.enrollInCourse(
                courseId = course.id,
                courseTitle = course.title,
                category = course.category,
                totalLessons = course.lessons.size
            )
            if (res.isSuccess) {
                emitMessage("Enrolled in ${course.title}!")
            } else {
                emitMessage(res.exceptionOrNull()?.localizedMessage ?: "Enrollment failed.")
            }
        }
    }

    fun toggleLessonComplete(course: CatalogCourse, lessonId: String) {
        val existingCompleted = enrollments.value
            .firstOrNull { it.courseId == course.id }
            ?.completedLessonIds
            .orEmpty()
        viewModelScope.launch {
            val res = repository.toggleLessonCompleted(
                courseId = course.id,
                courseTitle = course.title,
                category = course.category,
                lessonId = lessonId,
                totalLessons = course.lessons.size,
                currentlyCompleted = existingCompleted
            )
            if (res.isSuccess) {
                val updated = res.getOrNull().orEmpty()
                val completedNow = lessonId in updated
                emitMessage(if (completedNow) "Lesson marked as completed!" else "Lesson marked incomplete.")
                // Auto-award certificate when all lessons are finished if not already issued
                if (updated.size >= course.lessons.size &&
                    certificates.value.none { it.courseId == course.id }
                ) {
                    issueCertificateForCourse(course)
                }
            } else {
                emitMessage(res.exceptionOrNull()?.localizedMessage ?: "Could not update progress.")
            }
        }
    }

    fun recordQuizAttempt(
        course: CatalogCourse,
        score: Int,
        totalQuestions: Int,
        durationSeconds: Int
    ) {
        viewModelScope.launch {
            val res = repository.saveQuizResult(
                courseId = course.id,
                courseTitle = course.title,
                quizTitle = "${course.title} Exam",
                score = score,
                totalQuestions = totalQuestions,
                durationSeconds = durationSeconds
            )
            if (res.isSuccess) {
                val saved = res.getOrThrow()
                if (saved.passed && certificates.value.none { it.courseId == course.id }) {
                    issueCertificateForCourse(course)
                } else {
                    emitMessage("Quiz graded: ${saved.score}/${saved.totalQuestions} (${saved.percent}%).")
                }
            } else {
                emitMessage(res.exceptionOrNull()?.localizedMessage ?: "Failed to record quiz result.")
            }
        }
    }

    fun issueCertificateForCourse(course: CatalogCourse) {
        val studentName = userProfile.value?.displayName ?: "Nexora Scholar"
        viewModelScope.launch {
            val res = repository.issueCertificate(
                studentName = studentName,
                courseId = course.id,
                courseTitle = course.title,
                instructorName = course.instructorName
            )
            if (res.isSuccess) {
                val cert = res.getOrThrow()
                emitMessage("Certificate ${cert.certificateCode} issued!")
            } else {
                emitMessage(res.exceptionOrNull()?.localizedMessage ?: "Could not issue certificate.")
            }
        }
    }

    fun verifyCertificate(code: String) {
        if (code.isBlank()) {
            _verificationState.value = VerificationState.Error("Enter a certificate ID (e.g. NX-2026-XXXXXX).")
            return
        }
        viewModelScope.launch {
            _verificationState.value = VerificationState.Searching
            val res = repository.verifyCertificateCode(code)
            if (res.isSuccess) {
                val found = res.getOrNull()
                _verificationState.value = if (found != null) {
                    VerificationState.Found(found)
                } else {
                    VerificationState.NotFound(code.trim().uppercase())
                }
            } else {
                _verificationState.value = VerificationState.Error(
                    res.exceptionOrNull()?.localizedMessage ?: "Verification failed."
                )
            }
        }
    }

    fun resetVerification() {
        _verificationState.value = VerificationState.Idle
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun publishInstructorCourse(
        title: String,
        description: String,
        category: String,
        difficulty: String,
        durationLabel: String,
        lessonCount: Int,
        objectivesRaw: String,
        onSuccess: () -> Unit
    ) {
        val authorName = userProfile.value?.displayName ?: "Nexora Instructor"
        val objectives = objectivesRaw.lines().map { it.trim() }.filter { it.isNotEmpty() }
        viewModelScope.launch {
            val res = repository.createInstructorCourse(
                authorName = authorName,
                title = title,
                description = description,
                category = category,
                difficulty = difficulty,
                durationLabel = durationLabel,
                lessonCount = lessonCount,
                objectives = objectives
            )
            if (res.isSuccess) {
                emitMessage(if (isAdmin) "Course published live!" else "Course submitted for Admin approval.")
                onSuccess()
            } else {
                emitMessage(res.exceptionOrNull()?.localizedMessage ?: "Failed to create course.")
            }
        }
    }

    fun setCourseApproval(courseId: String, status: String) {
        viewModelScope.launch {
            val res = repository.updateCourseApproval(courseId, status)
            if (res.isSuccess) {
                emitMessage("Course status updated to $status.")
            } else {
                emitMessage(res.exceptionOrNull()?.localizedMessage ?: "Could not update course status.")
            }
        }
    }

    fun deleteInstructorCourse(courseId: String) {
        viewModelScope.launch {
            val res = repository.deleteCourse(courseId)
            if (res.isSuccess) {
                emitMessage("Course deleted.")
            } else {
                emitMessage(res.exceptionOrNull()?.localizedMessage ?: "Could not delete course.")
            }
        }
    }

    fun submitSupportInquiry(
        senderName: String,
        senderEmail: String,
        topic: String,
        message: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.submitSupportTicket(senderName, senderEmail, topic, message)
            if (res.isSuccess) {
                emitMessage("Support ticket submitted! Our team will respond shortly.")
                onSuccess()
            } else {
                emitMessage(res.exceptionOrNull()?.localizedMessage ?: "Submission failed.")
            }
        }
    }

    fun resolveTicket(ticketId: String) {
        viewModelScope.launch {
            val res = repository.resolveSupportTicket(ticketId)
            if (res.isSuccess) {
                emitMessage("Ticket marked as RESOLVED.")
            } else {
                emitMessage(res.exceptionOrNull()?.localizedMessage ?: "Could not resolve ticket.")
            }
        }
    }

    private fun emitMessage(msg: String) {
        _snackbarEvents.tryEmit(msg)
    }

    private fun <T> Flow<T>.safeCatch(fallback: T): Flow<T> = this.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        emit(fallback)
    }
}
