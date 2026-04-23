package com.example.mindtrackapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal")
data class JournalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userEmail: String,
    val dateKey: String,
    val title: String,
    val content: String,
    val moodScore: Int? = null
)