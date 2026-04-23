package com.example.mindtrackapp.data

import com.example.mindtrackapp.data.local.HabitCompletionDao
import com.example.mindtrackapp.data.local.HabitCompletionEntity
import com.example.mindtrackapp.data.local.HabitDao
import com.example.mindtrackapp.data.local.HabitEntity
import com.example.mindtrackapp.data.local.JournalDao
import com.example.mindtrackapp.data.local.JournalEntity
import com.example.mindtrackapp.data.local.MoodDao
import com.example.mindtrackapp.data.local.MoodEntity
import com.example.mindtrackapp.data.local.UserDao
import com.example.mindtrackapp.data.local.UserEntity
import com.example.mindtrackapp.model.Habit
import com.example.mindtrackapp.model.Journal
import com.example.mindtrackapp.model.Mood
import com.example.mindtrackapp.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class RoomAppRepository(
    private val habitDao: HabitDao,
    private val habitCompletionDao: HabitCompletionDao,
    private val moodDao: MoodDao,
    private val journalDao: JournalDao,
    private val userDao: UserDao,
    private val preferencesManager: PreferencesManager
) : AppRepository {

    override val habitsFlow: Flow<List<Habit>> =
        preferencesManager.loggedInUserEmailFlow.flatMapLatest { email ->
            if (email.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                combine(
                    habitDao.getHabitsForUser(email),
                    habitCompletionDao.getAllCompletions()
                ) { habits, completions ->
                    habits.map { habitEntity ->
                        val completedKeys = completions
                            .filter { it.habitId == habitEntity.id }
                            .map { it.dateKey }
                            .toSet()

                        habitEntity.toModel(completedKeys)
                    }
                }
            }
        }

    override val moodHistoryFlow: Flow<List<Mood>> =
        preferencesManager.loggedInUserEmailFlow.flatMapLatest { email ->
            if (email.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                moodDao.getMoodsForUser(email).map { moods ->
                    moods.map { it.toModel() }
                }
            }
        }

    override val journalFlow: Flow<List<Journal>> =
        preferencesManager.loggedInUserEmailFlow.flatMapLatest { email ->
            if (email.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                journalDao.getEntriesForUser(email).map { entries ->
                    entries.map { it.toModel() }
                }
            }
        }

    override suspend fun addHabit(name: String, targetPerWeek: Int) {
        val email = preferencesManager.loggedInUserEmailFlow.firstOrNull() ?: return

        habitDao.insertHabit(
            HabitEntity(
                userEmail = email,
                name = name.trim(),
                targetPerWeek = targetPerWeek.coerceAtLeast(1)
            )
        )
    }

    override suspend fun updateHabit(id: Long, name: String, targetPerWeek: Int) {
        val email = preferencesManager.loggedInUserEmailFlow.firstOrNull() ?: return
        val existing = habitDao.getHabitById(id) ?: return

        if (existing.userEmail != email) return

        habitDao.updateHabit(
            existing.copy(
                name = name.trim(),
                targetPerWeek = targetPerWeek.coerceAtLeast(1)
            )
        )
    }

    override suspend fun deleteHabit(id: Long) {
        val email = preferencesManager.loggedInUserEmailFlow.firstOrNull() ?: return
        val existing = habitDao.getHabitById(id) ?: return

        if (existing.userEmail != email) return

        habitCompletionDao.deleteCompletionsForHabit(id)
        habitDao.deleteHabitById(id)
    }

    override suspend fun toggleHabitCompletion(habitId: Long, dateKey: String) {
        val email = preferencesManager.loggedInUserEmailFlow.firstOrNull() ?: return
        val habit = habitDao.getHabitById(habitId) ?: return

        if (habit.userEmail != email) return

        val exists = habitCompletionDao.exists(habitId, dateKey)
        if (exists) {
            habitCompletionDao.deleteCompletion(habitId, dateKey)
        } else {
            habitCompletionDao.insertCompletion(
                HabitCompletionEntity(
                    habitId = habitId,
                    dateKey = dateKey
                )
            )
        }
    }

    override suspend fun saveMood(dateKey: String, score: Int, note: String?) {
        saveMoodDetails(
            dateKey = dateKey,
            score = score,
            note = note,
            energyLevel = 3,
            sleepHours = 8,
            anxietyLevel = 3,
            activities = emptyList()
        )
    }

    override suspend fun saveMoodDetails(
        dateKey: String,
        score: Int,
        note: String?,
        energyLevel: Int,
        sleepHours: Int,
        anxietyLevel: Int,
        activities: List<String>
    ) {
        val email = preferencesManager.loggedInUserEmailFlow.firstOrNull() ?: return
        val cleanNote = note?.trim()?.takeIf { it.isNotBlank() }
        val activitiesString = activities
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .joinToString(",")
            .takeIf { it.isNotBlank() }

        val existing = moodDao.getMoodForUserOnDate(email, dateKey)

        if (existing == null) {
            moodDao.insertMood(
                MoodEntity(
                    userEmail = email,
                    dateKey = dateKey,
                    score = score.coerceIn(1, 5),
                    note = cleanNote,
                    energyLevel = energyLevel.coerceIn(1, 5),
                    sleepHours = sleepHours.coerceIn(0, 12),
                    anxietyLevel = anxietyLevel.coerceIn(1, 5),
                    activities = activitiesString
                )
            )
        } else {
            moodDao.updateMood(
                existing.copy(
                    score = score.coerceIn(1, 5),
                    note = cleanNote,
                    energyLevel = energyLevel.coerceIn(1, 5),
                    sleepHours = sleepHours.coerceIn(0, 12),
                    anxietyLevel = anxietyLevel.coerceIn(1, 5),
                    activities = activitiesString
                )
            )
        }
    }

    override suspend fun addJournalEntry(
        dateKey: String,
        title: String,
        content: String,
        moodScore: Int?
    ) {
        val email = preferencesManager.loggedInUserEmailFlow.firstOrNull() ?: return

        journalDao.insertEntry(
            JournalEntity(
                userEmail = email,
                dateKey = dateKey,
                title = title.trim(),
                content = content.trim(),
                moodScore = moodScore
            )
        )
    }

    override suspend fun updateJournalEntry(
        id: Long,
        title: String,
        content: String,
        moodScore: Int?
    ) {
        val email = preferencesManager.loggedInUserEmailFlow.firstOrNull() ?: return
        val existing = journalDao.getEntryById(id) ?: return

        if (existing.userEmail != email) return

        journalDao.updateEntry(
            existing.copy(
                title = title.trim(),
                content = content.trim(),
                moodScore = moodScore
            )
        )
    }

    override suspend fun deleteJournalEntry(id: Long) {
        val email = preferencesManager.loggedInUserEmailFlow.firstOrNull() ?: return
        val entry = journalDao.getEntryById(id) ?: return

        if (entry.userEmail != email) return

        journalDao.deleteEntry(id)
    }

    override suspend fun signUp(fullName: String, email: String, password: String): Result<Unit> {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()

        val existing = userDao.getUserByEmail(cleanEmail)
        if (existing != null) {
            return Result.failure(Exception("An account with this email already exists"))
        }

        userDao.insertUser(
            UserEntity(
                fullName = cleanName,
                email = cleanEmail,
                password = password
            )
        )

        preferencesManager.setLoggedInUserEmail(cleanEmail)
        return Result.success(Unit)
    }

    override suspend fun login(email: String, password: String): Result<Unit> {
        val cleanEmail = email.trim().lowercase()

        val user = userDao.login(cleanEmail, password)
            ?: return Result.failure(Exception("Invalid email or password"))

        preferencesManager.setLoggedInUserEmail(user.email)
        return Result.success(Unit)
    }

    override suspend fun logout() {
        preferencesManager.setLoggedInUserEmail(null)
    }

    override suspend fun getCurrentUser(): User? {
        val email = preferencesManager.loggedInUserEmailFlow.firstOrNull() ?: return null
        val user = userDao.getUserByEmail(email) ?: return null

        return User(
            id = user.id,
            fullName = user.fullName,
            email = user.email,
            password = user.password
        )
    }

    override suspend fun updateProfile(fullName: String): Result<Unit> {
        val currentEmail = preferencesManager.loggedInUserEmailFlow.firstOrNull()
            ?: return Result.failure(Exception("No logged in user"))

        val cleanName = fullName.trim()

        if (cleanName.isBlank()) {
            return Result.failure(Exception("Name cannot be empty"))
        }

        val currentUser = userDao.getUserByEmail(currentEmail)
            ?: return Result.failure(Exception("User not found"))

        userDao.updateUser(
            currentUser.copy(
                fullName = cleanName
            )
        )

        return Result.success(Unit)
    }

    override suspend fun changePassword(
        oldPassword: String,
        newPassword: String
    ): Result<Unit> {
        val currentEmail = preferencesManager.loggedInUserEmailFlow.firstOrNull()
            ?: return Result.failure(Exception("No logged in user"))

        val currentUser = userDao.getUserByEmail(currentEmail)
            ?: return Result.failure(Exception("User not found"))

        if (currentUser.password != oldPassword) {
            return Result.failure(Exception("Old password is incorrect"))
        }

        if (oldPassword == newPassword) {
            return Result.failure(Exception("New password must be different from your old password"))
        }

        if (newPassword.length < 6) {
            return Result.failure(Exception("New password must be at least 6 characters"))
        }

        userDao.updateUser(
            currentUser.copy(password = newPassword)
        )

        return Result.success(Unit)
    }

    override suspend fun deleteAllData() {
        val email = preferencesManager.loggedInUserEmailFlow.firstOrNull() ?: return

        val userHabits = habitDao.getHabitsForUserOnce(email)
        userHabits.forEach { habit ->
            habitCompletionDao.deleteCompletionsForHabit(habit.id)
        }

        habitDao.deleteHabitsForUser(email)
        moodDao.deleteMoodsForUser(email)
        journalDao.deleteEntriesForUser(email)
    }
}