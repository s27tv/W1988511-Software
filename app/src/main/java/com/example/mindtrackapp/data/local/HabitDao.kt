package com.example.mindtrackapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    @Query("SELECT * FROM habits WHERE userEmail = :userEmail ORDER BY id DESC")
    fun getHabitsForUser(userEmail: String): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE userEmail = :userEmail ORDER BY id DESC")
    suspend fun getHabitsForUserOnce(userEmail: String): List<HabitEntity>

    @Insert
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabitById(id: Long)

    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    suspend fun getHabitById(id: Long): HabitEntity?

    @Query("DELETE FROM habits WHERE userEmail = :userEmail")
    suspend fun deleteHabitsForUser(userEmail: String)

    @Query("DELETE FROM habits")
    suspend fun deleteAllHabits()
}