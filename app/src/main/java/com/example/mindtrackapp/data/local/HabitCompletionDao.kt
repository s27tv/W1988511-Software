package com.example.mindtrackapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitCompletionDao {

    @Query("SELECT * FROM habit_completions")
    fun getAllCompletions(): Flow<List<HabitCompletionEntity>>

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM habit_completions
            WHERE habitId = :habitId AND dateKey = :dateKey
        )
    """)
    suspend fun exists(habitId: Long, dateKey: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompletion(completion: HabitCompletionEntity)

    @Query("""
        DELETE FROM habit_completions
        WHERE habitId = :habitId AND dateKey = :dateKey
    """)
    suspend fun deleteCompletion(habitId: Long, dateKey: String)

    @Query("DELETE FROM habit_completions WHERE habitId = :habitId")
    suspend fun deleteCompletionsForHabit(habitId: Long)

    @Query("DELETE FROM habit_completions")
    suspend fun deleteAllCompletions()
}