package com.example.mindtrackapp.data.local

import androidx.room.Entity

@Entity(
    tableName = "habit_completions",
    primaryKeys = ["habitId", "dateKey"]
)
data class HabitCompletionEntity(
    val habitId: Long,
    val dateKey: String
)