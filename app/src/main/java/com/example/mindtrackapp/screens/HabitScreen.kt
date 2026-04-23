package com.example.mindtrackapp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mindtrackapp.model.Habit
import com.example.mindtrackapp.viewmodel.MindTrackViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HabitScreen(
    vm: MindTrackViewModel,
    padding: PaddingValues,
    onLoginRequired: () -> Unit,
    onSignupRequired: () -> Unit
) {
    val habits by vm.habits.collectAsState()

    val orderedHabits = remember(habits) { habits.sortedBy { it.id } }

    val accent = Color(0xFF19C5B5)
    val cardBg = Color(0xFFF5F0FF)
    val progressCard = Color(0xFFEFFBFA)
    val todayKey = vm.todayKey()
    val completedToday = orderedHabits.count { it.isCompletedOn(todayKey) }

    var showAddDialog by remember { mutableStateOf(false) }
    var newHabitName by remember { mutableStateOf("") }
    var newHabitEmoji by remember { mutableStateOf("") }
    var showAuthDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedHabit by remember { mutableStateOf<Habit?>(null) }
    var editedName by remember { mutableStateOf("") }

    fun openEdit(habit: Habit) {
        if (!vm.isLoggedIn()) {
            showAuthDialog = true
            return
        }
        selectedHabit = habit
        editedName = habit.name
        showEditDialog = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                "Your Habits",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Build consistency, one day at a time",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(22.dp),
                color = progressCard,
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(accent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrackChanges,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "$completedToday/${orderedHabits.size}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Today's progress",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (!vm.isLoggedIn()) {
                        showAuthDialog = true
                    } else {
                        showAddDialog = true
                    }
                },
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add habit")
                Spacer(modifier = Modifier.width(8.dp))
                Text("New Habit")
            }
        }

        if (orderedHabits.isEmpty()) {
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(cardBg)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("No habits yet", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Tap New Habit to add your first habit.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(orderedHabits, key = { it.id }) { habit ->
                    HabitCard(
                        habit = habit,
                        todayKey = todayKey,
                        accent = accent,
                        cardBg = cardBg,
                        onEdit = { openEdit(habit) },
                        onToggleDay = { dateKey ->
                            if (vm.isLoggedIn()) {
                                vm.toggleHabitCompletion(habit.id, dateKey)
                            } else {
                                showAuthDialog = true
                            }
                        },
                        onDelete = {
                            if (vm.isLoggedIn()) {
                                vm.deleteHabit(habit.id)
                            } else {
                                showAuthDialog = true
                            }
                        }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Add Habit") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newHabitName,
                        shape = RoundedCornerShape(18.dp),
                        onValueChange = { newHabitName = it },
                        label = { Text("Habit name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val name = newHabitName.trim()
                        if (name.isNotEmpty()) {
                            vm.addHabit(name, 3)
                            newHabitName = ""
                            newHabitEmoji = ""
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showEditDialog && selectedHabit != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Edit Habit") },
            text = {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    label = { Text("Habit name") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newName = editedName.trim()
                        if (newName.isNotEmpty()) {
                            vm.updateHabitName(selectedHabit!!.id, newName)
                            showEditDialog = false
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(20.dp)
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
private fun HabitCard(
    habit: Habit,
    todayKey: String,
    accent: Color,
    cardBg: Color,
    onToggleDay: (String) -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val week = remember(todayKey) { weekKeysMonToSun(todayKey) }

    var selectedKey by rememberSaveable(habit.id) { mutableStateOf(todayKey) }

    val streakAnchorKey = remember(habit, todayKey) {
        if (habit.isCompletedOn(todayKey)) {
            todayKey
        } else {
            shiftDateKeyByDays(todayKey, -1)
        }
    }

    val currentStreak = remember(habit, streakAnchorKey) {
        streakEndingAt(habit, streakAnchorKey)
    }

    val bestStreak = remember(habit, todayKey) { bestStreakLastNDays(habit, todayKey, 120) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = habit.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFF1E7)
                        ) {
                            Text(
                                text = "🔥 $currentStreak day streak",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFFF7700),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Text(
                            text = "Best: $bestStreak ${if (bestStreak == 1) "day" else "days"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = { showDeleteConfirmation = true }) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete",
                        tint = Color(0xFFD32F2F)
                    )
                }

                if (showDeleteConfirmation) {
                    AlertDialog(
                        onDismissRequest = { showDeleteConfirmation = false },
                        containerColor = MaterialTheme.colorScheme.surface,
                        title = { Text("Delete \"${habit.name}\" habit?") },
                        text = { Text("Are you sure you want to delete this habit? This action cannot be undone.") },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    onDelete()
                                    showDeleteConfirmation = false
                                }
                            ) {
                                Text("Delete", color = Color(0xFFD32F2F))
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeleteConfirmation = false }) {
                                Text("Cancel")
                            }
                        },
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    week.forEach { item ->
                        DayBubble(
                            dayLabel = item.label,
                            isDone = habit.isCompletedOn(item.key),
                            isToday = item.key == todayKey,
                            isSelected = item.key == selectedKey,
                            isClickable = item.key == todayKey,
                            onClick = {
                                if (item.key == todayKey) {
                                    selectedKey = item.key
                                    onToggleDay(item.key)
                                }
                            },
                            accent = accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayBubble(
    dayLabel: String,
    isDone: Boolean,
    isToday: Boolean,
    isSelected: Boolean,
    isClickable: Boolean,
    onClick: () -> Unit,
    accent: Color
) {
    val todayBg = Color(0xFFFFD39A)
    val todayBorder = Color(0xFFF4B26A)
    val doneBg = Color(0xFFE7F6FF)
    val doneCircle = Color(0xFF66BB6A)
    val selectedOutline = Color(0xFF111111)
    val tileShape = RoundedCornerShape(12.dp)

    val tileModifier = when {
        isToday -> Modifier
            .clip(tileShape)
            .background(todayBg)
            .border(1.dp, todayBorder, tileShape)
            .padding(horizontal = 5.dp, vertical = 8.dp)

        isDone -> Modifier
            .clip(tileShape)
            .background(doneBg)
            .padding(horizontal = 5.dp, vertical = 8.dp)

        else -> Modifier
            .padding(horizontal = 5.dp, vertical = 8.dp)
    }

    Column(
        modifier = Modifier
            .width(42.dp)
            .clickable(enabled = isClickable) { onClick() }
            .then(tileModifier),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = dayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = when {
                isToday || isClickable -> MaterialTheme.colorScheme.onSurfaceVariant
                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
            },
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(6.dp))

        if (isDone) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(doneCircle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Done",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (isToday) 2.dp else 1.dp,
                        color = when {
                            isToday -> accent
                            isSelected && isClickable -> selectedOutline
                            isClickable -> MaterialTheme.colorScheme.outlineVariant
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        },
                        shape = CircleShape
                    )
            )
        }
    }
}

private data class WeekDayKey(val label: String, val key: String)

private fun weekKeysMonToSun(todayKey: String): List<WeekDayKey> {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
    val cal = Calendar.getInstance()
    val date = sdf.parse(todayKey) ?: return emptyList()
    cal.time = date

    val deltaToMonday = when (val dow = cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SUNDAY -> 6
        else -> dow - Calendar.MONDAY
    }
    cal.add(Calendar.DAY_OF_YEAR, -deltaToMonday)

    val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    return labels.map { label ->
        val key = sdf.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 1)
        WeekDayKey(label, key)
    }
}

private fun shiftDateKeyByDays(dateKey: String, days: Int): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
    val cal = Calendar.getInstance()
    val date = sdf.parse(dateKey) ?: return dateKey
    cal.time = date
    cal.add(Calendar.DAY_OF_YEAR, days)
    return sdf.format(cal.time)
}

private fun streakEndingAt(habit: Habit, endKey: String): Int {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
    val cal = Calendar.getInstance()

    return try {
        val end = sdf.parse(endKey) ?: return 0
        cal.time = end

        var streak = 0
        repeat(365) {
            val key = sdf.format(cal.time)
            if (habit.isCompletedOn(key)) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                return streak
            }
        }
        streak
    } catch (_: Exception) {
        0
    }
}

private fun bestStreakLastNDays(habit: Habit, todayKey: String, days: Int): Int {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
    val cal = Calendar.getInstance()

    return try {
        val end = sdf.parse(todayKey) ?: return 0
        cal.time = end

        val keys = ArrayList<String>(days)
        cal.add(Calendar.DAY_OF_YEAR, -(days - 1))
        repeat(days) {
            keys.add(sdf.format(cal.time))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }

        var best = 0
        var current = 0
        for (k in keys) {
            if (habit.isCompletedOn(k)) {
                current++
                if (current > best) best = current
            } else {
                current = 0
            }
        }
        best
    } catch (_: Exception) {
        0
    }
}