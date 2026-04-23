package com.example.mindtrackapp.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mindtrackapp.model.Habit
import com.example.mindtrackapp.model.Mood
import com.example.mindtrackapp.viewmodel.MindTrackViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


private enum class InsightsPeriod { WEEK, MONTH }

private data class DailyMoodPoint(
    val label: String,
    val dateKey: String,
    val score: Int?
)

private data class DailyHabitPoint(
    val label: String,
    val dateKey: String,
    val completed: Int,
    val total: Int,
    val percentage: Int
)

@Composable
fun InsightsScreen(vm: MindTrackViewModel, padding: PaddingValues) {
    val habits by vm.habits.collectAsState()
    val moodHistory by vm.moodHistory.collectAsState(initial = emptyList())
    val currentUser by vm.currentUser.collectAsState()
    val isGuest = currentUser == null

    var period by remember { mutableStateOf(InsightsPeriod.WEEK) }

    val todayKey = vm.todayKey()
    val dayKeys = remember(period, todayKey) { buildPeriodKeys(todayKey, period) }

    val moodChartData = remember(dayKeys, moodHistory) {
        buildMoodChartData(dayKeys, moodHistory, period)
    }

    val habitChartData = remember(dayKeys, habits, period) {
        buildHabitCompletionData(dayKeys, habits, period)
    }

    val periodMoods = remember(dayKeys, moodHistory) {
        moodHistory.filter { mood -> dayKeys.any { it == mood.dateKey } }
    }

    val avgMood = remember(periodMoods) {
        if (periodMoods.isEmpty()) null else periodMoods.map { it.score }.average()
    }

    val avgHabitCompletion = remember(habitChartData) {
        if (habitChartData.isEmpty()) 0 else habitChartData.map { it.percentage }.average().toInt()
    }

    val avgEnergy = remember(periodMoods) {
        if (periodMoods.isEmpty()) null else periodMoods.map { it.energyLevel }.average()
    }

    val avgSleep = remember(periodMoods) {
        if (periodMoods.isEmpty()) null else periodMoods.map { it.sleepHours }.average()
    }

    val avgAnxiety = remember(periodMoods) {
        if (periodMoods.isEmpty()) null else periodMoods.map { it.anxietyLevel }.average()
    }

    val moodTrend = remember(periodMoods) { calculateMoodTrend(periodMoods) }
    val streakDays = remember(habits, todayKey) { streakDaysAnyHabit(habits, todayKey) }

    val topActivities = remember(periodMoods) { calculateTopActivities(periodMoods) }

    val insights = remember(habits, moodHistory, periodMoods, habitChartData, todayKey) {
        generateInsights(
            habits = habits,
            moods = moodHistory,
            periodMoods = periodMoods,
            habitChartData = habitChartData,
            todayKey = todayKey
        )
    }

    val predictiveInsights = remember(habits, moodHistory, periodMoods, habitChartData, todayKey) {
        generatePredictiveInsights(
            habits = habits,
            moods = moodHistory,
            periodMoods = periodMoods,
            habitChartData = habitChartData,
            todayKey = todayKey
        )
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Insights",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Understand your patterns and predict your progress",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SingleChoiceSegmentedButtonRow {
                SegmentedButton(
                    selected = period == InsightsPeriod.WEEK,
                    onClick = { period = InsightsPeriod.WEEK },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text("Week")
                }
                SegmentedButton(
                    selected = period == InsightsPeriod.MONTH,
                    onClick = { period = InsightsPeriod.MONTH },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text("Month")
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InsightStatCard(
                    modifier = Modifier.weight(1f),
                    title = "Average Mood",
                    value = avgMood?.let { String.format(Locale.UK, "%.1f", it) } ?: "—",
                    subtitle = "${periodMoods.size} entries",
                    containerColor = Color(0xFFFAECDE)
                )

                InsightTrendCard(
                    modifier = Modifier.weight(1f),
                    title = "Mood Trend",
                    trend = moodTrend
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InsightStatCard(
                    modifier = Modifier.weight(1f),
                    title = "Habit Completion",
                    value = "$avgHabitCompletion%",
                    subtitle = "Average",
                    containerColor = Color(0xFFE4F8EA)
                )

                InsightStatCard(
                    modifier = Modifier.weight(1f),
                    title = "Top Habit Streak",
                    value = if (habits.isEmpty()) "—" else "$streakDays",
                    subtitle = if (habits.isEmpty()) "No habits yet" else "Current best",
                    containerColor = Color(0xFFE4F8EA)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InsightStatCard(
                    modifier = Modifier.weight(1f),
                    title = "Average Energy",
                    value = avgEnergy?.let { String.format(Locale.UK, "%.1f/5", it) } ?: "—",
                    subtitle = "Recent period",
                    containerColor = Color(0xFFFFFAD6)
                )

                InsightStatCard(
                    modifier = Modifier.weight(1f),
                    title = "Average Sleep",
                    value = avgSleep?.let { String.format(Locale.UK, "%.1fh", it) } ?: "—",
                    subtitle = "Per night",
                    containerColor = Color(0xFFEAF0F8)
                )
            }

            InsightSectionCard(title = "Mood Over Time") {
                if (period == InsightsPeriod.MONTH && !isGuest && moodChartData.any { it.score != null }) {
                    SwipeHint()
                }

                if (moodChartData.all { it.score == null }) {
                    EmptyInsightText("No mood entries in this period yet.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ChartSurface {
                            MoodLineChart(moodChartData, period)
                        }
                        MoodLegendRow()
                    }
                }
            }

            InsightSectionCard(title = "Habit Completion") {
                if (period == InsightsPeriod.MONTH && !isGuest && habits.isNotEmpty()) {
                    SwipeHint()
                }

                if (habits.isEmpty()) {
                    EmptyInsightText("Add habits to see completion insights.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ChartSurface {
                            HabitBarChart(habitChartData, period)
                        }

                        val bestDay = habitChartData.maxByOrNull { it.percentage }
                        if (bestDay != null && bestDay.total > 0) {
                            Text(
                                text = "Best day: ${bestDay.label} • ${bestDay.percentage}% (${bestDay.completed}/${bestDay.total})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            InsightSectionCard(
                title = "Wellbeing Summary",
                containerColor = Color(0xFFF7F0FB)
            ) {
                if (periodMoods.isEmpty()) {
                    EmptyInsightText("Log more moods to see energy, sleep, anxiety, and activity summaries.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Anxiety has averaged ${avgAnxiety?.let { String.format(Locale.UK, "%.1f/5", it) } ?: "—"} recently.",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        if (topActivities.isNotEmpty()) {
                            Text(
                                text = "Your mood is most often influenced by ${topActivities.joinToString()}.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            Text(
                                text = "No mood influences have been logged in this period.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            InsightSectionCard(
                title = "Insights",
                containerColor = Color(0xFFE6FDFA)
            ) {
                if (insights.isEmpty()) {
                    EmptyInsightText("Keep logging habits and mood to unlock insights.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        insights.forEach { insight ->
                            InsightBullet(insight)
                        }
                    }
                }
            }

            InsightSectionCard(
                title = "Predictive Insights",
                containerColor = Color(0xFFE6FDFA)
            ) {
                if (predictiveInsights.isEmpty()) {
                    EmptyInsightText("More activity is needed before predictions can be generated.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        predictiveInsights.forEach { insight ->
                            InsightBullet(insight)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SwipeHint() {
    val infiniteTransition = rememberInfiniteTransition(label = "swipe_hint")

    val offsetX by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "swipe_offset"
    )

    Row(
        modifier = Modifier
            .offset(x = offsetX.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Swipe to view more",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "➡"
        )
    }
}

@Composable
private fun InsightSectionCard(
    title: String,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = containerColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            content()
        }
    }
}

@Composable
private fun ChartSurface(
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
            .padding(horizontal = 14.dp, vertical = 16.dp),
        content = content
    )
}

@Composable
private fun InsightStatCard(
    modifier: Modifier,
    title: String,
    value: String,
    subtitle: String,
    containerColor: Color = MaterialTheme.colorScheme.surface
) {
    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        modifier = modifier,
        colors = CardDefaults.elevatedCardColors(
            containerColor = containerColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(138.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InsightTrendCard(
    modifier: Modifier,
    title: String,
    trend: String
) {
    val icon = when (trend) {
        "up" -> Icons.AutoMirrored.Filled.TrendingUp
        "down" -> Icons.AutoMirrored.Filled.TrendingDown
        else -> Icons.AutoMirrored.Filled.TrendingFlat
    }

    val trendColor = when (trend) {
        "up" -> Color(0xFF2E7D32)
        "down" -> Color(0xFFE53935)
        else -> Color(0xFFFB8C00)
    }

    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        modifier = modifier,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(138.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = trendColor
                )
                Text(
                    text = trend.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "Compared with earlier entries",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyInsightText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun InsightBullet(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 7.dp)
                .size(8.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(Color(0xFF8B5CFF))
        )

        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun MoodLineChart(
    points: List<DailyMoodPoint>,
    period: InsightsPeriod
) {
    val maxHeight = 110.dp

    if (period == InsightsPeriod.WEEK) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(maxHeight + 44.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEach { point ->
                val normalized = ((point.score ?: 0).coerceIn(0, 5)) / 5f
                val lineHeight = if (point.score == null) 6.dp else maxHeight * normalized

                Column(
                    modifier = Modifier.width(40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = point.score?.toString() ?: "—",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .height(maxHeight)
                            .width(18.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(lineHeight)
                                .clip(RoundedCornerShape(12.dp))
                                .background(moodColor(point.score ?: 0))
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        point.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    } else {
        val itemWidth = 52.dp
        val chartWidth = (points.size * 52).dp

        Row(
            modifier = Modifier
                .width(chartWidth)
                .horizontalScroll(rememberScrollState())
                .height(maxHeight + 44.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEach { point ->
                val normalized = ((point.score ?: 0).coerceIn(0, 5)) / 5f
                val lineHeight = if (point.score == null) 6.dp else maxHeight * normalized

                Column(
                    modifier = Modifier.width(itemWidth),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = point.score?.toString() ?: "—",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .height(maxHeight)
                            .width(18.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(lineHeight)
                                .clip(RoundedCornerShape(12.dp))
                                .background(moodColor(point.score ?: 0))
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        point.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MoodLegendRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendItem("Terrible", moodColor(1))
        LegendItem("Poor", moodColor(2))
        LegendItem("Okay", moodColor(3))
        LegendItem("Good", moodColor(4))
        LegendItem("Excellent", moodColor(5))
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun HabitBarChart(
    points: List<DailyHabitPoint>,
    period: InsightsPeriod
) {
    val maxHeight = 120.dp

    if (period == InsightsPeriod.WEEK) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(maxHeight + 68.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEach { point ->
                val barHeight = maxHeight * (point.percentage / 100f)

                Column(
                    modifier = Modifier.width(42.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = "${point.percentage}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .height(maxHeight)
                            .width(24.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (point.percentage == 0) 6.dp else barHeight)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                .background(Color(0xFF5EE7FF))
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        point.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "${point.completed}/${point.total}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    } else {
        val itemWidth = 56.dp
        val chartWidth = (points.size * 56).dp

        Row(
            modifier = Modifier
                .width(chartWidth)
                .horizontalScroll(rememberScrollState())
                .height(maxHeight + 68.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEach { point ->
                val barHeight = maxHeight * (point.percentage / 100f)

                Column(
                    modifier = Modifier.width(itemWidth),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = "${point.percentage}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .height(maxHeight)
                            .width(24.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (point.percentage == 0) 6.dp else barHeight)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                .background(Color(0xFF5EE7FF))
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        point.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "${point.completed}/${point.total}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun moodColor(score: Int): Color = when (score) {
    1 -> Color(0xFFE53935)
    2 -> Color(0xFFFB8C00)
    3 -> Color(0xFFFDD835)
    4 -> Color(0xFF9CCC65)
    5 -> Color(0xFF2E7D32)
    else -> Color(0xFFE6E6E6)
}

private fun buildPeriodKeys(todayKey: String, period: InsightsPeriod): List<String> {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
    val cal = Calendar.getInstance()
    val today = sdf.parse(todayKey) ?: return emptyList()
    cal.time = today

    return if (period == InsightsPeriod.WEEK) {
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val offsetToMonday = when (dayOfWeek) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> -1
            Calendar.WEDNESDAY -> -2
            Calendar.THURSDAY -> -3
            Calendar.FRIDAY -> -4
            Calendar.SATURDAY -> -5
            Calendar.SUNDAY -> -6
            else -> 0
        }
        cal.add(Calendar.DAY_OF_YEAR, offsetToMonday)

        buildList {
            repeat(7) {
                add(sdf.format(cal.time))
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
        }
    } else {
        val count = 30
        cal.add(Calendar.DAY_OF_YEAR, -(count - 1))

        buildList {
            repeat(count) {
                add(sdf.format(cal.time))
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
        }
    }
}

private fun buildMoodChartData(
    dayKeys: List<String>,
    moods: List<Mood>,
    period: InsightsPeriod
): List<DailyMoodPoint> {
    return dayKeys.map { key ->
        DailyMoodPoint(
            label = formatPeriodLabel(key, period),
            dateKey = key,
            score = moods.firstOrNull { it.dateKey == key }?.score
        )
    }
}

private fun buildHabitCompletionData(
    dayKeys: List<String>,
    habits: List<Habit>,
    period: InsightsPeriod
): List<DailyHabitPoint> {
    return dayKeys.map { key ->
        val completed = habits.count { it.isCompletedOn(key) }
        val total = habits.size
        val percentage = if (total == 0) 0 else ((completed.toFloat() / total) * 100).toInt()

        DailyHabitPoint(
            label = formatPeriodLabel(key, period),
            dateKey = key,
            completed = completed,
            total = total,
            percentage = percentage
        )
    }
}

private fun formatPeriodLabel(dateKey: String, period: InsightsPeriod): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
    val date = sdf.parse(dateKey) ?: return dateKey

    return if (period == InsightsPeriod.WEEK) {
        SimpleDateFormat("EEE", Locale.UK).format(date)
    } else {
        SimpleDateFormat("dd/MM", Locale.UK).format(date)
    }
}

private fun calculateMoodTrend(periodMoods: List<Mood>): String {
    if (periodMoods.size < 2) return "stable"

    val midpoint = periodMoods.size / 2
    val older = periodMoods.take(midpoint)
    val recent = periodMoods.drop(midpoint)

    if (older.isEmpty() || recent.isEmpty()) return "stable"

    val olderAvg = older.map { it.score }.average()
    val recentAvg = recent.map { it.score }.average()

    return when {
        recentAvg > olderAvg + 0.2 -> "up"
        recentAvg < olderAvg - 0.2 -> "down"
        else -> "stable"
    }
}

private fun calculateTopActivities(periodMoods: List<Mood>): List<String> {
    val counts = mutableMapOf<String, Int>()

    periodMoods.forEach { mood ->
        mood.activities.forEach { activity ->
            counts[activity] = (counts[activity] ?: 0) + 1
        }
    }

    return counts.entries
        .sortedByDescending { it.value }
        .take(3)
        .map { it.key }
}

private fun generateInsights(
    habits: List<Habit>,
    moods: List<Mood>,
    periodMoods: List<Mood>,
    habitChartData: List<DailyHabitPoint>,
    todayKey: String
): List<String> {

    val insights = mutableListOf<String>()

    if (periodMoods.isNotEmpty()) {

        val avgMood = periodMoods.map { it.score }.average()
        val avgEnergy = periodMoods.map { it.energyLevel }.average()
        val avgSleep = periodMoods.map { it.sleepHours }.average()
        val avgAnxiety = periodMoods.map { it.anxietyLevel }.average()

        when {
            avgMood >= 4.0 ->
                insights.add("You’ve been feeling consistently positive lately, which is a great sign for your overall wellbeing.")

            avgMood in 3.0..3.9 ->
                insights.add("Your mood has been fairly balanced, but there’s still room to build more consistency.")

            else ->
                insights.add("Your mood has been on the lower side recently, so focusing on lighter goals may help you reset.")
        }

        when {
            avgEnergy >= 4.0 ->
                insights.add("Your energy levels have been strong, which can help you stay productive and consistent.")

            avgEnergy <= 2.5 ->
                insights.add("Your energy has been low recently, so it may help to slow down and prioritise recovery.")
        }

        when {
            avgSleep < 6 ->
                insights.add("You’ve been getting less sleep than ideal, which could be affecting both your mood and energy.")

            avgSleep >= 7.5 ->
                insights.add("Your sleep pattern looks solid, which is likely supporting your mood and daily performance.")
        }

        when {
            avgAnxiety >= 4 ->
                insights.add("Higher anxiety levels have been showing up recently, so calmer routines could help stabilise your mood.")

            avgAnxiety <= 2 ->
                insights.add("Your anxiety levels have been low, which is a strong foundation for consistent progress.")
        }
    }

    if (habitChartData.isNotEmpty()) {
        val bestDay = habitChartData.maxByOrNull { it.percentage }
        val worstDay = habitChartData.minByOrNull { it.percentage }

        if (bestDay != null && bestDay.total > 0) {
            insights.add("You tend to perform best on ${bestDay.label}, where your habit completion is strongest.")
        }

        if (worstDay != null && bestDay != null && worstDay.percentage < bestDay.percentage) {
            insights.add("${worstDay.label} appears to be your least consistent day for habits.")
        }
    }

    if (habits.isNotEmpty()) {
        val topHabit = habits.maxByOrNull { habit ->
            habit.completedDateKeys.count { key -> habitChartData.any { it.dateKey == key } }
        }

        if (topHabit != null) {
            insights.add("Your most consistent habit recently is \"${topHabit.name}\".")
        }
    }

    val topActivities = calculateTopActivities(periodMoods)
    if (topActivities.isNotEmpty()) {
        insights.add("Your mood is most often influenced by ${topActivities.joinToString()}.")
    }

    val todayMood = moods.firstOrNull { it.dateKey == todayKey }
    if (todayMood != null) {
        when {
            todayMood.score >= 4 ->
                insights.add("Today looks like a good day to push forward with more challenging habits.")

            todayMood.score <= 2 ->
                insights.add("Today might be better suited for smaller wins and lighter tasks.")
        }
    }

    return insights.distinct().take(6)
}

private fun generatePredictiveInsights(
    habits: List<Habit>,
    moods: List<Mood>,
    periodMoods: List<Mood>,
    habitChartData: List<DailyHabitPoint>,
    todayKey: String
): List<String> {

    val predictions = mutableListOf<String>()

    if (habitChartData.isNotEmpty()) {
        val avgCompletion = habitChartData.map { it.percentage }.average()

        when {
            avgCompletion >= 80 ->
                predictions.add("If you keep this pace, you’re likely to stay on track with most of your habits this week.")

            avgCompletion in 50.0..79.9 ->
                predictions.add("At your current pace, you’re building solid consistency, but there’s still room to improve.")

            avgCompletion > 0 ->
                predictions.add("If this pattern continues, you may miss some habits unless consistency improves.")
        }
    }

    if (periodMoods.size >= 4) {

        val recentMoodAvg = periodMoods.takeLast(4).map { it.score }.average()
        val recentEnergyAvg = periodMoods.takeLast(4).map { it.energyLevel }.average()
        val recentSleepAvg = periodMoods.takeLast(4).map { it.sleepHours }.average()
        val recentAnxietyAvg = periodMoods.takeLast(4).map { it.anxietyLevel }.average()

        when {
            recentMoodAvg >= 4 ->
                predictions.add("Your recent mood suggests you’re likely to stay emotionally stable over the next few days.")

            recentMoodAvg <= 2.5 ->
                predictions.add("Your recent mood trend suggests you may benefit from slowing down and focusing on recovery.")

            else ->
                predictions.add("Your mood has been mixed recently, so keeping your goals flexible may work best.")
        }

        if (recentEnergyAvg >= 4) {
            predictions.add("If your energy stays high, you’re likely to maintain strong productivity.")
        }

        if (recentSleepAvg < 6) {
            predictions.add("If your sleep remains low, it may impact your mood and consistency in the coming days.")
        }

        if (recentAnxietyAvg >= 4) {
            predictions.add("Higher anxiety levels may continue unless you build in more time to relax and reset.")
        }
    }

    if (habits.isNotEmpty()) {
        val incompleteToday = habits.count { !it.isCompletedOn(todayKey) }

        when {
            incompleteToday == 0 ->
                predictions.add("You’re on track to finish today strong with all habits completed.")

            incompleteToday <= 2 ->
                predictions.add("You’re close to completing everything today — a small push could get you there.")

            else ->
                predictions.add("Focusing on just one or two key habits today could improve your overall consistency.")
        }
    }

    val todayMood = moods.firstOrNull { it.dateKey == todayKey }

    if (todayMood != null && todayMood.activities.isNotEmpty()) {

        if (todayMood.activities.contains("🧘 Meditation") ||
            todayMood.activities.contains("🌿 Nature")) {

            predictions.add("Calmer influences today may help keep your mood steady into tomorrow.")
        }

        if (todayMood.activities.contains("😰 Stress") ||
            todayMood.activities.contains("😫 Tired")) {

            predictions.add("Stress or fatigue today may lower your energy tomorrow if you don’t recover properly.")
        }
    }

    return predictions.distinct().take(6)
}

private fun streakDaysAnyHabit(habits: List<Habit>, todayKey: String): Int {
    if (habits.isEmpty()) return 0

    return habits.maxOfOrNull { habit ->
        currentStreakForHabit(habit, todayKey)
    } ?: 0
}

private fun currentStreakForHabit(habit: Habit, todayKey: String): Int {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
        val cal = Calendar.getInstance()

        val todayDate = sdf.parse(todayKey) ?: return 0
        cal.time = todayDate

        val todayDone = habit.isCompletedOn(todayKey)

        if (!todayDone) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }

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
