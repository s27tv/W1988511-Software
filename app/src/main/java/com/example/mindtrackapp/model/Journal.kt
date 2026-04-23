package com.example.mindtrackapp.model

data class Journal(
    val id: Long,
    val dateKey: String,
    val title: String,
    val content: String,
    val moodScore: Int? = null
)