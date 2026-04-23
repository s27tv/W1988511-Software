package com.example.mindtrackapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "moods")
data class MoodEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userEmail: String,
    val dateKey: String,
    val score: Int,
    val note: String?,
    val energyLevel: Int = 3,
    val sleepHours: Int = 8,
    val anxietyLevel: Int = 3,
    val activities: String? = null
)