package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.NexoraCatalog
import com.example.model.BlogArticle
import com.example.model.CatalogCourse
import com.example.model.Certificate
import com.example.model.Enrollment
import com.example.model.UserProfile
import com.example.ui.components.NexoraBadge
import com.example.ui.components.NexoraCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.NexoraAccentCyan
import com.example.ui.theme.NexoraMidnightBg
import com.example.ui.theme.NexoraPrimaryBlue
import com.example.ui.theme.NexoraSuccess
import com.example.ui.theme.NexoraWarning

@Composable
fun HomeScreen(
    profile: UserProfile?,
    courses: List<CatalogCourse>,
    enrollments: List<Enrollment>,
    certificates: List<Certificate>,
    unreadNotificationCount: Int,
    onToggleTheme: () -> Unit,
    onOpenNotifications: () -> Unit,
    onExploreCourses: (String?) -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenCourse: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenArticle: (BlogArticle) -> Unit,
    onOpenHubTool: (String) -> Unit
) {
    val bookmarkedIds = profile?.bookmarkedCourseIds.orEmpty()
    val enrollmentMap = remember(enrollments) { enrollments.associateBy { it.courseId } }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Brand Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 12.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_nexora_logo_1797185185542),
                        contentDescription = "Nexora Logo",
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "NEXORA",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Learn Today. Lead Tomorrow.",
                            style = MaterialTheme.typography.labelSmall,
                            color = NexoraAccentCyan
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (profile?.darkModeEnabled != false) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Toggle dark or light theme",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotificationCount > 0) {
                                    Badge(containerColor = NexoraPrimaryBlue) {
                                        Text(unreadNotificationCount.toString(), color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }

        // Futuristic Hero Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(NexoraMidnightBg)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_nexora_1797185185281),
                    contentDescription = "Nexora Technologies hero banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    NexoraMidnightBg.copy(alpha = 0.4f),
                                    NexoraMidnightBg.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    NexoraBadge(text = "AI-POWERED LEARNING PLATFORM")
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Learn Smarter.\nThink Bigger.\nAchieve More.",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Explore courses, track progress, earn verified certificates, and get instant help from Nexora AI Tutor.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onExploreCourses(null) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NexoraPrimaryBlue),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hero_start_learning_button")
                        ) {
                            Text("Start Learning", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onOpenAiTutor,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NexoraAccentCyan),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hero_ask_ai_button")
                        ) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = NexoraAccentCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Ask AI Tutor", color = NexoraAccentCyan, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Active Learning Progress Strip (if enrolled)
        if (enrollments.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(
                        title = "Continue Learning",
                        subtitle = "${enrollments.size} enrolled • ${certificates.size} certificates earned"
                    )
                    Spacer(Modifier.height(10.dp))
                    val latest = enrollments.first()
                    NexoraCard(
                        highlighted = true,
                        onClick = { onOpenCourse(latest.courseId) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NexoraBadge(text = latest.category)
                                Text(
                                    text = "${latest.progressPercent}% Complete",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NexoraAccentCyan
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = latest.courseTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { (latest.progressPercent / 100f).coerceIn(0f, 1f) },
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
            }
        }

        // Learning Categories
        item {
            Column {
                SectionHeader(
                    title = "Learning Categories",
                    subtitle = "11 career-ready disciplines",
                    actionLabel = "View All",
                    onActionClick = { onExploreCourses(null) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(NexoraCatalog.categories.filter { it != "All" }) { category ->
                        Surface(
                            onClick = { onExploreCourses(category) },
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.School,
                                    contentDescription = null,
                                    tint = NexoraAccentCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Popular Courses Carousel
        item {
            Column {
                SectionHeader(
                    title = "Popular Courses",
                    subtitle = "Curated tracks with interactive quizzes & certificates",
                    actionLabel = "Explore",
                    onActionClick = { onExploreCourses(null) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(courses, key = { it.id }) { course ->
                        val bookmarked = course.id in bookmarkedIds
                        val enrollment = enrollmentMap[course.id]
                        CourseCarouselCard(
                            course = course,
                            bookmarked = bookmarked,
                            progressPercent = enrollment?.progressPercent?.toInt(),
                            onClick = { onOpenCourse(course.id) },
                            onToggleBookmark = { onToggleBookmark(course.id) }
                        )
                    }
                }
            }
        }

        // AI Tutor Introduction Spotlight
        item {
            NexoraCard(
                highlighted = true,
                onClick = onOpenAiTutor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_ai_spotlight_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_tutor_banner_1797185187125),
                        contentDescription = "Nexora AI Tutor",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        NexoraBadge(text = "LIVE GEMINI AI")
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Meet Nexora AI Tutor",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "English, Urdu & Hindi support. Step-by-step homework hints, coding help, flashcards & lesson Q&A.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Why Choose Nexora & Quick Platform Links
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = "Platform Ecosystem",
                    subtitle = "Plans, certificates, instructor studio & support"
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickPlatformTile(
                        title = "Pricing Plans",
                        subtitle = "Free, Pro, Premium",
                        onClick = { onOpenHubTool("pricing") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickPlatformTile(
                        title = "Certificates",
                        subtitle = "Verify & Download",
                        onClick = { onOpenHubTool("certificates") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickPlatformTile(
                        title = "Instructor Studio",
                        subtitle = "Author & publish",
                        onClick = { onOpenHubTool("instructor") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickPlatformTile(
                        title = "Contact & FAQ",
                        subtitle = "24/7 Support",
                        onClick = { onOpenHubTool("contact") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Expert Instructors
        item {
            Column {
                SectionHeader(
                    title = "Expert Instructors",
                    subtitle = "Learn from industry architects & educators",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(NexoraCatalog.instructors, key = { it.id }) { inst ->
                        NexoraCard(modifier = Modifier.width(230.dp)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(listOf(NexoraPrimaryBlue, NexoraAccentCyan))
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = inst.name.split(" ").take(2).joinToString("") { it.take(1) },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = inst.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = inst.title,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NexoraAccentCyan
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = inst.bio,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Latest Educational Blog Articles
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = "Latest Educational Articles",
                    subtitle = "Tutorials, AI news & study science",
                    actionLabel = "All Blog",
                    onActionClick = { onOpenHubTool("blog") }
                )
                Spacer(Modifier.height(10.dp))
                NexoraCatalog.blogArticles.take(2).forEach { article ->
                    NexoraCard(
                        onClick = { onOpenArticle(article) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = article.coverRes),
                                contentDescription = article.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${article.category} • ${article.readTimeMinutes} min read",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NexoraAccentCyan
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = article.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = article.author,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Interactive FAQ Accordion
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = "Frequently Asked Questions",
                    subtitle = "Everything you need to know about Nexora"
                )
                Spacer(Modifier.height(10.dp))
                NexoraCatalog.faqItems.forEach { faq ->
                    var expanded by remember { mutableStateOf(false) }
                    NexoraCard(
                        onClick = { expanded = !expanded },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = faq.question,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = if (expanded) "Collapse" else "Expand",
                                    tint = NexoraAccentCyan
                                )
                            }
                            AnimatedVisibility(visible = expanded) {
                                Text(
                                    text = faq.answer,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseCarouselCard(
    course: CatalogCourse,
    bookmarked: Boolean,
    progressPercent: Int?,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    NexoraCard(
        onClick = onClick,
        modifier = Modifier.width(260.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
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
                            Brush.verticalGradient(listOf(Color.Transparent, NexoraMidnightBg.copy(alpha = 0.75f)))
                        )
                )
                NexoraBadge(
                    text = course.difficulty,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                )
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (bookmarked) "Remove bookmark" else "Bookmark course",
                        tint = if (bookmarked) NexoraAccentCyan else Color.White
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = null,
                        tint = NexoraWarning,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${course.rating} • ${course.durationLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = course.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = NexoraAccentCyan
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = course.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${course.instructorName} • ${course.lessons.size} lessons",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (progressPercent != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            tint = NexoraSuccess,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Enrolled • $progressPercent%",
                            style = MaterialTheme.typography.labelSmall,
                            color = NexoraSuccess
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickPlatformTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NexoraCard(
        onClick = onClick,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = NexoraAccentCyan
            )
        }
    }
}
