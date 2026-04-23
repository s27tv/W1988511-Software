package com.example.mindtrackapp.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mindtrackapp.model.Habit
import com.example.mindtrackapp.model.Mood
import com.example.mindtrackapp.model.User
import com.example.mindtrackapp.viewmodel.MindTrackViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private fun moodLabelAndEmoji(score: Int): Pair<String, String> = when (score) {
    1 -> "Terrible" to "😢"
    2 -> "Poor" to "😔"
    3 -> "Okay" to "😐"
    4 -> "Good" to "😊"
    5 -> "Excellent" to "😁"
    else -> "" to ""
}

@Composable
fun HomeScreen(
    vm: MindTrackViewModel,
    padding: PaddingValues,
    onGoToMood: () -> Unit,
    onGoToHabits: () -> Unit,
    onGoToInsights: () -> Unit,
    showWelcome: Boolean = false
) {
    val habits by vm.habits.collectAsState(initial = emptyList())
    val moodHistory by vm.moodHistory.collectAsState(initial = emptyList())
    val journalEntries by vm.journalEntries.collectAsState(initial = emptyList())
    val currentUser by vm.currentUser.collectAsState()
    val showHomeWelcome by vm.showHomeWelcome.collectAsState()
    val isAuthReady by vm.isAuthReady.collectAsState()

    val today = vm.todayKey()
    val completedToday = habits.count { it.isCompletedOn(today) }
    val remainingToday = (habits.size - completedToday).coerceAtLeast(0)

    val todayMood = remember(moodHistory, today) {
        moodHistory.firstOrNull { it.dateKey == today }
    }

    val firstName = remember(currentUser) { firstNameOf(currentUser) }
    val moodStreak = remember(moodHistory, today) { moodLoggingStreak(moodHistory, today) }
    val progressPercent = if (habits.isEmpty()) 0 else (completedToday * 100 / habits.size)

    val homeInsight = remember(habits, moodHistory, journalEntries, todayMood, completedToday, today) {
        generateHomeInsight(
            habits = habits,
            moodHistory = moodHistory,
            journalCount = journalEntries.size,
            todayMood = todayMood,
            completedToday = completedToday,
            todayKey = today
        )
    }

    val previewHabits = remember(habits) {
        habits.sortedBy { it.id }.take(4)
    }
    val snackHost = remember { SnackbarHostState() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = greetingTitle(firstName, showHomeWelcome),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = formatHomeDate(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HomeCheckInCard(
                    todayMood = todayMood,
                    onGoToMood = onGoToMood
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CompactHomeStatCard(
                        modifier = Modifier.weight(1f),
                        title = "Mood",
                        value = moodStreak.toString(),
                        supporting = "streak days",
                        icon = Icons.Default.Favorite,
                        containerColor = Color(0xFFFAECDE)
                    )

                    val isDone = remainingToday == 0

                    val isGuest = isAuthReady && currentUser == null
                    val hasNoHabits = isAuthReady && habits.isEmpty()

                    if (isAuthReady) {
                        CompactHomeStatCard(
                            modifier = Modifier.weight(1f),
                            title = when {
                                isGuest || hasNoHabits -> "No habits yet"
                                isDone -> "All habits\ncompleted today"
                                remainingToday == 1 -> "Habit"
                                else -> "Habits"
                            },
                            value = when {
                                isGuest || hasNoHabits -> "—"
                                isDone -> "✓"
                                else -> remainingToday.toString()
                            },
                            supporting = when {
                                isGuest -> "Sign in to track"
                                hasNoHabits -> "Add your first habit"
                                isDone -> ""
                                else -> "remaining today"
                            },
                            icon = Icons.Default.TrackChanges,
                            containerColor = Color(0xFFE4F8EA)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CompactHomeStatCard(
                        modifier = Modifier.weight(1f),
                        title = "Progress",
                        value = "$progressPercent%",
                        supporting = "$completedToday/${habits.size} done",
                        icon = Icons.AutoMirrored.Filled.ShowChart,
                        containerColor = Color(0xFFFDE2E2)
                    )

                    CompactHomeStatCard(
                        modifier = Modifier.weight(1f),
                        title = "Journal",
                        value = journalEntries.size.toString(),
                        supporting = "total entries",
                        icon = Icons.Default.Book,
                        containerColor = Color(0xFFDAFFF9)
                    )
                }

                if (previewHabits.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Today’s habits",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )

                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onGoToHabits() },
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                previewHabits.forEach { habit ->
                                    HabitRowItem(
                                        habit = habit,
                                        todayKey = today,
                                        onClick = onGoToHabits
                                    )
                                }
                            }
                        }
                    }
                }

                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onGoToInsights() },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = Color(0xFFF7FAFD)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFE5F3FF)
                        ) {
                            Box(
                                modifier = Modifier.padding(14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFF1593E6)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Insight",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1593E6)
                            )

                            Text(
                                text = homeInsight,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        SnackbarHost(
            hostState = snackHost,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}

@Composable
private fun HomeCheckInCard(
    todayMood: Mood?,
    onGoToMood: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Today’s check-in",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            AnimatedContent(
                targetState = todayMood,
                transitionSpec = {
                    (
                            fadeIn(
                                animationSpec = tween(250, easing = LinearOutSlowInEasing)
                            ) + scaleIn(
                                initialScale = 0.96f,
                                animationSpec = tween(250, easing = LinearOutSlowInEasing)
                            )
                            ).togetherWith(
                            fadeOut(
                                animationSpec = tween(180)
                            ) + scaleOut(
                                targetScale = 0.98f,
                                animationSpec = tween(180)
                            )
                        )
                },
                label = "home_checkin_content"
            ) { mood ->
                if (mood == null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Take a moment to log how you're feeling today.",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Check in to stay consistent and unlock better insights.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = onGoToMood,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Log today’s mood")
                        }
                    }
                } else {
                    val (label, emoji) = moodLabelAndEmoji(mood.score)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "$emoji  $label",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = mood.note?.takeIf { it.isNotBlank() }
                                ?: "You’ve already checked in for today.",
                            style = MaterialTheme.typography.bodyLarge,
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

@Composable
private fun CompactHomeStatCard(
    modifier: Modifier,
    title: String,
    value: String,
    supporting: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color
) {
    Surface(
        modifier = modifier.height(130.dp),
        shape = RoundedCornerShape(24.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Clip
                )

                if (supporting.isNotBlank()) {
                    Text(
                        text = supporting,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitRowItem(
    habit: Habit,
    todayKey: String,
    onClick: () -> Unit
) {
    val completed = habit.isCompletedOn(todayKey)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = habitEmojiForName(habit.name),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = habit.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = if (completed) "Completed today" else "Not completed yet",
                style = MaterialTheme.typography.bodyMedium,
                color = if (completed) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun greetingTitle(
    firstName: String?,
    showHomeWelcome: Boolean
): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    val greeting = when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }

    return when {
        showHomeWelcome -> "Welcome to MindTrack"
        firstName.isNullOrBlank() -> "Welcome back"
        else -> "$greeting, $firstName"
    }
}

private fun firstNameOf(user: User?): String? {
    return user?.fullName
        ?.trim()
        ?.split(" ")
        ?.firstOrNull()
        ?.takeIf { it.isNotBlank() }
}

private fun formatHomeDate(): String {
    return try {
        val date = Calendar.getInstance().time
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
        SimpleDateFormat("EEEE d MMMM yyyy", Locale.UK).format(Calendar.getInstance().time)
    }
}

private fun moodLoggingStreak(moods: List<Mood>, todayKey: String): Int {
    if (moods.isEmpty()) return 0

    val moodKeys = moods.map { it.dateKey }.toSet()
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
    val cal = Calendar.getInstance()

    return try {
        val start = sdf.parse(todayKey) ?: return 0
        cal.time = start

        var streak = 0
        repeat(365) {
            val key = sdf.format(cal.time)
            if (key in moodKeys) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                return if (streak == 0) {
                    cal.add(Calendar.DAY_OF_YEAR, -1)
                    var backfill = 0
                    repeat(365) {
                        val backKey = sdf.format(cal.time)
                        if (backKey in moodKeys) {
                            backfill++
                            cal.add(Calendar.DAY_OF_YEAR, -1)
                        } else return backfill
                    }
                    backfill
                } else {
                    streak
                }
            }
        }
        streak
    } catch (_: Exception) {
        0
    }
}

private fun generateHomeInsight(
    habits: List<Habit>,
    moodHistory: List<Mood>,
    journalCount: Int,
    todayMood: Mood?,
    completedToday: Int,
    todayKey: String
): String {
    if (todayMood == null) {
        return "You have not checked in today yet. Logging your mood can help reveal patterns across your habits and journal entries."
    }

    if (todayMood.score <= 2 && completedToday == 0) {
        return "Today looks like a lower-energy day. Try completing one small habit first to build momentum."
    }

    if (todayMood.score >= 4 && completedToday > 0) {
        return "You’re showing good momentum today. Keeping one or two habits consistent could strengthen that further."
    }

    val recentMoodAverage = moodHistory
        .takeLast(7)
        .map { it.score }
        .takeIf { it.isNotEmpty() }
        ?.average()

    if (recentMoodAverage != null && recentMoodAverage >= 4.0) {
        return "Your recent mood trend has been strong. Keep supporting it with consistent habits and reflection."
    }

    if (habits.isNotEmpty() && completedToday < habits.size / 2) {
        return "You still have room to build today’s progress. Finishing one more habit could lift the day."
    }

    if (journalCount > 0) {
        return "You’re consistently reflecting on your wellbeing. Pairing your journal with daily mood logging will strengthen your insights."
    }

    return "Small daily actions add up. Keep checking in, completing habits, and reflecting on your progress."
}

private fun habitEmojiForName(name: String): String {
    val lower = name.lowercase(Locale.UK)
    return when {
        "meditation" in lower -> "🧘"
        "exercise" in lower || "workout" in lower || "gym" in lower || "run" in lower -> "🏃"
        "read" in lower || "book" in lower -> "📚"
        "water" in lower || "hydration" in lower || "drink" in lower -> "💧"
        "journal" in lower || "write" in lower -> "✍️"
        "sleep" in lower -> "😴"
        "walk" in lower -> "🚶"
        "study" in lower -> "📝"
        "food" in lower || "eat" in lower -> "🍎"
        else -> "✨"
    }
}