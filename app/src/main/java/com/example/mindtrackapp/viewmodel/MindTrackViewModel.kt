package com.example.mindtrackapp.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindtrackapp.data.AppRepository
import com.example.mindtrackapp.data.PreferencesManager
import com.example.mindtrackapp.model.User
import com.example.mindtrackapp.reminders.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MindTrackViewModel(
    private val repo: AppRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _isAuthReady = MutableStateFlow(false)
    val isAuthReady: StateFlow<Boolean> = _isAuthReady

    private val _hasSeenWelcome = MutableStateFlow<Boolean?>(null)
    val hasSeenWelcome: StateFlow<Boolean?> = _hasSeenWelcome

    private val _showHomeWelcome = MutableStateFlow(false)
    val showHomeWelcome: StateFlow<Boolean> = _showHomeWelcome

    init {
        viewModelScope.launch {
            _currentUser.value = repo.getCurrentUser()
            _isAuthReady.value = true
        }

        viewModelScope.launch {
            preferencesManager.hasSeenWelcomeFlow.collect { seen ->
                _hasSeenWelcome.value = seen
            }
        }
    }

    val habits = repo.habitsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val moodHistory = repo.moodHistoryFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val remindersEnabled: StateFlow<Boolean> = preferencesManager.remindersEnabledFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val reminderHour: StateFlow<Int> = preferencesManager.reminderHourFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 20
    )

    val reminderMinute: StateFlow<Int> = preferencesManager.reminderMinuteFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val journalEntries = repo.journalFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun todayKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.UK)
        return sdf.format(Calendar.getInstance().time)
    }

    fun isLoggedIn(): Boolean = currentUser.value != null

    fun addHabit(name: String, targetPerWeek: Int) = viewModelScope.launch {
        repo.addHabit(name, targetPerWeek)
    }

    fun updateHabitName(id: Long, newName: String) = viewModelScope.launch {
        val existingHabit = habits.value.firstOrNull { it.id == id } ?: return@launch
        repo.updateHabit(
            id = id,
            name = newName,
            targetPerWeek = existingHabit.targetPerWeek
        )
    }

    fun deleteHabit(id: Long) = viewModelScope.launch {
        repo.deleteHabit(id)
    }

    fun toggleHabitCompletion(habitId: Long, dateKey: String) = viewModelScope.launch {
        repo.toggleHabitCompletion(habitId, dateKey)
    }

    fun saveMood(score: Int, note: String?) = viewModelScope.launch {
        repo.saveMood(todayKey(), score, note)
    }

    fun saveMoodForDate(dateKey: String, score: Int, note: String?) = viewModelScope.launch {
        repo.saveMood(dateKey, score, note)
    }

    fun saveMoodDetailsForDate(
        dateKey: String,
        score: Int,
        note: String?,
        energyLevel: Int,
        sleepHours: Int,
        anxietyLevel: Int,
        activities: List<String>
    ) = viewModelScope.launch {
        repo.saveMoodDetails(
            dateKey = dateKey,
            score = score,
            note = note,
            energyLevel = energyLevel,
            sleepHours = sleepHours,
            anxietyLevel = anxietyLevel,
            activities = activities
        )
    }

    fun enableReminders(context: Context) = viewModelScope.launch {
        ReminderScheduler.scheduleDaily(
            context = context,
            hour = reminderHour.value,
            minute = reminderMinute.value
        )
        preferencesManager.setRemindersEnabled(true)
    }

    fun disableReminders(context: Context) = viewModelScope.launch {
        ReminderScheduler.cancel(context)
        preferencesManager.setRemindersEnabled(false)
    }

    fun updateReminderTime(context: Context, hour: Int, minute: Int) = viewModelScope.launch {
        preferencesManager.setReminderTime(hour, minute)
        if (remindersEnabled.value) {
            ReminderScheduler.scheduleDaily(context, hour, minute)
        }
    }

    fun addJournalEntry(title: String, content: String, moodScore: Int?) = viewModelScope.launch {
        repo.addJournalEntry(
            dateKey = todayKey(),
            title = title,
            content = content,
            moodScore = moodScore
        )
    }

    fun updateJournalEntry(id: Long, title: String, content: String, moodScore: Int?) = viewModelScope.launch {
        repo.updateJournalEntry(id, title, content, moodScore)
    }

    fun deleteJournalEntry(id: Long) = viewModelScope.launch {
        repo.deleteJournalEntry(id)
    }

    fun markWelcomeSeen() = viewModelScope.launch {
        preferencesManager.setHasSeenWelcome(true)
        _hasSeenWelcome.value = true
    }

    fun triggerHomeWelcome() {
        _showHomeWelcome.value = true
    }

    fun consumeHomeWelcome() {
        _showHomeWelcome.value = false
    }

    fun signUp(
        fullName: String,
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) = viewModelScope.launch {
        val result = repo.signUp(fullName, email, password)

        if (result.isSuccess) {
            _currentUser.value = repo.getCurrentUser()
            _isAuthReady.value = true
            onSuccess()
        } else {
            onError(result.exceptionOrNull()?.message ?: "Sign up failed")
        }
    }

    fun login(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) = viewModelScope.launch {
        val result = repo.login(email, password)

        if (result.isSuccess) {
            _currentUser.value = repo.getCurrentUser()
            _isAuthReady.value = true
            onSuccess()
        } else {
            onError(result.exceptionOrNull()?.message ?: "Login failed")
        }
    }

    fun updateProfile(
        fullName: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) = viewModelScope.launch {
        val result = repo.updateProfile(fullName)

        if (result.isSuccess) {
            _currentUser.value = repo.getCurrentUser()
            _isAuthReady.value = true
            onSuccess()
        } else {
            onError(result.exceptionOrNull()?.message ?: "Profile update failed")
        }
    }

    fun changePassword(
        oldPassword: String,
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) = viewModelScope.launch {

        if (newPassword != confirmPassword) {
            onError("New passwords do not match")
            return@launch
        }

        if (oldPassword == newPassword) {
            onError("New password must be different from your old password")
            return@launch
        }

        if (newPassword.length < 6) {
            onError("New password must be at least 6 characters")
            return@launch
        }

        val result = repo.changePassword(oldPassword, newPassword)

        if (result.isSuccess) {
            onSuccess()
        } else {
            onError(result.exceptionOrNull()?.message ?: "Password change failed")
        }
    }

    fun logout() = viewModelScope.launch {
        repo.logout()
        _currentUser.value = null
        _isAuthReady.value = true
    }

    fun deleteAllData() = viewModelScope.launch {
        repo.deleteAllData()
    }
}