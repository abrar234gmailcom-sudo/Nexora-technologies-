package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactSupport
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NexoraCatalog
import com.example.model.BlogArticle
import com.example.model.CourseDoc
import com.example.model.SupportTicket
import com.example.model.UserProfile
import com.example.ui.components.NexoraBadge
import com.example.ui.components.NexoraCard
import com.example.ui.components.NexoraEmptyState
import com.example.ui.theme.NexoraAccentCyan
import com.example.ui.theme.NexoraError
import com.example.ui.theme.NexoraPrimaryBlue
import com.example.ui.theme.NexoraSuccess
import com.example.ui.theme.NexoraWarning

@Composable
fun HubAndPortalsScreen(
    initialSection: String,
    profile: UserProfile?,
    isAdmin: Boolean,
    instructorCourses: List<CourseDoc>,
    adminAllCourses: List<CourseDoc>,
    myTickets: List<SupportTicket>,
    adminTickets: List<SupportTicket>,
    onOpenCertificates: () -> Unit,
    onSelectPlan: (String) -> Unit,
    onUpdateProfile: (String, String, String, String) -> Unit,
    onToggleTheme: () -> Unit,
    onSignOut: () -> Unit,
    onCreateCourse: (String, String, String, String, String, Int, String, () -> Unit) -> Unit,
    onDeleteCourse: (String) -> Unit,
    onSetCourseApproval: (String, String) -> Unit,
    onSubmitTicket: (String, String, String, String, () -> Unit) -> Unit,
    onResolveTicket: (String) -> Unit
) {
    val sections = remember(isAdmin) {
        buildList {
            add("profile" to "Profile")
            add("pricing" to "Pricing")
            add("instructor" to "Instructor")
            if (isAdmin) add("admin" to "Admin")
            add("blog" to "Blog")
            add("contact" to "Contact")
        }
    }
    var activeSection by remember(initialSection) {
        mutableStateOf(if (sections.any { it.first == initialSection }) initialSection else "profile")
    }
    var selectedArticle by remember { mutableStateOf<BlogArticle?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Nexora Platform Hub", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Account, Plans, Instructor Studio, Blog & Support",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    onClick = onOpenCertificates,
                    color = NexoraPrimaryBlue.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = NexoraAccentCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Certs", style = MaterialTheme.typography.labelMedium, color = NexoraAccentCyan)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sections) { (key, label) ->
                    FilterChip(
                        selected = activeSection == key,
                        onClick = { activeSection = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NexoraPrimaryBlue,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("hub_tab_$key")
                    )
                }
            }
        }

        when (activeSection) {
            "profile" -> ProfileSettingsSection(
                profile = profile,
                onUpdateProfile = onUpdateProfile,
                onToggleTheme = onToggleTheme,
                onSignOut = onSignOut
            )
            "pricing" -> PricingPlansSection(
                currentPlan = profile?.planTier ?: "FREE",
                onSelectPlan = onSelectPlan
            )
            "instructor" -> InstructorStudioSection(
                authoredCourses = instructorCourses,
                onCreateCourse = onCreateCourse,
                onDeleteCourse = onDeleteCourse
            )
            "admin" -> AdminPanelSection(
                allCourses = adminAllCourses,
                allTickets = adminTickets,
                onSetCourseApproval = onSetCourseApproval,
                onResolveTicket = onResolveTicket
            )
            "blog" -> BlogSection(
                onOpenArticle = { selectedArticle = it }
            )
            "contact" -> ContactSupportSection(
                profile = profile,
                myTickets = myTickets,
                onSubmitTicket = onSubmitTicket
            )
        }
    }

    selectedArticle?.let { article ->
        AlertDialog(
            onDismissRequest = { selectedArticle = null },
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
                TextButton(onClick = { selectedArticle = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun ProfileSettingsSection(
    profile: UserProfile?,
    onUpdateProfile: (String, String, String, String) -> Unit,
    onToggleTheme: () -> Unit,
    onSignOut: () -> Unit
) {
    var displayName by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "") }
    var username by remember(profile?.username) { mutableStateOf(profile?.username ?: "") }
    var bio by remember(profile?.bio) { mutableStateOf(profile?.bio ?: "") }
    var prefLang by remember(profile?.preferredLanguage) { mutableStateOf(profile?.preferredLanguage ?: "English") }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            NexoraCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = NexoraAccentCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Student Profile", style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        text = "Email: ${profile?.email ?: "Google Account"} • Role: ${profile?.role ?: "STUDENT"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text("Bio / Learning Goal") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Default AI Tutor Language", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NexoraCatalog.aiLanguages.forEach { lang ->
                            FilterChip(
                                selected = prefLang == lang,
                                onClick = { prefLang = lang },
                                label = { Text(lang) }
                            )
                        }
                    }
                    Button(
                        onClick = { onUpdateProfile(displayName, username, bio, prefLang) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NexoraPrimaryBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_profile_button")
                    ) {
                        Text("Save Profile Changes")
                    }
                }
            }
        }

        item {
            NexoraCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Dark Futuristic Mode", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Switch between Nexora Dark & Crisp Light theme",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile?.darkModeEnabled != false,
                        onCheckedChange = { onToggleTheme() }
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, NexoraError),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = NexoraError)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = NexoraError)
            }
        }
    }
}

@Composable
private fun PricingPlansSection(
    currentPlan: String,
    onSelectPlan: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Choose your Nexora membership. Subscription tier preferences sync to your profile; production billing connects via a secure payment backend.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(NexoraCatalog.pricingPlans, key = { it.id }) { plan ->
            val isActive = currentPlan == plan.id
            NexoraCard(
                highlighted = plan.highlighted || isActive,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Payments, contentDescription = null, tint = NexoraAccentCyan)
                            Spacer(Modifier.width(8.dp))
                            Text(plan.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        }
                        if (isActive) {
                            NexoraBadge(text = "ACTIVE", containerColor = NexoraSuccess.copy(alpha = 0.2f), contentColor = NexoraSuccess)
                        } else if (plan.highlighted) {
                            NexoraBadge(text = "MOST POPULAR")
                        }
                    }
                    Text(plan.priceMonthly, style = MaterialTheme.typography.headlineMedium, color = NexoraAccentCyan)
                    Text(plan.tagline, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    NexoraBadge(text = plan.aiQuotaLabel)
                    Spacer(Modifier.height(4.dp))
                    plan.features.forEach { feat ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NexoraSuccess, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(feat, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = { onSelectPlan(plan.id) },
                        enabled = !isActive,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NexoraPrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isActive) "Current Plan" else "Select ${plan.name}")
                    }
                }
            }
        }
    }
}

@Composable
private fun InstructorStudioSection(
    authoredCourses: List<CourseDoc>,
    onCreateCourse: (String, String, String, String, String, Int, String, () -> Unit) -> Unit,
    onDeleteCourse: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Web Development") }
    var difficulty by remember { mutableStateOf("Beginner") }
    var duration by remember { mutableStateOf("4h 30m") }
    var lessonCountText by remember { mutableStateOf("4") }
    var objectives by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            NexoraCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Create, contentDescription = null, tint = NexoraAccentCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Create a New Course", style = MaterialTheme.typography.titleLarge)
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Course Title (min 3 chars)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("instructor_course_title_input")
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Course Description (min 10 chars)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Category", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(NexoraCatalog.categories.filter { it != "All" }) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Beginner", "Intermediate", "Advanced").forEach { diff ->
                            FilterChip(
                                selected = difficulty == diff,
                                onClick = { difficulty = diff },
                                label = { Text(diff) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = duration,
                            onValueChange = { duration = it },
                            label = { Text("Duration") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lessonCountText,
                            onValueChange = { lessonCountText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Lessons (1-20)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = objectives,
                        onValueChange = { objectives = it },
                        label = { Text("Learning Objectives (one per line)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val lessons = lessonCountText.toIntOrNull()?.coerceIn(1, 20) ?: 4
                            onCreateCourse(title, description, category, difficulty, duration, lessons, objectives) {
                                title = ""
                                description = ""
                                objectives = ""
                            }
                        },
                        enabled = title.trim().length >= 3 && description.trim().length >= 10,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NexoraPrimaryBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("instructor_publish_course_button")
                    ) {
                        Text("Submit Course to Nexora")
                    }
                }
            }
        }

        item {
            Text("My Authored Courses (${authoredCourses.size})", style = MaterialTheme.typography.titleLarge)
        }

        if (authoredCourses.isEmpty()) {
            item {
                NexoraEmptyState(
                    icon = Icons.Filled.Create,
                    title = "No authored courses yet",
                    subtitle = "Publish your first course above to see its approval status and manage it here."
                )
            }
        } else {
            items(authoredCourses, key = { it.id }) { doc ->
                NexoraCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            NexoraBadge(
                                text = doc.approvalStatus,
                                contentColor = when (doc.approvalStatus) {
                                    "APPROVED" -> NexoraSuccess
                                    "REJECTED" -> NexoraError
                                    else -> NexoraWarning
                                }
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(doc.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${doc.category} • ${doc.difficulty} • ${doc.lessonCount} lessons",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteCourse(doc.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete course", tint = NexoraError)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPanelSection(
    allCourses: List<CourseDoc>,
    allTickets: List<SupportTicket>,
    onSetCourseApproval: (String, String) -> Unit,
    onResolveTicket: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            NexoraCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = NexoraAccentCyan, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Administrator Governance Panel", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${allCourses.size} instructor courses • ${allTickets.count { it.status == "OPEN" }} open support tickets",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Text("Course Approval Queue", style = MaterialTheme.typography.titleMedium)
        }
        if (allCourses.isEmpty()) {
            item {
                Text("No instructor-submitted courses yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(allCourses, key = { "admin_${it.id}" }) { doc ->
                NexoraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(doc.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            NexoraBadge(text = doc.approvalStatus)
                        }
                        Text("By ${doc.authorName} • ${doc.category}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onSetCourseApproval(doc.id, "APPROVED") },
                                colors = ButtonDefaults.buttonColors(containerColor = NexoraSuccess),
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Approve") }
                            OutlinedButton(
                                onClick = { onSetCourseApproval(doc.id, "REJECTED") },
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Reject", color = NexoraError) }
                        }
                    }
                }
            }
        }

        item {
            Text("Support Inquiries (${allTickets.size})", style = MaterialTheme.typography.titleMedium)
        }
        items(allTickets, key = { "admin_ticket_${it.id}" }) { ticket ->
            NexoraCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(ticket.topic, style = MaterialTheme.typography.titleSmall)
                        NexoraBadge(text = ticket.status)
                    }
                    Text("${ticket.senderName} (${ticket.senderEmail})", style = MaterialTheme.typography.labelSmall, color = NexoraAccentCyan)
                    Text(ticket.message, style = MaterialTheme.typography.bodySmall)
                    if (ticket.status == "OPEN") {
                        Button(
                            onClick = { onResolveTicket(ticket.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = NexoraPrimaryBlue),
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("Mark Resolved") }
                    }
                }
            }
        }
    }
}

@Composable
private fun BlogSection(
    onOpenArticle: (BlogArticle) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        NexoraCatalog.blogArticles.filter {
            query.isBlank() || it.title.contains(query, true) || it.category.contains(query, true)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search tutorials, AI news, study tips...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        items(filtered, key = { it.id }) { article ->
            NexoraCard(
                onClick = { onOpenArticle(article) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Image(
                        painter = painterResource(id = article.coverRes),
                        contentDescription = article.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    )
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Article, contentDescription = null, tint = NexoraAccentCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "${article.category} • ${article.readTimeMinutes} min read",
                                style = MaterialTheme.typography.labelSmall,
                                color = NexoraAccentCyan
                            )
                        }
                        Text(article.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            article.excerpt,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactSupportSection(
    profile: UserProfile?,
    myTickets: List<SupportTicket>,
    onSubmitTicket: (String, String, String, String, () -> Unit) -> Unit
) {
    var name by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "") }
    var email by remember(profile?.email) { mutableStateOf(profile?.email ?: "") }
    var topic by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            NexoraCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ContactSupport, contentDescription = null, tint = NexoraAccentCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Contact Nexora Support", style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        "Support email: support@nexoratech.edu • Submitted inquiries are saved directly to Cloud Firestore.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text("Topic (e.g. Courses, AI Tutor, Billing)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("support_topic_input")
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("How can we help?") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("support_message_input")
                    )
                    Button(
                        onClick = {
                            onSubmitTicket(name, email, topic, message) {
                                topic = ""
                                message = ""
                            }
                        },
                        enabled = name.isNotBlank() && email.contains("@") && topic.trim().length >= 2 && message.trim().length >= 5,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NexoraPrimaryBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("support_submit_button")
                    ) {
                        Text("Submit Support Inquiry")
                    }
                }
            }
        }

        if (myTickets.isNotEmpty()) {
            item {
                Text("My Support Tickets (${myTickets.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(myTickets, key = { it.id }) { t ->
                NexoraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(t.topic, style = MaterialTheme.typography.titleSmall)
                            NexoraBadge(
                                text = t.status,
                                contentColor = if (t.status == "RESOLVED") NexoraSuccess else NexoraAccentCyan
                            )
                        }
                        Text(t.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
