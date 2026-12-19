package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.signOutUser
import com.example.data.NexoraRepository
import com.example.firebase.configureAppCheck
import com.example.model.BlogArticle
import com.example.model.UserNotification
import com.example.ui.components.NexoraBadge
import com.example.ui.components.NexoraCard
import com.example.ui.components.NexoraEmptyState
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CertificatesScreen
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HubAndPortalsScreen
import com.example.ui.screens.LessonViewerScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.StudentDashboardScreen
import com.example.ui.theme.NexoraAccentCyan
import com.example.ui.theme.NexoraPrimaryBlue
import com.example.ui.theme.NexoraTheme
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.LessonAiContext
import com.example.viewmodel.NexoraViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private const val ROUTE_HOME = "home"
private const val ROUTE_COURSES = "courses"
private const val ROUTE_AI_TUTOR = "ai_tutor"
private const val ROUTE_DASHBOARD = "dashboard"
private const val ROUTE_HUB = "hub"
private const val ROUTE_COURSE_DETAIL = "course/{courseId}"
private const val ROUTE_LESSON_VIEWER = "lesson/{courseId}/{lessonId}"
private const val ROUTE_QUIZ = "quiz/{courseId}"
private const val ROUTE_CERTIFICATES = "certificates"
private const val ROUTE_NOTIFICATIONS = "notifications"

private data class TopLevelTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TopLevelTabs = listOf(
    TopLevelTab(ROUTE_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopLevelTab(ROUTE_COURSES, "Courses", Icons.Filled.Explore, Icons.Outlined.Explore),
    TopLevelTab(ROUTE_AI_TUTOR, "AI Tutor", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    TopLevelTab(ROUTE_DASHBOARD, "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    TopLevelTab(ROUTE_HUB, "Hub", Icons.Filled.Hub, Icons.Outlined.Hub)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE setContent, ViewModels, or Firebase ops.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            AppRoot()
        }
    }
}

@Composable
private fun AppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        NexoraTheme(darkTheme = true) {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        val uid = currentUser!!.uid
        key(uid) {
            NexoraAppShell(currentUserId = uid)
        }
    }
}

@Composable
private fun NexoraAppShell(currentUserId: String) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val repository = remember(currentUserId) { NexoraRepository(appContext) }

    val nexoraViewModel: NexoraViewModel = viewModel(
        key = "nexora_$currentUserId",
        factory = viewModelFactory {
            initializer { NexoraViewModel(repository) }
        }
    )
    val aiTutorViewModel: AiTutorViewModel = viewModel(
        key = "ai_tutor_$currentUserId",
        factory = viewModelFactory {
            initializer { AiTutorViewModel(repository) }
        }
    )

    val profile by nexoraViewModel.userProfile.collectAsStateWithLifecycle()
    val courses by nexoraViewModel.allCatalogCourses.collectAsStateWithLifecycle()
    val enrollments by nexoraViewModel.enrollments.collectAsStateWithLifecycle()
    val quizResults by nexoraViewModel.quizResults.collectAsStateWithLifecycle()
    val certificates by nexoraViewModel.certificates.collectAsStateWithLifecycle()
    val notifications by nexoraViewModel.notifications.collectAsStateWithLifecycle()
    val instructorCourses by nexoraViewModel.instructorCourses.collectAsStateWithLifecycle()
    val adminAllCourses by nexoraViewModel.adminAllCourses.collectAsStateWithLifecycle()
    val myTickets by nexoraViewModel.mySupportTickets.collectAsStateWithLifecycle()
    val adminTickets by nexoraViewModel.adminSupportTickets.collectAsStateWithLifecycle()
    val verificationState by nexoraViewModel.verificationState.collectAsStateWithLifecycle()

    val darkTheme = profile?.darkModeEnabled != false
    val unreadCount = remember(notifications) { notifications.count { !it.read } }

    var pendingCategoryFilter by remember { mutableStateOf<String?>(null) }
    var pendingHubSection by remember { mutableStateOf("profile") }
    var previewArticle by remember { mutableStateOf<BlogArticle?>(null) }

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(Unit) {
        nexoraViewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Sync user preferred language into AI Tutor
    LaunchedEffect(profile?.preferredLanguage) {
        profile?.preferredLanguage?.let { aiTutorViewModel.setLanguage(it) }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME
    val isTopLevelRoute = TopLevelTabs.any { it.route == currentRoute }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    NexoraTheme(darkTheme = darkTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 640.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && isTopLevelRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        TopLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_rail_${tab.route}")
                            )
                        }
                    }
                }

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    floatingActionButton = {
                        if (isTopLevelRoute && currentRoute != ROUTE_AI_TUTOR) {
                            FloatingActionButton(
                                onClick = { navigateTopLevel(ROUTE_AI_TUTOR) },
                                containerColor = NexoraPrimaryBlue,
                                contentColor = Color.White,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("floating_ai_tutor_fab")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "Open Nexora AI Tutor"
                                )
                            }
                        }
                    },
                    bottomBar = {
                        if (!useRail && isTopLevelRoute) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp
                            ) {
                                TopLevelTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label, maxLines = 1) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = NexoraAccentCyan,
                                            selectedTextColor = NexoraAccentCyan,
                                            indicatorColor = NexoraPrimaryBlue.copy(alpha = 0.22f)
                                        ),
                                        modifier = Modifier.testTag("nav_bar_${tab.route}")
                                    )
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME
                        ) {
                            composable(ROUTE_HOME) {
                                HomeScreen(
                                    profile = profile,
                                    courses = courses,
                                    enrollments = enrollments,
                                    certificates = certificates,
                                    unreadNotificationCount = unreadCount,
                                    onToggleTheme = { nexoraViewModel.toggleDarkMode() },
                                    onOpenNotifications = { navController.navigate(ROUTE_NOTIFICATIONS) },
                                    onExploreCourses = { cat ->
                                        pendingCategoryFilter = cat
                                        navigateTopLevel(ROUTE_COURSES)
                                    },
                                    onOpenAiTutor = { navigateTopLevel(ROUTE_AI_TUTOR) },
                                    onOpenCourse = { courseId -> navController.navigate("course/$courseId") },
                                    onToggleBookmark = { courseId -> nexoraViewModel.toggleBookmark(courseId) },
                                    onOpenArticle = { article -> previewArticle = article },
                                    onOpenHubTool = { section ->
                                        if (section == "certificates") {
                                            navController.navigate(ROUTE_CERTIFICATES)
                                        } else {
                                            pendingHubSection = section
                                            navigateTopLevel(ROUTE_HUB)
                                        }
                                    }
                                )
                            }

                            composable(ROUTE_COURSES) {
                                CoursesScreen(
                                    courses = courses,
                                    enrollments = enrollments,
                                    bookmarkedIds = profile?.bookmarkedCourseIds.orEmpty(),
                                    initialCategory = pendingCategoryFilter,
                                    onOpenCourse = { courseId -> navController.navigate("course/$courseId") },
                                    onToggleBookmark = { courseId -> nexoraViewModel.toggleBookmark(courseId) }
                                )
                            }

                            composable(ROUTE_AI_TUTOR) {
                                AiTutorScreen(
                                    aiViewModel = aiTutorViewModel,
                                    planTier = profile?.planTier ?: "FREE",
                                    aiPromptCount = profile?.aiPromptCount ?: 0L,
                                    onShowSnackbar = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                                )
                            }

                            composable(ROUTE_DASHBOARD) {
                                StudentDashboardScreen(
                                    profile = profile,
                                    courses = courses,
                                    enrollments = enrollments,
                                    quizResults = quizResults,
                                    certificates = certificates,
                                    onOpenCourse = { courseId -> navController.navigate("course/$courseId") },
                                    onOpenAiTutor = { navigateTopLevel(ROUTE_AI_TUTOR) },
                                    onOpenCertificates = { navController.navigate(ROUTE_CERTIFICATES) },
                                    onExploreCourses = { navigateTopLevel(ROUTE_COURSES) }
                                )
                            }

                            composable(ROUTE_HUB) {
                                HubAndPortalsScreen(
                                    initialSection = pendingHubSection,
                                    profile = profile,
                                    isAdmin = nexoraViewModel.isAdmin,
                                    instructorCourses = instructorCourses,
                                    adminAllCourses = adminAllCourses,
                                    myTickets = myTickets,
                                    adminTickets = adminTickets,
                                    onOpenCertificates = { navController.navigate(ROUTE_CERTIFICATES) },
                                    onSelectPlan = { tier -> nexoraViewModel.selectSubscriptionPlan(tier) },
                                    onUpdateProfile = { name, user, bio, lang ->
                                        nexoraViewModel.updateProfile(name, user, bio, lang)
                                    },
                                    onToggleTheme = { nexoraViewModel.toggleDarkMode() },
                                    onSignOut = {
                                        signOutUser(
                                            credentialManager = credentialManager,
                                            scope = scope
                                        )
                                    },
                                    onCreateCourse = { t, d, c, diff, dur, lc, obj, done ->
                                        nexoraViewModel.publishInstructorCourse(t, d, c, diff, dur, lc, obj, done)
                                    },
                                    onDeleteCourse = { id -> nexoraViewModel.deleteInstructorCourse(id) },
                                    onSetCourseApproval = { id, status -> nexoraViewModel.setCourseApproval(id, status) },
                                    onSubmitTicket = { n, e, t, m, done ->
                                        nexoraViewModel.submitSupportInquiry(n, e, t, m, done)
                                    },
                                    onResolveTicket = { id -> nexoraViewModel.resolveTicket(id) }
                                )
                            }

                            composable(
                                route = ROUTE_COURSE_DETAIL,
                                arguments = listOf(navArgument("courseId") { type = NavType.StringType })
                            ) { backStack ->
                                val courseId = backStack.arguments?.getString("courseId") ?: ""
                                val course = nexoraViewModel.findCourseById(courseId)
                                if (course != null) {
                                    val enrollment = enrollments.firstOrNull { it.courseId == course.id }
                                    val cert = certificates.firstOrNull { it.courseId == course.id }
                                    val bookmarked = course.id in profile?.bookmarkedCourseIds.orEmpty()
                                    CourseDetailScreen(
                                        course = course,
                                        enrollment = enrollment,
                                        certificate = cert,
                                        bookmarked = bookmarked,
                                        onBack = { navController.popBackStack() },
                                        onEnroll = { nexoraViewModel.enrollCourse(course) },
                                        onToggleBookmark = { nexoraViewModel.toggleBookmark(course.id) },
                                        onOpenLesson = { lessonId ->
                                            if (enrollment == null) nexoraViewModel.enrollCourse(course)
                                            navController.navigate("lesson/${course.id}/$lessonId")
                                        },
                                        onStartQuiz = {
                                            if (enrollment == null) nexoraViewModel.enrollCourse(course)
                                            navController.navigate("quiz/${course.id}")
                                        },
                                        onClaimCertificate = { nexoraViewModel.issueCertificateForCourse(course) }
                                    )
                                } else {
                                    NexoraEmptyState(
                                        icon = Icons.Filled.Explore,
                                        title = "Course unavailable",
                                        subtitle = "This course could not be found."
                                    )
                                }
                            }

                            composable(
                                route = ROUTE_LESSON_VIEWER,
                                arguments = listOf(
                                    navArgument("courseId") { type = NavType.StringType },
                                    navArgument("lessonId") { type = NavType.StringType }
                                )
                            ) { backStack ->
                                val courseId = backStack.arguments?.getString("courseId") ?: ""
                                val lessonId = backStack.arguments?.getString("lessonId") ?: ""
                                val course = nexoraViewModel.findCourseById(courseId)
                                if (course != null) {
                                    val completedIds = enrollments
                                        .firstOrNull { it.courseId == course.id }
                                        ?.completedLessonIds
                                        .orEmpty()
                                    LessonViewerScreen(
                                        course = course,
                                        initialLessonId = lessonId,
                                        completedLessonIds = completedIds,
                                        onBack = { navController.popBackStack() },
                                        onToggleComplete = { lid -> nexoraViewModel.toggleLessonComplete(course, lid) },
                                        onAskAiAboutLesson = { lesson ->
                                            aiTutorViewModel.attachLessonContext(
                                                LessonAiContext(
                                                    courseTitle = course.title,
                                                    lessonTitle = lesson.title,
                                                    summary = lesson.summary,
                                                    studyNotes = lesson.studyNotes
                                                )
                                            )
                                            aiTutorViewModel.setSubject(course.category)
                                            aiTutorViewModel.startNewChat(keepContext = true)
                                            navigateTopLevel(ROUTE_AI_TUTOR)
                                        }
                                    )
                                }
                            }

                            composable(
                                route = ROUTE_QUIZ,
                                arguments = listOf(navArgument("courseId") { type = NavType.StringType })
                            ) { backStack ->
                                val courseId = backStack.arguments?.getString("courseId") ?: ""
                                val course = nexoraViewModel.findCourseById(courseId)
                                if (course != null) {
                                    QuizScreen(
                                        course = course,
                                        onBack = { navController.popBackStack() },
                                        onSubmitQuiz = { score, total, duration ->
                                            nexoraViewModel.recordQuizAttempt(course, score, total, duration)
                                        }
                                    )
                                }
                            }

                            composable(ROUTE_CERTIFICATES) {
                                CertificatesScreen(
                                    certificates = certificates,
                                    verificationState = verificationState,
                                    onBack = {
                                        nexoraViewModel.resetVerification()
                                        navController.popBackStack()
                                    },
                                    onVerifyCode = { code -> nexoraViewModel.verifyCertificate(code) },
                                    onShowSnackbar = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                                )
                            }

                            composable(ROUTE_NOTIFICATIONS) {
                                NotificationsScreen(
                                    notifications = notifications,
                                    onBack = { navController.popBackStack() },
                                    onMarkRead = { id -> nexoraViewModel.markNotificationRead(id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        previewArticle?.let { article ->
            AlertDialog(
                onDismissRequest = { previewArticle = null },
                title = { Text(article.title, style = MaterialTheme.typography.titleLarge) },
                text = {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Text(
                                "${article.author} • ${article.dateLabel} • ${article.readTimeMinutes} min read",
                                style = MaterialTheme.typography.labelSmall,
                                color = NexoraAccentCyan
                            )
                        }
                        items(article.bodyParagraphs) { para ->
                            Text(para, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { previewArticle = null }) { Text("Close") }
                }
            )
        }
    }
}

@Composable
private fun NotificationsScreen(
    notifications: List<UserNotification>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Notifications", style = MaterialTheme.typography.titleLarge)
        }
        if (notifications.isEmpty()) {
            NexoraEmptyState(
                icon = Icons.Filled.Notifications,
                title = "All caught up",
                subtitle = "Course enrollments, quiz achievements, and certificate awards will appear here."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(notifications, key = { it.id }) { notif ->
                    NexoraCard(
                        highlighted = !notif.read,
                        onClick = { if (!notif.read) onMarkRead(notif.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NexoraBadge(text = notif.category)
                                if (!notif.read) {
                                    Text("Tap to mark read", style = MaterialTheme.typography.labelSmall, color = NexoraAccentCyan)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(notif.title, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                notif.body,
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
