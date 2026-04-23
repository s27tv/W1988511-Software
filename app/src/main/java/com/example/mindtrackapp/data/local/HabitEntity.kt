package com.example.mindtrackapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userEmail: String,
    val name: String,
    val targetPerWeek: Int
)