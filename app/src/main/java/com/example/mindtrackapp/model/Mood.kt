package com.example.mindtrackapp.model

data class Mood(
    val dateKey: String,
    val score: Int,
    val note: String? = null,
    val energyLevel: Int = 3,
    val sleepHours: Int = 8,
    val anxietyLevel: Int = 3,
    val activities: List<String> = emptyList()
)