package com.example.mindtrackapp.screens

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.mindtrackapp.ui.theme.AnxietyColor
import com.example.mindtrackapp.ui.theme.EnergyColor
import com.example.mindtrackapp.ui.theme.SleepColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mindtrackapp.viewmodel.MindTrackViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class MoodOption(
    val score: Int,
    val emoji: String,
    val label: String
)

@Composable
fun MoodScreen(
    vm: MindTrackViewModel,
    padding: PaddingValues,
    onLoginRequired: () -> Unit,
    onSignupRequired: () -> Unit
) {
    val moodHistory by vm.moodHistory.collectAsState(initial = emptyList())
    val context = LocalContext.current

    val options = remember {
        listOf(
            MoodOption(1, "😢", "Terrible"),
            MoodOption(2, "😔", "Poor"),
            MoodOption(3, "😐", "Okay"),
            MoodOption(4, "😊", "Good"),
            MoodOption(5, "😁", "Excellent")
        )
    }

    val todayKey = vm.todayKey()
    var selectedDateKey by remember { mutableStateOf(todayKey) }
    val selectedMood = moodHistory.firstOrNull { it.dateKey == selectedDateKey }

    var selectedScore by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf("") }

    var energyLevel by remember(selectedMood, selectedDateKey) {
        mutableIntStateOf(selectedMood?.energyLevel ?: 3)
    }
    var sleepHours by remember(selectedMood, selectedDateKey) {
        mutableIntStateOf(selectedMood?.sleepHours ?: 8)
    }
    var anxietyLevel by remember(selectedMood, selectedDateKey) {
        mutableIntStateOf(selectedMood?.anxietyLevel ?: 3)
    }

    var selectedActivities by remember { mutableStateOf(setOf<String>()) }
    var showAuthDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(selectedDateKey, selectedMood) {
        selectedScore = selectedMood?.score ?: 0
        note = selectedMood?.note ?: ""
        energyLevel = selectedMood?.energyLevel ?: 3
        sleepHours = selectedMood?.sleepHours ?: 8
        anxietyLevel = selectedMood?.anxietyLevel ?: 3
        selectedActivities = selectedMood?.activities?.toSet() ?: emptySet()
    }

    fun openDatePicker() {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
        val parsedDate = inputFormat.parse(selectedDateKey)
        val calendar = Calendar.getInstance()

        if (parsedDate != null) {
            calendar.time = parsedDate
        }

        val datePickerDialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val pickedCalendar = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }
                selectedDateKey = inputFormat.format(pickedCalendar.time)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()

        datePickerDialog.show()
    }

    LaunchedEffect(showDatePicker) {
        if (showDatePicker) {
            openDatePicker()
            showDatePicker = false
        }
    }

    val recentEntries = remember(moodHistory) {
        moodHistory.sortedByDescending { it.dateKey }.take(5)
    }

    val selectedMoodDisplay = selectedMood?.let { saved ->
        options.firstOrNull { it.score == saved.score }
    }

    val isToday = selectedDateKey == todayKey
    val selectedDateLabel = formatLongDate(selectedDateKey)

    val activityTags = listOf(
        "😴 Sleep",
        "💪 Exercise",
        "💼 Work",
        "👥 Social",
        "🌿 Nature",
        "🍎 Food",
        "📚 Reading",
        "🧘 Meditation",
        "🎨 Creative",
        "👨‍👩‍👧 Family",
        "😰 Stress",
        "🙏 Grateful",
        "😫 Tired"
    )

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
                    "Log Mood",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "How are you feeling?",
                    style = MaterialTheme.typography.bodyLarge,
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            selectedDateKey = shiftDateKey(selectedDateKey, -1)
                        }
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Previous day")
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { showDatePicker = true }
                    ) {
                        Text(
                            text = if (isToday) "Today" else formatMoodHeaderDate(selectedDateKey),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (isToday) {
                            Text(
                                text = selectedDateLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            selectedDateKey = shiftDateKey(selectedDateKey, 1)
                        },
                        enabled = !isToday
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Next day")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    options.forEach { opt ->
                        MoodTile(
                            modifier = Modifier.weight(1f),
                            option = opt,
                            selected = (selectedScore == opt.score),
                            onSelect = { selectedScore = opt.score }
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedVisibility(
                visible = selectedScore != 0,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ElevatedCard(
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Text(
                                "Details",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )

                            SliderRow(
                                icon = "⚡",
                                label = "Energy Level",
                                value = energyLevel,
                                valueText = energyLevel.toString(),
                                range = 1..5,
                                sliderColor = EnergyColor,
                                onValueChange = { energyLevel = it }
                            )

                            SliderRow(
                                icon = "🌙",
                                label = "Sleep",
                                value = sleepHours,
                                valueText = "${sleepHours}h",
                                range = 0..12,
                                sliderColor = SleepColor,
                                onValueChange = { sleepHours = it }
                            )

                            SliderRow(
                                icon = "💭",
                                label = "Anxiety",
                                value = anxietyLevel,
                                valueText = anxietyLevel.toString(),
                                range = 1..5,
                                sliderColor = AnxietyColor,
                                onValueChange = { anxietyLevel = it }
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
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                "What influenced your mood?",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )

                            ActivityFlowRow(
                                tags = activityTags,
                                selectedTags = selectedActivities,
                                onToggleTag = { tag ->
                                    selectedActivities =
                                        if (selectedActivities.contains(tag)) {
                                            selectedActivities - tag
                                        } else {
                                            selectedActivities + tag
                                        }
                                }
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
                                "Any thoughts to add?",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )

                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it },
                                label = { Text("Optional note") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp),
                                maxLines = 5,
                                shape = RoundedCornerShape(18.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (!vm.isLoggedIn()) {
                                showAuthDialog = true
                            } else {
                                vm.saveMoodDetailsForDate(
                                    dateKey = selectedDateKey,
                                    score = selectedScore,
                                    note = note,
                                    energyLevel = energyLevel,
                                    sleepHours = sleepHours,
                                    anxietyLevel = anxietyLevel,
                                    activities = selectedActivities.toList()
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (selectedMood != null) "Update Entry" else "Save Entry")
                    }
                }
            }

            if (selectedMood != null) {
                ElevatedCard(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Saved Entry",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = if (selectedMoodDisplay != null) {
                                "Mood: ${selectedMoodDisplay.label} ${selectedMoodDisplay.emoji}"
                            } else {
                                "Mood saved"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = "Energy: ${selectedMood.energyLevel}  •  Sleep: ${selectedMood.sleepHours}h  •  Anxiety: ${selectedMood.anxietyLevel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (selectedMood.activities.isNotEmpty()) {
                            Text(
                                text = "Activities: ${selectedMood.activities.joinToString()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "Note: ${selectedMood.note?.takeIf { it.isNotBlank() } ?: "—"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (recentEntries.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Recent Entries", style = MaterialTheme.typography.titleMedium)

                    recentEntries.forEach { entry ->
                        val moodData = options.firstOrNull { it.score == entry.score }

                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedDateKey = entry.dateKey
                                },
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            moodTileColor(entry.score).copy(alpha = 0.16f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = moodData?.emoji ?: "•",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = moodData?.label ?: "Mood",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = formatShortDate(entry.dateKey),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (!entry.note.isNullOrBlank()) {
                                    Text(
                                        text = entry.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 120.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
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
private fun MoodTile(
    modifier: Modifier,
    option: MoodOption,
    selected: Boolean,
    onSelect: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val moodColor = moodTileColor(option.score)

    val bg = if (selected) {
        moodColor.copy(alpha = 0.16f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }

    val borderColor = if (selected) moodColor else Color.Transparent
    val borderWidth = if (selected) 2.dp else 0.dp

    Column(
        modifier = modifier
            .height(102.dp)
            .clip(shape)
            .background(bg)
            .border(borderWidth, borderColor, shape)
            .clickable { onSelect() }
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            option.emoji,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = option.label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
private fun SliderRow(
    icon: String,
    label: String,
    value: Int,
    valueText: String,
    range: IntRange,
    sliderColor: Color,
    onValueChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = icon, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium,
                color = sliderColor
            )
        }

        Slider(
            modifier = Modifier.height(32.dp),
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = 0,
            colors = SliderDefaults.colors(
                thumbColor = sliderColor,
                activeTrackColor = sliderColor,
                inactiveTrackColor = sliderColor.copy(alpha = 0.25f)
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActivityFlowRow(
    tags: List<String>,
    selectedTags: Set<String>,
    onToggleTag: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        maxItemsInEachRow = 3
    ) {
        tags.forEach { tag ->
            FilterChip(
                selected = selectedTags.contains(tag),
                onClick = { onToggleTag(tag) },
                label = {
                    Text(
                        text = tag,
                        textAlign = TextAlign.Center
                    )
                }
            )
        }
    }
}

private fun moodTileColor(score: Int): Color = when (score) {
    1 -> Color(0xFFE53935)
    2 -> Color(0xFFFB8C00)
    3 -> Color(0xFFFDD835)
    4 -> Color(0xFF9CCC65)
    5 -> Color(0xFF2E7D32)
    else -> Color(0xFF19C5B5)
}

private fun shiftDateKey(dateKey: String, days: Int): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
    val cal = Calendar.getInstance()
    val parsed = sdf.parse(dateKey) ?: return dateKey
    cal.time = parsed
    cal.add(Calendar.DAY_OF_YEAR, days)
    return sdf.format(cal.time)
}

private fun formatLongDate(dateKey: String): String {
    return try {
        val input = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
        val date = input.parse(dateKey) ?: return dateKey

        val calendar = Calendar.getInstance().apply { time = date }
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val suffix = when {
            day in 11..13 -> "th"
            day % 10 == 1 -> "st"
            day % 10 == 2 -> "nd"
            day % 10 == 3 -> "rd"
            else -> "th"
        }

        val dayName = SimpleDateFormat("EEEE", Locale.UK).format(date)
        val monthYear = SimpleDateFormat("MMMM yyyy", Locale.UK).format(date)

        "$dayName $day$suffix $monthYear"
    } catch (_: Exception) {
        dateKey
    }
}

private fun formatShortDate(dateKey: String): String {
    return try {
        val input = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
        val date = input.parse(dateKey) ?: return dateKey

        val calendar = Calendar.getInstance().apply { time = date }
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val suffix = when {
            day in 11..13 -> "th"
            day % 10 == 1 -> "st"
            day % 10 == 2 -> "nd"
            day % 10 == 3 -> "rd"
            else -> "th"
        }

        val dayName = SimpleDateFormat("EEEE", Locale.UK).format(date)
        val month = SimpleDateFormat("MMMM", Locale.UK).format(date)

        "$dayName $day$suffix $month"
    } catch (_: Exception) {
        dateKey
    }
}

private fun formatMoodHeaderDate(dateKey: String): String {
    return try {
        val input = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
        val date = input.parse(dateKey) ?: return dateKey

        val calendar = Calendar.getInstance().apply { time = date }
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val suffix = when {
            day in 11..13 -> "th"
            day % 10 == 1 -> "st"
            day % 10 == 2 -> "nd"
            day % 10 == 3 -> "rd"
            else -> "th"
        }

        val dayName = SimpleDateFormat("EEEE", Locale.UK).format(date)
        val monthYear = SimpleDateFormat("MMMM yyyy", Locale.UK).format(date)

        "$dayName $day$suffix $monthYear"
    } catch (_: Exception) {
        dateKey
    }
}
