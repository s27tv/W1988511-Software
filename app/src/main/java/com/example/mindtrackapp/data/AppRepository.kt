package com.example.mindtrackapp.data

import com.example.mindtrackapp.model.Habit
import com.example.mindtrackapp.model.Journal
import com.example.mindtrackapp.model.Mood
import com.example.mindtrackapp.model.User
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    val habitsFlow: Flow<List<Habit>>
    val moodHistoryFlow: Flow<List<Mood>>
    val journalFlow: Flow<List<Journal>>

    suspend fun addHabit(name: String, targetPerWeek: Int)
    suspend fun updateHabit(id: Long, name: String, targetPerWeek: Int)
    suspend fun deleteHabit(id: Long)
    suspend fun toggleHabitCompletion(habitId: Long, dateKey: String)

    suspend fun saveMood(dateKey: String, score: Int, note: String?)

    suspend fun saveMoodDetails(
        dateKey: String,
        score: Int,
        note: String?,
        energyLevel: Int,
        sleepHours: Int,
        anxietyLevel: Int,
        activities: List<String>
    )

    suspend fun addJournalEntry(
        dateKey: String,
        title: String,
        content: String,
        moodScore: Int?
    )

    suspend fun updateJournalEntry(
        id: Long,
        title: String,
        content: String,
        moodScore: Int?
    )

    suspend fun deleteJournalEntry(id: Long)

    suspend fun signUp(fullName: String, email: String, password: String): Result<Unit>
    suspend fun login(email: String, password: String): Result<Unit>
    suspend fun logout()
    suspend fun getCurrentUser(): User?
    suspend fun updateProfile(fullName: String): Result<Unit>
    suspend fun changePassword(
        oldPassword: String,
        newPassword: String
    ): Result<Unit>

    suspend fun deleteAllData()
}