package com.example.mindtrackapp.data

import com.example.mindtrackapp.data.local.HabitEntity
import com.example.mindtrackapp.data.local.JournalEntity
import com.example.mindtrackapp.data.local.MoodEntity
import com.example.mindtrackapp.model.Habit
import com.example.mindtrackapp.model.Journal
import com.example.mindtrackapp.model.Mood

fun HabitEntity.toModel(completedDateKeys: Set<String>): Habit {
    return Habit(
        id = id,
        name = name,
        targetPerWeek = targetPerWeek,
        completedDateKeys = completedDateKeys
    )
}

fun MoodEntity.toModel(): Mood {
    return Mood(
        dateKey = dateKey,
        score = score,
        note = note,
        energyLevel = energyLevel,
        sleepHours = sleepHours,
        anxietyLevel = anxietyLevel,
        activities = activities
            ?.takeIf { it.isNotBlank() }
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?: emptyList()
    )
}

fun JournalEntity.toModel(): Journal {
    return Journal(
        id = id,
        dateKey = dateKey,
        title = title,
        content = content,
        moodScore = moodScore
    )
}