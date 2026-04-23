package com.example.mindtrackapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        HabitEntity::class,
        HabitCompletionEntity::class,
        MoodEntity::class,
        JournalEntity::class,
        UserEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class MindTrackDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitCompletionDao(): HabitCompletionDao
    abstract fun moodDao(): MoodDao
    abstract fun journalDao(): JournalDao
    abstract fun userDao(): UserDao
}