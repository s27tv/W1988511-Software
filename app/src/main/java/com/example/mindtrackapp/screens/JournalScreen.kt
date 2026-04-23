package com.example.mindtrackapp.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mindtrackapp.model.Journal
import com.example.mindtrackapp.viewmodel.MindTrackViewModel
import java.text.SimpleDateFormat
import java.util.Locale

data class JournalMoodOption(
    val level: Int,
    val emoji: String,
    val label: String,
    val color: Color
)

val journalMoods = listOf(
    JournalMoodOption(1, "😢", "Terrible", Color(0xFFE53935)),
    JournalMoodOption(2, "😔", "Poor", Color(0xFFFB8C00)),
    JournalMoodOption(3, "😐", "Okay", Color(0xFFFDD835)),
    JournalMoodOption(4, "😊", "Good", Color(0xFF9CCC65)),
    JournalMoodOption(5, "😁", "Excellent", Color(0xFF2E7D32))
)

@Composable
fun JournalScreen(
    vm: MindTrackViewModel,
    padding: PaddingValues,
    onLoginRequired: () -> Unit,
    onSignupRequired: () -> Unit
) {
    val entries by vm.journalEntries.collectAsState()
    val currentUser by vm.currentUser.collectAsState()

    val sortedEntries = remember(entries) { entries.sortedByDescending { it.dateKey } }
    val latestEntryDate = sortedEntries.firstOrNull()?.dateKey?.let { formatJournalDate(it) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedMoodFilter by remember { mutableStateOf<Int?>(null) }

    val filteredEntries = remember(sortedEntries, searchQuery, selectedMoodFilter) {
        sortedEntries.filter { entry ->
            val matchesSearch =
                searchQuery.isBlank() ||
                        entry.title.contains(searchQuery, ignoreCase = true) ||
                        entry.content.contains(searchQuery, ignoreCase = true)

            val matchesMood =
                selectedMoodFilter == null || entry.moodScore == selectedMoodFilter

            matchesSearch && matchesMood
        }
    }

    var showDetailScreen by remember { mutableStateOf(false) }
    var showEditorScreen by remember { mutableStateOf(false) }
    var selectedEntry by remember { mutableStateOf<Journal?>(null) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var moodLevel by remember { mutableStateOf<Int?>(null) }
    var showAuthDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    fun openNew() {
        if (!vm.isLoggedIn()) {
            showAuthDialog = true
            return
        }
        title = ""
        content = ""
        moodLevel = null
        selectedEntry = null
        showDetailScreen = false
        showEditorScreen = true
    }

    fun openEntry(entry: Journal) {
        if (!vm.isLoggedIn()) {
            showAuthDialog = true
            return
        }
        selectedEntry = entry
        showDetailScreen = true
    }

    fun beginEditSelectedEntry() {
        selectedEntry?.let { entry ->
            title = entry.title
            content = entry.content
            moodLevel = entry.moodScore
            showDetailScreen = false
            showEditorScreen = true
        }
    }

    fun save() {
        if (title.isBlank() || content.isBlank()) return
        if (!vm.isLoggedIn()) {
            showAuthDialog = true
            return
        }

        if (selectedEntry == null) {
            vm.addJournalEntry(title.trim(), content.trim(), moodLevel)
        } else {
            vm.updateJournalEntry(
                id = selectedEntry!!.id,
                title = title.trim(),
                content = content.trim(),
                moodScore = moodLevel
            )
        }

        showEditorScreen = false
    }

    fun delete() {
        if (!vm.isLoggedIn()) {
            showAuthDialog = true
            return
        }
        selectedEntry?.let { vm.deleteJournalEntry(it.id) }
        showDeleteConfirmation = false
        showDetailScreen = false
        showEditorScreen = false
    }

    when {
        showEditorScreen -> {
            JournalEditorScreen(
                padding = padding,
                selectedEntry = selectedEntry,
                title = title,
                content = content,
                moodLevel = moodLevel,
                onBack = { showEditorScreen = false },
                onTitleChange = { title = it },
                onContentChange = { content = it },
                onMoodChange = { moodLevel = it },
                onSave = { save() },
                onDelete = { showDeleteConfirmation = true }
            )
        }

        showDetailScreen && selectedEntry != null -> {
            JournalDetailScreen(
                entry = selectedEntry!!,
                padding = padding,
                onBack = { showDetailScreen = false },
                onEdit = { beginEditSelectedEntry() },
                onDelete = { showDeleteConfirmation = true }
            )
        }

        else -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Journal",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Reflect and grow",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = { openNew() },
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("New Entry")
                    }
                }

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        JournalOverviewStat(
                            modifier = Modifier.weight(1f),
                            title = "Entries",
                            value = entries.size.toString(),
                            supporting = if (entries.size == 1) "saved note" else "saved notes"
                        )

                        JournalOverviewStat(
                            modifier = Modifier.weight(1f),
                            title = "Latest",
                            value = latestEntryDate ?: "—",
                            supporting = if (entries.isEmpty()) "no entries yet" else "most recent"
                        )
                    }
                }

                if (sortedEntries.isEmpty()) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Top
                    ) {
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Start Your Journal",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = if (currentUser == null) {
                                        "Create an account or log in to begin saving your reflections."
                                    } else {
                                        "Capture your thoughts, reflect on your day, and build a clearer picture of your wellbeing."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                Button(
                                    onClick = { openNew() },
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(if (currentUser == null) "Log In to Begin" else "Write First Entry")
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        placeholder = { Text("Search journal entries") },
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        JournalMoodFilterChip(
                            text = "All",
                            selected = selectedMoodFilter == null,
                            onClick = { selectedMoodFilter = null },
                            moodColor = null
                        )

                        journalMoods.forEach { mood ->
                            JournalMoodFilterChip(
                                text = "${mood.emoji} ${mood.label}",
                                selected = selectedMoodFilter == mood.level,
                                onClick = {
                                    selectedMoodFilter =
                                        if (selectedMoodFilter == mood.level) null else mood.level
                                },
                                moodColor = mood.color
                            )
                        }
                    }

                    if (filteredEntries.isEmpty()) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Top
                        ) {
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.elevatedCardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "No matching entries",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Text(
                                        text = "Try a different search or mood filter.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            modifier = Modifier.weight(1f),
                            columns = GridCells.Fixed(1),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(filteredEntries) { entry ->
                                val moodData = journalMoods.firstOrNull { it.level == entry.moodScore }

                                ElevatedCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { openEntry(entry) },
                                    shape = RoundedCornerShape(28.dp),
                                    colors = CardDefaults.elevatedCardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(6.dp)
                                                .height(120.dp)
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(
                                                    moodData?.color?.copy(alpha = 0.9f)
                                                        ?: MaterialTheme.colorScheme.outlineVariant
                                                )
                                        )

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = entry.title,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Text(
                                                text = formatJournalDate(entry.dateKey),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )

                                            Text(
                                                text = entry.content.trim(),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 4,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            if (moodData != null) {
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = moodData.color.copy(alpha = 0.14f)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(
                                                            horizontal = 12.dp,
                                                            vertical = 8.dp
                                                        ),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = moodData.emoji,
                                                            style = MaterialTheme.typography.bodyMedium
                                                        )
                                                        Text(
                                                            text = moodData.label,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.Medium,
                                                            color = moodData.color
                                                        )
                                                    }
                                                }
                                            } else {
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                                ) {
                                                    Text(
                                                        text = "No mood linked",
                                                        modifier = Modifier.padding(
                                                            horizontal = 12.dp,
                                                            vertical = 8.dp
                                                        ),
                                                        style = MaterialTheme.typography.bodyMedium,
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
                }
            }
        }
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text("Delete \"${selectedEntry?.title ?: "this entry"}\"?")
            },
            text = {
                Text("Are you sure you want to delete this entry? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = { delete() }
                ) {
                    Text("Delete", color = Color(0xFFD32F2F))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (showAuthDialog) {
        LoginRequiredDialog(
            onDismiss = { showAuthDialog = false },
            onLogin = {
                showAuthDialog = false
                onLoginRequired()
            },
            onSignup = {
                showAuthDialog = false
                onSignupRequired()
            }
        )
    }
}

@Composable
private fun JournalOverviewStat(
    modifier: Modifier,
    title: String,
    value: String,
    supporting: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = supporting,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun JournalMoodFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    moodColor: Color? = null
) {
    val shape = RoundedCornerShape(18.dp)
    val chipColor = moodColor ?: MaterialTheme.colorScheme.primary

    val backgroundColor = if (selected) {
        chipColor.copy(alpha = 0.20f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 1f)
    }

    val borderColor = if (selected) chipColor else Color.Transparent
    val borderWidth = if (selected) 2.dp else 0.dp

    Row(
        modifier = Modifier
            .clip(shape)
            .background(backgroundColor)
            .border(borderWidth, borderColor, shape)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun JournalDetailScreen(
    entry: Journal,
    padding: PaddingValues,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val moodData = journalMoods.firstOrNull { it.level == entry.moodScore }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = "Journal Entry",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                moodData?.color?.copy(alpha = 0.9f)
                                    ?: MaterialTheme.colorScheme.outlineVariant
                            )
                    )

                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = formatJournalDate(entry.dateKey),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (moodData != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = moodData.color.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = moodData.emoji,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = moodData.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = moodData.color
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        ) {
                            Text(
                                text = "No mood linked",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = entry.content.trim(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Edit Entry")
                }

                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .weight(0.5f)
                        .height(50.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFD32F2F)
                    ),
                    border = BorderStroke(1.5.dp, Color(0xFFD32F2F))
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = Color(0xFFD32F2F)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Delete")
                }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

@Composable
private fun JournalEditorScreen(
    padding: PaddingValues,
    selectedEntry: Journal?,
    title: String,
    content: String,
    moodLevel: Int?,
    onBack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onMoodChange: (Int) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    val wordCount = content
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .size

    var showDiscardDialog by remember { mutableStateOf(false) }

    val initialTitle = selectedEntry?.title ?: ""
    val initialContent = selectedEntry?.content ?: ""
    val initialMood = selectedEntry?.moodScore

    val hasUnsavedChanges =
        title != initialTitle ||
                content != initialContent ||
                moodLevel != initialMood

    BackHandler {
        if (hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (hasUnsavedChanges) {
                        showDiscardDialog = true
                    } else {
                        onBack()
                    }
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = if (selectedEntry != null) "Edit Entry" else "New Entry",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ElevatedCard(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = onTitleChange,
                        shape = RoundedCornerShape(18.dp),
                        label = { Text("Title") },
                        placeholder = { Text("Give your entry a title...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = content,
                        onValueChange = onContentChange,
                        shape = RoundedCornerShape(18.dp),
                        label = { Text("Reflection") },
                        placeholder = { Text("What's on your mind?") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        maxLines = 15
                    )

                    Text(
                        text = "$wordCount words",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            ElevatedCard(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "How are you feeling?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        journalMoods.forEach { mood ->
                            val selected = moodLevel == mood.level

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) mood.color.copy(alpha = 0.18f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    )
                                    .border(
                                        width = if (selected) 2.dp else 0.dp,
                                        color = if (selected) mood.color else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { onMoodChange(mood.level) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mood.emoji,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 35.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onSave,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                enabled = title.isNotBlank() && content.isNotBlank(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(if (selectedEntry != null) "Save Changes" else "Save Entry")
            }

            if (selectedEntry != null) {
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .weight(0.5f)
                        .height(50.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFD32F2F)
                    ),
                    border = BorderStroke(1.5.dp, Color(0xFFD32F2F))
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = Color(0xFFD32F2F)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Delete")
                }
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = {
                Text(
                    if (selectedEntry != null) "Discard changes?"
                    else "Leave without saving?"
                )
            },
            text = {
                Text(
                    if (selectedEntry != null) {
                        "You have unsaved changes."
                    } else {
                        "Your new entry isn’t saved yet."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(
                        if (selectedEntry != null) "Continue editing"
                        else "Continue writing"
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    }
                ) {
                    Text(
                        if (selectedEntry != null) "Discard"
                        else "Leave",
                        color = Color(0xFFD32F2F)
                    )
                }
            }
        )
    }
}

private fun formatJournalDate(dateKey: String): String {
    return try {
        val input = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
        val output = SimpleDateFormat("MMMM d, yyyy", Locale.UK)
        val date = input.parse(dateKey) ?: return dateKey
        output.format(date)
    } catch (_: Exception) {
        dateKey
    }
}