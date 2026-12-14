package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.signOutStudent
import com.example.data.ProgressRecord
import com.example.data.StudyNote
import com.example.data.TestSchedule
import com.example.data.UiState
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.GoogleSignInPortalCard
import com.example.ui.components.MasteryRingIndicator
import com.example.ui.components.ScoreTrendSparklineChart
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.BlissMonoLabelStyle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.VerifiedEmerald
import com.example.util.IntentActions
import com.example.viewmodel.StudentPortalViewModel
import com.google.firebase.auth.FirebaseUser
import kotlin.math.roundToInt

@Composable
fun PortalSignInGateScreen(
    onAuthSuccess: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                GoogleSignInPortalCard(
                    title = "Bliss Academy Student Portal",
                    subtitle = "Sign in with your Google account to view your personal test schedules, download study notes, track exam progress charts, and sync admission applications.",
                    onAuthSuccess = onAuthSuccess
                )
            }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Inside Your Student Workspace",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        PortalPreviewRow(
                            icon = Icons.Filled.CalendarMonth,
                            title = "Test Schedules",
                            body = "Track upcoming chapter assessments, dates, timings, syllabus checklists, and completion status."
                        )
                        PortalPreviewRow(
                            icon = Icons.Filled.Description,
                            title = "Downloadable Study Notes",
                            body = "Read revision guides, bookmark key sheets, and download notes directly to your device."
                        )
                        PortalPreviewRow(
                            icon = Icons.Filled.TrendingUp,
                            title = "Academic Progress Analytics",
                            body = "Log test scores to visualize subject mastery rings and performance trends over time."
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PortalPreviewRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AuthenticatedStudentPortalScreen(
    currentUser: FirebaseUser,
    viewModel: StudentPortalViewModel,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val testsState by viewModel.testSchedulesState.collectAsStateWithLifecycle()
    val notesState by viewModel.studyNotesState.collectAsStateWithLifecycle()
    val progressState by viewModel.progressRecordsState.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddTestDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showAddScoreDialog by remember { mutableStateOf(false) }
    var readingNote by remember { mutableStateOf<StudyNote?>(null) }
    var pendingDownloadNote by remember { mutableStateOf<StudyNote?>(null) }

    // Zero-permission SAF CreateDocument launcher for downloading study notes
    val saveNoteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        val note = pendingDownloadNote
        pendingDownloadNote = null
        if (uri != null && note != null) {
            try {
                val formatted = buildString {
                    appendLine("${note.title}")
                    appendLine("Subject: ${note.subject} | Chapter: ${note.chapter} | Type: ${note.fileTag}")
                    appendLine("==================================================")
                    appendLine()
                    appendLine(note.contentBody)
                }
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(formatted.toByteArray(Charsets.UTF_8))
                }
                onShowMessage("Downloaded \"${note.title}\" to device.")
            } catch (e: Exception) {
                onShowMessage("Download failed: ${e.localizedMessage ?: "unknown error"}")
            }
        }
    }

    val isCompletelyEmpty =
        (testsState as? UiState.Success)?.data?.isEmpty() == true &&
            (notesState as? UiState.Success)?.data?.isEmpty() == true &&
            (progressState as? UiState.Success)?.data?.isEmpty() == true

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
        ) {
            // Branded Student Header Bar
            Surface(color = AcademicNavy, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "STUDENT PORTAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentUser.displayName?.takeIf { it.isNotBlank() }
                                ?: currentUser.email
                                ?: "Bliss Student",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        currentUser.email?.let { email ->
                            Text(
                                text = email,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrispWhite.copy(alpha = 0.75f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = { viewModel.loadStarterTemplates() },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("portal_load_templates_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Load Starter Templates",
                                tint = ChampagneGold
                            )
                        }
                        IconButton(
                            onClick = {
                                signOutStudent(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = {
                                        onShowMessage("Signed out of Student Portal.")
                                    }
                                )
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("portal_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Sign Out",
                                tint = CrispWhite
                            )
                        }
                    }
                }
            }

            // Sub-Navigation Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Tests") },
                    modifier = Modifier.testTag("portal_tab_tests")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Notes") },
                    modifier = Modifier.testTag("portal_tab_notes")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Progress") },
                    modifier = Modifier.testTag("portal_tab_progress")
                )
            }

            if (isCompletelyEmpty) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "New Student Workspace",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Add your own records or load editable starter templates to try tests, downloadable notes, and charts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = { viewModel.loadStarterTemplates() },
                            modifier = Modifier.testTag("portal_seed_templates_banner_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AcademicNavy,
                                contentColor = CrispWhite
                            )
                        ) {
                            Text("Load Templates")
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> TestScheduleTabContent(
                    state = testsState,
                    onAddClick = { showAddTestDialog = true },
                    onToggleComplete = { test -> viewModel.toggleTestCompletion(test.id, !test.completed) },
                    onDelete = { test -> viewModel.deleteTestSchedule(test.id) }
                )
                1 -> StudyNotesTabContent(
                    state = notesState,
                    onAddClick = { showAddNoteDialog = true },
                    onReadNote = { readingNote = it },
                    onToggleBookmark = { note -> viewModel.toggleNoteBookmark(note.id, !note.bookmarked) },
                    onDownloadNote = { note ->
                        pendingDownloadNote = note
                        val safeName = note.title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(36)
                        saveNoteLauncher.launch("${safeName.ifBlank { "bliss_note" }}.txt")
                    },
                    onShareNote = { note ->
                        IntentActions.sharePlainText(
                            context = context,
                            subject = "${note.title} — Bliss Academy Study Note",
                            body = "${note.title}\nSubject: ${note.subject} (${note.chapter})\n\n${note.contentBody}"
                        )
                    },
                    onDelete = { note -> viewModel.deleteStudyNote(note.id) }
                )
                else -> ProgressTabContent(
                    state = progressState,
                    onAddScoreClick = { showAddScoreDialog = true },
                    onDeleteRecord = { rec -> viewModel.deleteProgressRecord(rec.id) }
                )
            }
        }
    }

    if (showAddTestDialog) {
        AddTestScheduleDialog(
            onDismiss = { showAddTestDialog = false },
            onSave = { test ->
                viewModel.addTestSchedule(test)
                showAddTestDialog = false
            }
        )
    }

    if (showAddNoteDialog) {
        AddStudyNoteDialog(
            onDismiss = { showAddNoteDialog = false },
            onSave = { note ->
                viewModel.addStudyNote(note)
                showAddNoteDialog = false
            }
        )
    }

    if (showAddScoreDialog) {
        AddProgressScoreDialog(
            onDismiss = { showAddScoreDialog = false },
            onSave = { record ->
                viewModel.addProgressRecord(record)
                showAddScoreDialog = false
            }
        )
    }

    readingNote?.let { note ->
        AlertDialog(
            onDismissRequest = { readingNote = null },
            title = { Text(note.title) },
            text = {
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    item {
                        GoldPillBadge(text = "${note.subject} · ${note.chapter}")
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = note.contentBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDownloadNote = note
                        val safeName = note.title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(36)
                        saveNoteLauncher.launch("${safeName.ifBlank { "bliss_note" }}.txt")
                        readingNote = null
                    }
                ) { Text("Download (.txt)") }
            },
            dismissButton = {
                TextButton(onClick = { readingNote = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun TestScheduleTabContent(
    state: UiState<List<TestSchedule>>,
    onAddClick: () -> Unit,
    onToggleComplete: (TestSchedule) -> Unit,
    onDelete: (TestSchedule) -> Unit
) {
    var selectedSubject by remember { mutableStateOf("All") }

    when (state) {
        is UiState.Loading -> LoadingPlaceholder()
        is UiState.Error -> ErrorPlaceholder(state.message)
        is UiState.Success -> {
            val subjects = remember(state.data) {
                listOf("All") + state.data.map { it.subject }.distinct().sorted()
            }
            val filtered = remember(state.data, selectedSubject) {
                if (selectedSubject == "All") state.data
                else state.data.filter { it.subject == selectedSubject }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Test Schedules", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${state.data.count { !it.completed }} upcoming · ${state.data.count { it.completed }} completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onAddClick,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("portal_add_test_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AcademicNavy, contentColor = CrispWhite)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Test")
                        }
                    }
                }

                if (subjects.size > 1) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(subjects) { subj ->
                                FilterChip(
                                    selected = selectedSubject == subj,
                                    onClick = { selectedSubject = subj },
                                    label = { Text(subj) }
                                )
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyPortalState(
                            title = "No tests scheduled yet",
                            subtitle = "Tap Add Test to schedule your upcoming chapter exams, dates, and syllabus checklist."
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { test ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                IconButton(
                                    onClick = { onToggleComplete(test) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (test.completed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                        contentDescription = if (test.completed) "Mark incomplete" else "Mark completed",
                                        tint = if (test.completed) VerifiedEmerald else MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    GoldPillBadge(text = test.subject)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = test.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            textDecoration = if (test.completed) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${test.examDateLabel} · ${test.timeSlot}",
                                        style = BlissMonoLabelStyle,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (test.syllabus.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = test.syllabus,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDelete(test) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Delete test",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyNotesTabContent(
    state: UiState<List<StudyNote>>,
    onAddClick: () -> Unit,
    onReadNote: (StudyNote) -> Unit,
    onToggleBookmark: (StudyNote) -> Unit,
    onDownloadNote: (StudyNote) -> Unit,
    onShareNote: (StudyNote) -> Unit,
    onDelete: (StudyNote) -> Unit
) {
    var selectedSubject by remember { mutableStateOf("All") }

    when (state) {
        is UiState.Loading -> LoadingPlaceholder()
        is UiState.Error -> ErrorPlaceholder(state.message)
        is UiState.Success -> {
            val subjects = remember(state.data) {
                listOf("All") + state.data.map { it.subject }.distinct().sorted()
            }
            val filtered = remember(state.data, selectedSubject) {
                if (selectedSubject == "All") state.data
                else state.data.filter { it.subject == selectedSubject }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Downloadable Notes", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${state.data.size} study sheets ready to read or save",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onAddClick,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("portal_add_note_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AcademicNavy, contentColor = CrispWhite)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Note")
                        }
                    }
                }

                if (subjects.size > 1) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(subjects) { subj ->
                                FilterChip(
                                    selected = selectedSubject == subj,
                                    onClick = { selectedSubject = subj },
                                    label = { Text(subj) }
                                )
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyPortalState(
                            title = "No study notes saved yet",
                            subtitle = "Add personal revision sheets or load starter templates to preview and download notes."
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { note ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onReadNote(note) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GoldPillBadge(text = "${note.subject} · ${note.fileTag}")
                                    Row {
                                        IconButton(
                                            onClick = { onToggleBookmark(note) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (note.bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                                contentDescription = "Toggle bookmark",
                                                tint = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDelete(note) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Delete note",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = note.chapter,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = note.contentBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onDownloadNote(note) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("download_note_${note.id}"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AcademicNavy,
                                            contentColor = CrispWhite
                                        )
                                    ) {
                                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Download")
                                    }
                                    OutlinedButton(
                                        onClick = { onShareNote(note) },
                                        modifier = Modifier.height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Filled.Share, contentDescription = "Share Note", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressTabContent(
    state: UiState<List<ProgressRecord>>,
    onAddScoreClick: () -> Unit,
    onDeleteRecord: (ProgressRecord) -> Unit
) {
    when (state) {
        is UiState.Loading -> LoadingPlaceholder()
        is UiState.Error -> ErrorPlaceholder(state.message)
        is UiState.Success -> {
            val records = state.data
            val overallAvg = remember(records) {
                if (records.isEmpty()) 0f else records.map { it.percentage }.average().toFloat()
            }
            val highestPct = remember(records) {
                records.maxOfOrNull { it.percentage } ?: 0f
            }
            val bySubject = remember(records) {
                records.groupBy { it.subject }
                    .mapValues { (_, list) -> list.map { it.percentage }.average().toFloat() }
                    .entries.sortedByDescending { it.value }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Academic Progress", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${records.size} logged assessments",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onAddScoreClick,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("portal_log_score_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AcademicNavy, contentColor = CrispWhite)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Log Score")
                        }
                    }
                }

                if (records.isEmpty()) {
                    item {
                        EmptyPortalState(
                            title = "No exam scores tracked yet",
                            subtitle = "Tap Log Score to record your test results and generate live mastery rings and trend charts."
                        )
                    }
                } else {
                    // KPI Summary + Mastery Ring Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                MasteryRingIndicator(
                                    percentage = overallAvg,
                                    label = "Overall Avg"
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MetricRow(label = "Assessments Logged", value = "${records.size}")
                                    MetricRow(label = "Highest Score", value = "${highestPct.roundToInt()}%")
                                    MetricRow(label = "Subjects Tracked", value = "${bySubject.size}")
                                }
                            }
                        }
                    }

                    // Trend Sparkline Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text("Performance Trend", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Recent test score percentages in chronological order",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                ScoreTrendSparklineChart(records = records)
                            }
                        }
                    }

                    // Subject Mastery Breakdown
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("Subject Mastery", style = MaterialTheme.typography.titleMedium)
                                bySubject.forEach { (subject, avgPct) ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(subject, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = "${avgPct.roundToInt()}%",
                                                style = BlissMonoLabelStyle.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { (avgPct / 100f).coerceIn(0f, 1f) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(99.dp)),
                                            color = if (avgPct >= 80f) VerifiedEmerald else MaterialTheme.colorScheme.secondary,
                                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text("Recent Test Scores", style = MaterialTheme.typography.titleMedium)
                    }

                    items(records, key = { it.id }) { rec ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = AcademicNavy,
                                    modifier = Modifier.width(64.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "${rec.percentage.roundToInt()}%",
                                            style = BlissMonoLabelStyle.copy(fontWeight = FontWeight.Bold),
                                            color = ChampagneGold
                                        )
                                        Text(
                                            text = "${rec.scoreObtained.roundToInt()}/${rec.maxScore.roundToInt()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CrispWhite.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.testName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${rec.subject} · ${rec.dateLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (rec.remarks.isNotBlank()) {
                                        Text(
                                            text = rec.remarks,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteRecord(rec) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Delete score entry",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = BlissMonoLabelStyle.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun LoadingPlaceholder() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorPlaceholder(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun EmptyPortalState(title: String, subtitle: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AddTestScheduleDialog(
    onDismiss: () -> Unit,
    onSave: (TestSchedule) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var examDate by remember { mutableStateOf("") }
    var timeSlot by remember { mutableStateOf("") }
    var syllabus by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Test Schedule") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it; error = null }, label = { Text("Test Title *") }, singleLine = true)
                OutlinedTextField(value = subject, onValueChange = { subject = it; error = null }, label = { Text("Subject *") }, singleLine = true)
                OutlinedTextField(value = examDate, onValueChange = { examDate = it; error = null }, label = { Text("Date (e.g., 22 Dec) *") }, singleLine = true)
                OutlinedTextField(value = timeSlot, onValueChange = { timeSlot = it; error = null }, label = { Text("Time (e.g., 9:00 AM) *") }, singleLine = true)
                OutlinedTextField(value = syllabus, onValueChange = { syllabus = it }, label = { Text("Syllabus / Topics") }, minLines = 2)
                error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when {
                        title.trim().length < 2 -> error = "Enter a test title."
                        subject.trim().length < 2 -> error = "Enter a subject name."
                        examDate.trim().length < 2 -> error = "Enter the exam date."
                        timeSlot.trim().length < 2 -> error = "Enter the time slot."
                        else -> onSave(
                            TestSchedule(
                                title = title.trim(),
                                subject = subject.trim(),
                                examDateLabel = examDate.trim(),
                                timeSlot = timeSlot.trim(),
                                syllabus = syllabus.trim(),
                                completed = false
                            )
                        )
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddStudyNoteDialog(
    onDismiss: () -> Unit,
    onSave: (StudyNote) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var chapter by remember { mutableStateOf("") }
    var fileTag by remember { mutableStateOf("Revision Sheet") }
    var content by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Study Note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it; error = null }, label = { Text("Note Title *") }, singleLine = true)
                OutlinedTextField(value = subject, onValueChange = { subject = it; error = null }, label = { Text("Subject *") }, singleLine = true)
                OutlinedTextField(value = chapter, onValueChange = { chapter = it; error = null }, label = { Text("Chapter / Unit *") }, singleLine = true)
                OutlinedTextField(value = fileTag, onValueChange = { fileTag = it }, label = { Text("Category (e.g., Formula Bank)") }, singleLine = true)
                OutlinedTextField(value = content, onValueChange = { content = it; error = null }, label = { Text("Note Content *") }, minLines = 3)
                error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when {
                        title.trim().length < 2 -> error = "Enter a note title."
                        subject.trim().length < 2 -> error = "Enter a subject."
                        chapter.trim().isEmpty() -> error = "Enter a chapter name."
                        content.trim().length < 5 -> error = "Write at least 5 characters of study notes."
                        else -> onSave(
                            StudyNote(
                                title = title.trim(),
                                subject = subject.trim(),
                                chapter = chapter.trim(),
                                fileTag = fileTag.trim().ifBlank { "Revision Sheet" },
                                contentBody = content.trim(),
                                bookmarked = false
                            )
                        )
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddProgressScoreDialog(
    onDismiss: () -> Unit,
    onSave: (ProgressRecord) -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var testName by remember { mutableStateOf("") }
    var scoreText by remember { mutableStateOf("") }
    var maxScoreText by remember { mutableStateOf("100") }
    var dateLabel by remember { mutableStateOf("") }
    var remarks by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Test Score") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = subject, onValueChange = { subject = it; error = null }, label = { Text("Subject *") }, singleLine = true)
                OutlinedTextField(value = testName, onValueChange = { testName = it; error = null }, label = { Text("Test Name *") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = scoreText,
                        onValueChange = { scoreText = it; error = null },
                        label = { Text("Score *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxScoreText,
                        onValueChange = { maxScoreText = it; error = null },
                        label = { Text("Max *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(value = dateLabel, onValueChange = { dateLabel = it; error = null }, label = { Text("Date (e.g., 14 Dec) *") }, singleLine = true)
                OutlinedTextField(value = remarks, onValueChange = { remarks = it }, label = { Text("Reflection / Remarks") }, singleLine = true)
                error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val obtained = scoreText.toDoubleOrNull()
                    val max = maxScoreText.toDoubleOrNull()
                    when {
                        subject.trim().length < 2 -> error = "Enter subject name."
                        testName.trim().length < 2 -> error = "Enter test name."
                        max == null || max <= 0.0 || max > 1000.0 -> error = "Max score must be 1–1000."
                        obtained == null || obtained < 0.0 || obtained > max -> error = "Score must be between 0 and $max."
                        dateLabel.trim().length < 2 -> error = "Enter test date."
                        else -> onSave(
                            ProgressRecord(
                                subject = subject.trim(),
                                testName = testName.trim(),
                                scoreObtained = obtained,
                                maxScore = max,
                                dateLabel = dateLabel.trim(),
                                remarks = remarks.trim()
                            )
                        )
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
