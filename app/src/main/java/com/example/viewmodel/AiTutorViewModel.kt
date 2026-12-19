package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NexoraRepository
import com.example.model.AiConversation
import com.example.model.AiMessage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AiTutorViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class LessonAiContext(
    val courseTitle: String,
    val lessonTitle: String,
    val summary: String,
    val studyNotes: String
)

data class AiTutorUiState(
    val activeConversationId: String? = null,
    val selectedLanguage: String = "English",
    val selectedSubject: String = "General",
    val lessonContext: LessonAiContext? = null,
    val isLoading: Boolean = false,
    val streamingText: String = "",
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class AiTutorViewModel(
    private val repository: NexoraRepository
) : ViewModel() {

    private val systemPromptContent: Content by lazy {
        content {
            text(
                """
                You are NEXORA AI TUTOR, the official intelligent educational assistant for Nexora Technologies ("Learn Today. Lead Tomorrow.").
                Your mission is to help students genuinely master Mathematics, Physics, Chemistry, Biology, Computer Science, Programming (HTML, CSS, JavaScript, Python, Debugging, Algorithms), English, Urdu, History, Geography, Business, and Technology.

                Pedagogical guidelines:
                1. Explain complex concepts in clear, encouraging, step-by-step language with concrete examples.
                2. For homework or coding problems, guide students through the reasoning, give hints, explain why each step works, and encourage understanding rather than blind copying.
                3. When asked for study aids (summaries, revision notes, flashcards, practice questions, vocabulary), format them cleanly with clear bullet points or Q&A pairs.
                4. Always respond in the student's requested language (English, Urdu, or Hindi). If Urdu or Hindi is requested, write naturally and clearly while preserving technical terms when helpful.
                5. If lesson context is provided, ground your explanation in that specific lesson.
                6. Never ask for or repeat sensitive personal information.
                """.trimIndent()
            )
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPromptContent
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW (MINIMAL throws HTTP 400).
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow(AiTutorUiState())
    val uiState: StateFlow<AiTutorUiState> = _uiState.asStateFlow()

    val conversations: StateFlow<List<AiConversation>> = repository.observeAiConversations()
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            _uiState.update { it.copy(errorMessage = fsErr?.localizedMessage ?: error.localizedMessage) }
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    private val activeConvIdFlow = MutableStateFlow<String?>(null)

    val messages: StateFlow<List<AiMessage>> = activeConvIdFlow
        .flatMapLatest { convId ->
            if (convId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeAiMessages(convId).catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    _uiState.update { it.copy(errorMessage = fsErr?.localizedMessage ?: error.localizedMessage) }
                    emit(emptyList())
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    fun setLanguage(language: String) {
        if (language in listOf("English", "Urdu", "Hindi")) {
            _uiState.update { it.copy(selectedLanguage = language) }
        }
    }

    fun setSubject(subject: String) {
        _uiState.update { it.copy(selectedSubject = subject) }
    }

    fun attachLessonContext(context: LessonAiContext?) {
        _uiState.update { it.copy(lessonContext = context) }
    }

    fun startNewChat(keepContext: Boolean = false) {
        activeConvIdFlow.value = null
        _uiState.update {
            it.copy(
                activeConversationId = null,
                lessonContext = if (keepContext) it.lessonContext else null,
                isLoading = false,
                streamingText = "",
                errorMessage = null
            )
        }
    }

    fun selectConversation(conversation: AiConversation) {
        activeConvIdFlow.value = conversation.id
        _uiState.update {
            it.copy(
                activeConversationId = conversation.id,
                selectedLanguage = conversation.language,
                selectedSubject = conversation.subject,
                errorMessage = null,
                streamingText = ""
            )
        }
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            val result = repository.deleteAiConversation(conversationId)
            if (result.isSuccess && _uiState.value.activeConversationId == conversationId) {
                startNewChat()
            } else if (result.isFailure) {
                _uiState.update {
                    it.copy(errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Failed to delete chat.")
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun sendMessage(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty() || _uiState.value.isLoading) return
        if (trimmed.length > 4000) {
            _uiState.update { it.copy(errorMessage = "Please keep your question under 4,000 characters.") }
            return
        }

        viewModelScope.launch {
            val state = _uiState.value
            val language = state.selectedLanguage
            val subject = state.selectedSubject
            val lessonCtx = state.lessonContext

            _uiState.update { it.copy(isLoading = true, streamingText = "", errorMessage = null) }

            // Ensure a Firestore conversation exists before sending
            var convId = state.activeConversationId
            val isNewConversation = convId.isNullOrBlank()
            if (isNewConversation) {
                val initialTitle = trimmed.replace("\n", " ").take(48)
                val created = repository.createAiConversation(
                    title = initialTitle,
                    language = language,
                    subject = subject,
                    courseContextTitle = lessonCtx?.let { "${it.courseTitle}: ${it.lessonTitle}" }
                )
                if (created.isFailure) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = created.exceptionOrNull()?.localizedMessage
                                ?: "Unable to start chat session."
                        )
                    }
                    return@launch
                }
                convId = created.getOrThrow()
                activeConvIdFlow.value = convId
                _uiState.update { it.copy(activeConversationId = convId) }
            }

            // Build history from existing messages BEFORE appending the new prompt
            val historyContents = messages.value.takeLast(14).map { msg ->
                content(role = if (msg.role == "model") "model" else "user") {
                    text(msg.text)
                }
            }

            // Persist user message to Firestore
            repository.appendAiMessage(
                conversationId = convId!!,
                role = "user",
                text = trimmed,
                language = language,
                updatedTitle = if (isNewConversation) trimmed.take(48) else null
            )

            // Compose contextualized prompt sent to Gemini
            val promptBuilder = StringBuilder()
            promptBuilder.append("[Preferred Language: ").append(language).append("]\n")
            promptBuilder.append("[Subject Focus: ").append(subject).append("]\n")
            if (lessonCtx != null) {
                promptBuilder.append("[Active Lesson Context]\n")
                promptBuilder.append("Course: ").append(lessonCtx.courseTitle).append("\n")
                promptBuilder.append("Lesson: ").append(lessonCtx.lessonTitle).append("\n")
                promptBuilder.append("Summary: ").append(lessonCtx.summary).append("\n")
                promptBuilder.append("Notes: ").append(lessonCtx.studyNotes.take(700)).append("\n\n")
            }
            promptBuilder.append("Student Question: ").append(trimmed)
            val fullPrompt = promptBuilder.toString()

            try {
                val fullReply = runWithFallback { model ->
                    _uiState.update { it.copy(streamingText = "") }
                    val chat = model.startChat(history = historyContents)
                    val buffer = StringBuilder()
                    chat.sendMessageStream(fullPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _uiState.update { it.copy(streamingText = buffer.toString()) }
                        }
                    }
                    buffer.toString()
                }

                if (fullReply.isNotBlank()) {
                    repository.appendAiMessage(
                        conversationId = convId,
                        role = "model",
                        text = fullReply,
                        language = language
                    )
                    repository.incrementAiPromptCount()
                    _uiState.update { it.copy(isLoading = false, streamingText = "", errorMessage = null) }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            streamingText = "",
                            errorMessage = "Nexora AI Tutor returned an empty response. Please try again."
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Tutor timed out after fallback attempt", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = "The AI Tutor request timed out. Please check your connection and try again."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI generation failed", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = e.localizedMessage ?: "AI service is currently unavailable."
                    )
                }
            }
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }
}
