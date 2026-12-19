package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.AiConversation
import com.example.model.AiMessage
import com.example.model.Certificate
import com.example.model.CertificateVerification
import com.example.model.CourseDoc
import com.example.model.Enrollment
import com.example.model.QuizResult
import com.example.model.SupportTicket
import com.example.model.UserNotification
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class NexoraRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    fun isAdminUser(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals("zahidmarth40wb@gmail.com", ignoreCase = true) && user.isEmailVerified
    }

    // --- USER PROFILE ---

    suspend fun ensureUserProfile(): Result<UserProfile> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existing != null) {
                    return Result.success(existing)
                }
            }
            val rawName = user.displayName?.trim().takeIf { !it.isNullOrBlank() } ?: "Nexora Learner"
            val emailPrefix = user.email?.substringBefore("@")?.replace(Regex("[^a-zA-Z0-9_]"), "") ?: "learner"
            val username = emailPrefix.take(24).ifBlank { "nexora_student" }
            val initialRole = if (isAdminUser()) "ADMIN" else "STUDENT"
            val payload = mapOf(
                "userId" to uid,
                "displayName" to rawName.take(80),
                "username" to username.padEnd(3, '0').take(40),
                "email" to user.email?.take(160),
                "bio" to "Exploring AI-powered learning on Nexora Technologies.",
                "role" to initialRole,
                "planTier" to "FREE",
                "preferredLanguage" to "English",
                "darkModeEnabled" to true,
                "bookmarkedCourseIds" to emptyList<String>(),
                "aiPromptCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()

            // Seed a welcome notification for new users
            addNotificationInternal(
                uid = uid,
                title = "Welcome to Nexora Technologies",
                body = "Explore curated courses, take quizzes, earn certificates, or ask Nexora AI Tutor anytime.",
                category = "WELCOME"
            )

            val created = docRef.get().await().toObject(
                UserProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: UserProfile(id = uid, userId = uid, displayName = rawName, username = username, role = initialRole)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logFlowErrorIfSignedIn(error, uid, OperationType.GET, path)
                    throw error
                }
        )
    }

    suspend fun updateProfilePreferences(
        displayName: String? = null,
        username: String? = null,
        bio: String? = null,
        preferredLanguage: String? = null,
        darkModeEnabled: Boolean? = null,
        planTier: String? = null,
        bookmarkedCourseIds: List<String>? = null
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            displayName?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["displayName"] = it.take(80) }
            username?.trim()?.takeIf { it.length >= 2 }?.let { updates["username"] = it.take(40) }
            bio?.trim()?.let { updates["bio"] = it.take(300) }
            preferredLanguage?.takeIf { it in listOf("English", "Urdu", "Hindi") }?.let { updates["preferredLanguage"] = it }
            darkModeEnabled?.let { updates["darkModeEnabled"] = it }
            planTier?.takeIf { it in listOf("FREE", "PRO", "PREMIUM") }?.let { updates["planTier"] = it }
            bookmarkedCourseIds?.let { updates["bookmarkedCourseIds"] = it.distinct().take(50) }

            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementAiPromptCount(): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "aiPromptCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- ENROLLMENTS & LESSON PROGRESS ---

    fun observeEnrollments(): Flow<List<Enrollment>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/enrollments"
        emitAll(
            db.collection("users").document(uid).collection("enrollments")
                .snapshots()
                .map { snap -> snap.toObjects(Enrollment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowErrorIfSignedIn(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun enrollInCourse(
        courseId: String,
        courseTitle: String,
        category: String,
        totalLessons: Int
    ): Result<Unit> {
        var path = "users/unknown/enrollments/$courseId"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(courseId)
            path = "users/$uid/enrollments/$safeId"
            val docRef = db.collection("users").document(uid).collection("enrollments").document(safeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                return Result.success(Unit)
            }
            val payload = mapOf(
                "courseId" to safeId,
                "courseTitle" to courseTitle.take(160),
                "category" to category.take(60),
                "completedLessonIds" to emptyList<String>(),
                "totalLessons" to totalLessons.coerceIn(1, 200).toLong(),
                "progressPercent" to 0L,
                "enrolledAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            addNotificationInternal(
                uid = uid,
                title = "Enrolled in $courseTitle",
                body = "Your course workspace is ready. Complete lessons and take the exam to earn your certificate.",
                category = "COURSE"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLessonCompleted(
        courseId: String,
        courseTitle: String,
        category: String,
        lessonId: String,
        totalLessons: Int,
        currentlyCompleted: List<String>
    ): Result<List<String>> {
        var path = "users/unknown/enrollments/$courseId"
        return try {
            val uid = requireUserId()
            val safeCourseId = sanitizeDocId(courseId)
            path = "users/$uid/enrollments/$safeCourseId"
            val docRef = db.collection("users").document(uid).collection("enrollments").document(safeCourseId)
            val snap = docRef.get().await()
            val updatedList = if (lessonId in currentlyCompleted) {
                currentlyCompleted - lessonId
            } else {
                (currentlyCompleted + lessonId).distinct().take(100)
            }
            val safeTotal = totalLessons.coerceAtLeast(1)
            val progress = ((updatedList.size * 100) / safeTotal).coerceIn(0, 100).toLong()
            if (!snap.exists()) {
                val payload = mapOf(
                    "courseId" to safeCourseId,
                    "courseTitle" to courseTitle.take(160),
                    "category" to category.take(60),
                    "completedLessonIds" to updatedList,
                    "totalLessons" to safeTotal.toLong(),
                    "progressPercent" to progress,
                    "enrolledAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "completedLessonIds" to updatedList,
                        "totalLessons" to safeTotal.toLong(),
                        "progressPercent" to progress,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(updatedList)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- QUIZ RESULTS ---

    fun observeQuizResults(): Flow<List<QuizResult>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/quizResults"
        emitAll(
            db.collection("users").document(uid).collection("quizResults")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(QuizResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowErrorIfSignedIn(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveQuizResult(
        courseId: String,
        courseTitle: String,
        quizTitle: String,
        score: Int,
        totalQuestions: Int,
        durationSeconds: Int
    ): Result<QuizResult> {
        var path = "users/unknown/quizResults"
        return try {
            val uid = requireUserId()
            val safeCourseId = sanitizeDocId(courseId)
            val safeTotal = totalQuestions.coerceIn(1, 200)
            val safeScore = score.coerceIn(0, safeTotal)
            val percent = ((safeScore * 100) / safeTotal).coerceIn(0, 100)
            val passed = percent >= 60
            val docRef = db.collection("users").document(uid).collection("quizResults").document()
            path = docRef.path
            val payload = mapOf(
                "courseId" to safeCourseId,
                "courseTitle" to courseTitle.take(160),
                "quizTitle" to quizTitle.take(160),
                "score" to safeScore.toLong(),
                "totalQuestions" to safeTotal.toLong(),
                "percent" to percent.toLong(),
                "passed" to passed,
                "durationSeconds" to durationSeconds.coerceIn(0, 86400).toLong(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            if (passed) {
                addNotificationInternal(
                    uid = uid,
                    title = "Exam Passed ($percent%)",
                    body = "Congratulations! You passed $quizTitle with $safeScore/$safeTotal.",
                    category = "QUIZ"
                )
            }
            Result.success(
                QuizResult(
                    id = docRef.id,
                    courseId = safeCourseId,
                    courseTitle = courseTitle,
                    quizTitle = quizTitle,
                    score = safeScore.toLong(),
                    totalQuestions = safeTotal.toLong(),
                    percent = percent.toLong(),
                    passed = passed,
                    durationSeconds = durationSeconds.toLong()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- CERTIFICATES & VERIFICATION ---

    fun observeCertificates(): Flow<List<Certificate>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/certificates"
        emitAll(
            db.collection("users").document(uid).collection("certificates")
                .orderBy("issuedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(Certificate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowErrorIfSignedIn(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun issueCertificate(
        studentName: String,
        courseId: String,
        courseTitle: String,
        instructorName: String
    ): Result<Certificate> {
        var path = "users/unknown/certificates"
        return try {
            val uid = requireUserId()
            val safeCourseId = sanitizeDocId(courseId)
            val shortHash = UUID.randomUUID().toString().replace("-", "").take(6).uppercase(Locale.US)
            val certCode = "NX-2026-$shortHash"
            val dateLabel = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())
            val cleanStudent = studentName.trim().ifBlank { "Nexora Scholar" }.take(100)

            val userCertRef = db.collection("users").document(uid).collection("certificates").document(certCode)
            path = userCertRef.path
            val certPayload = mapOf(
                "certificateCode" to certCode,
                "studentName" to cleanStudent,
                "courseId" to safeCourseId,
                "courseTitle" to courseTitle.take(160),
                "instructorName" to instructorName.take(100),
                "completionDateLabel" to dateLabel,
                "issuedAt" to FieldValue.serverTimestamp()
            )
            userCertRef.set(certPayload).await()

            val registryRef = db.collection("certificateRegistry").document(certCode)
            val registryPayload = mapOf(
                "ownerId" to uid,
                "certificateCode" to certCode,
                "studentName" to cleanStudent,
                "courseTitle" to courseTitle.take(160),
                "completionDateLabel" to dateLabel,
                "issuedAt" to FieldValue.serverTimestamp()
            )
            registryRef.set(registryPayload).await()

            addNotificationInternal(
                uid = uid,
                title = "Certificate Awarded!",
                body = "Your verified Nexora certificate ($certCode) for $courseTitle is ready.",
                category = "CERTIFICATE"
            )

            Result.success(
                Certificate(
                    id = certCode,
                    certificateCode = certCode,
                    studentName = cleanStudent,
                    courseId = safeCourseId,
                    courseTitle = courseTitle,
                    instructorName = instructorName,
                    completionDateLabel = dateLabel
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun verifyCertificateCode(code: String): Result<CertificateVerification?> {
        val cleanCode = code.trim().uppercase(Locale.US)
        if (!cleanCode.matches(Regex("^[A-Za-z0-9_\\-]{4,64}$"))) {
            return Result.success(null)
        }
        val path = "certificateRegistry/$cleanCode"
        return try {
            requireUserId()
            val snap = db.collection("certificateRegistry").document(cleanCode).get().await()
            if (!snap.exists()) {
                Result.success(null)
            } else {
                Result.success(
                    snap.toObject(CertificateVerification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    // --- AI TUTOR CONVERSATIONS & MESSAGES ---

    fun observeAiConversations(): Flow<List<AiConversation>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/aiConversations"
        emitAll(
            db.collection("users").document(uid).collection("aiConversations")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(AiConversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowErrorIfSignedIn(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAiMessages(conversationId: String): Flow<List<AiMessage>> = flow {
        val uid = requireUserId()
        val safeId = sanitizeDocId(conversationId)
        val path = "users/$uid/aiConversations/$safeId/messages"
        emitAll(
            db.collection("users").document(uid)
                .collection("aiConversations").document(safeId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(AiMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowErrorIfSignedIn(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun createAiConversation(
        title: String,
        language: String,
        subject: String,
        courseContextTitle: String? = null
    ): Result<String> {
        var path = "users/unknown/aiConversations"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("aiConversations").document()
            path = docRef.path
            val payload = mapOf(
                "title" to title.trim().ifBlank { "New Study Chat" }.take(140),
                "language" to language.takeIf { it in listOf("English", "Urdu", "Hindi") }.orEmpty().ifBlank { "English" },
                "subject" to subject.trim().ifBlank { "General" }.take(60),
                "courseContextTitle" to courseContextTitle?.trim()?.take(160)?.takeIf { it.isNotEmpty() },
                "lastMessagePreview" to "",
                "messageCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun appendAiMessage(
        conversationId: String,
        role: String,
        text: String,
        language: String,
        updatedTitle: String? = null
    ): Result<Unit> {
        var path = "users/unknown/aiConversations/$conversationId/messages"
        return try {
            val uid = requireUserId()
            val safeConvId = sanitizeDocId(conversationId)
            val convRef = db.collection("users").document(uid)
                .collection("aiConversations").document(safeConvId)
            val msgRef = convRef.collection("messages").document()
            path = msgRef.path
            val safeLang = language.takeIf { it in listOf("English", "Urdu", "Hindi") } ?: "English"
            val trimmedText = text.trim().take(16000)
            if (trimmedText.isEmpty()) return Result.success(Unit)

            msgRef.set(
                mapOf(
                    "role" to role,
                    "text" to trimmedText,
                    "language" to safeLang,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val convUpdate = mutableMapOf<String, Any>(
                "language" to safeLang,
                "lastMessagePreview" to trimmedText.replace("\n", " ").take(120),
                "messageCount" to FieldValue.increment(1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!updatedTitle.isNullOrBlank()) {
                convUpdate["title"] = updatedTitle.trim().take(140)
            }
            convRef.update(convUpdate).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAiConversation(conversationId: String): Result<Unit> {
        var path = "users/unknown/aiConversations/$conversationId"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(conversationId)
            path = "users/$uid/aiConversations/$safeId"
            val convRef = db.collection("users").document(uid).collection("aiConversations").document(safeId)
            val msgs = convRef.collection("messages").get().await()
            for (doc in msgs.documents) {
                doc.reference.delete().await()
            }
            convRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- NOTIFICATIONS ---

    fun observeNotifications(): Flow<List<UserNotification>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(UserNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowErrorIfSignedIn(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var path = "users/unknown/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(notificationId)
            path = "users/$uid/notifications/$safeId"
            db.collection("users").document(uid)
                .collection("notifications").document(safeId)
                .update(mapOf("read" to true))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun addNotificationInternal(
        uid: String,
        title: String,
        body: String,
        category: String
    ) {
        try {
            db.collection("users").document(uid).collection("notifications").document().set(
                mapOf(
                    "title" to title.take(140),
                    "body" to body.take(400),
                    "category" to category.take(40),
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid/notifications")
        }
    }

    // --- INSTRUCTOR COURSES & ADMIN GOVERNANCE ---

    fun observeApprovedCourses(): Flow<List<CourseDoc>> = flow {
        val uid = requireUserId()
        val path = "courses"
        emitAll(
            db.collection("courses")
                .whereEqualTo("approvalStatus", "APPROVED")
                .snapshots()
                .map { snap -> snap.toObjects(CourseDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowErrorIfSignedIn(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeInstructorCourses(): Flow<List<CourseDoc>> = flow {
        val uid = requireUserId()
        val path = "courses"
        emitAll(
            db.collection("courses")
                .whereEqualTo("authorId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(CourseDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowErrorIfSignedIn(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllCoursesForAdmin(): Flow<List<CourseDoc>> = flow {
        val uid = requireUserId()
        if (!isAdminUser()) {
            emit(emptyList())
            return@flow
        }
        val path = "courses"
        emitAll(
            db.collection("courses")
                .snapshots()
                .map { snap -> snap.toObjects(CourseDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowErrorIfSignedIn(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun createInstructorCourse(
        authorName: String,
        title: String,
        description: String,
        category: String,
        difficulty: String,
        durationLabel: String,
        lessonCount: Int,
        objectives: List<String>
    ): Result<String> {
        var path = "courses"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            require(cleanTitle.length in 3..140) { "Course title must be 3 to 140 characters." }
            require(cleanDesc.length in 10..2000) { "Course description must be at least 10 characters." }

            val docRef = db.collection("courses").document()
            path = docRef.path
            val status = if (isAdminUser()) "APPROVED" else "PENDING"
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to authorName.trim().ifBlank { "Nexora Instructor" }.take(100),
                "title" to cleanTitle,
                "description" to cleanDesc,
                "category" to category.trim().ifBlank { "Web Development" }.take(60),
                "difficulty" to difficulty.takeIf { it in listOf("Beginner", "Intermediate", "Advanced") }.orEmpty().ifBlank { "Beginner" },
                "durationLabel" to durationLabel.trim().ifBlank { "4h 00m" }.take(40),
                "lessonCount" to lessonCount.coerceIn(1, 100).toLong(),
                "approvalStatus" to status,
                "objectives" to objectives.map { it.trim() }.filter { it.isNotEmpty() }.take(10),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            addNotificationInternal(
                uid = uid,
                title = "Course Submitted: $cleanTitle",
                body = if (status == "APPROVED") "Published live to the Nexora catalog." else "Submitted for Admin review.",
                category = "INSTRUCTOR"
            )
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCourseApproval(courseId: String, newStatus: String): Result<Unit> {
        val safeId = sanitizeDocId(courseId)
        val path = "courses/$safeId"
        return try {
            requireUserId()
            require(newStatus in listOf("PENDING", "APPROVED", "REJECTED")) { "Invalid approval status." }
            db.collection("courses").document(safeId).update(
                mapOf(
                    "approvalStatus" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCourse(courseId: String): Result<Unit> {
        val safeId = sanitizeDocId(courseId)
        val path = "courses/$safeId"
        return try {
            requireUserId()
            db.collection("courses").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- CONTACT & SUPPORT TICKETS ---

    fun observeMySupportTickets(): Flow<List<SupportTicket>> = flow {
        val uid = requireUserId()
        val path = "supportTickets"
        emitAll(
            db.collection("supportTickets")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowErrorIfSignedIn(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllSupportTicketsForAdmin(): Flow<List<SupportTicket>> = flow {
        val uid = requireUserId()
        if (!isAdminUser()) {
            emit(emptyList())
            return@flow
        }
        val path = "supportTickets"
        emitAll(
            db.collection("supportTickets")
                .snapshots()
                .map { snap -> snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowErrorIfSignedIn(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun submitSupportTicket(
        senderName: String,
        senderEmail: String,
        topic: String,
        message: String
    ): Result<Unit> {
        var path = "supportTickets"
        return try {
            val uid = requireUserId()
            val cleanName = senderName.trim()
            val cleanEmail = senderEmail.trim()
            val cleanTopic = topic.trim()
            val cleanMsg = message.trim()
            require(cleanName.isNotEmpty()) { "Please enter your name." }
            require(cleanEmail.contains("@") && cleanEmail.length >= 3) { "Please enter a valid email." }
            require(cleanTopic.length >= 2) { "Please enter a topic." }
            require(cleanMsg.length >= 5) { "Message must be at least 5 characters." }

            val docRef = db.collection("supportTickets").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "senderName" to cleanName.take(100),
                    "senderEmail" to cleanEmail.take(160),
                    "topic" to cleanTopic.take(100),
                    "message" to cleanMsg.take(2000),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun resolveSupportTicket(ticketId: String): Result<Unit> {
        val safeId = sanitizeDocId(ticketId)
        val path = "supportTickets/$safeId"
        return try {
            requireUserId()
            db.collection("supportTickets").document(safeId).update(
                mapOf(
                    "status" to "RESOLVED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun logFlowErrorIfSignedIn(
        error: Throwable,
        uid: String,
        operationType: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    private fun sanitizeDocId(raw: String): String {
        return raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "doc_default" }
    }
}
