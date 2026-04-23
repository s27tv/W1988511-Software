package com.example.mindtrackapp.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "mindtrack_settings")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val remindersEnabled = booleanPreferencesKey("reminders_enabled")
        val reminderHour = intPreferencesKey("reminder_hour")
        val reminderMinute = intPreferencesKey("reminder_minute")
        val loggedInUserEmail = stringPreferencesKey("logged_in_user_email")
        val hasSeenWelcome = booleanPreferencesKey("has_seen_welcome")
    }

    val remindersEnabledFlow: Flow<Boolean> =
        context.dataStore.data.map { prefs ->
            prefs[Keys.remindersEnabled] ?: false
        }

    val reminderHourFlow: Flow<Int> =
        context.dataStore.data.map { prefs ->
            prefs[Keys.reminderHour] ?: 20
        }

    val reminderMinuteFlow: Flow<Int> =
        context.dataStore.data.map { prefs ->
            prefs[Keys.reminderMinute] ?: 0
        }

    val loggedInUserEmailFlow: Flow<String?> =
        context.dataStore.data.map { prefs ->
            prefs[Keys.loggedInUserEmail]
        }

    val hasSeenWelcomeFlow: Flow<Boolean> =
        context.dataStore.data.map { prefs ->
            prefs[Keys.hasSeenWelcome] ?: false
        }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.remindersEnabled] = enabled
        }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.reminderHour] = hour
            prefs[Keys.reminderMinute] = minute
        }
    }

    suspend fun setLoggedInUserEmail(email: String?) {
        context.dataStore.edit { prefs ->
            if (email == null) {
                prefs.remove(Keys.loggedInUserEmail)
            } else {
                prefs[Keys.loggedInUserEmail] = email
            }
        }
    }

    suspend fun setHasSeenWelcome(seen: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.hasSeenWelcome] = seen
        }
    }
}