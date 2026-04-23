package com.example.mindtrackapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {

    @Query("SELECT * FROM moods WHERE userEmail = :userEmail ORDER BY dateKey ASC")
    fun getMoodsForUser(userEmail: String): Flow<List<MoodEntity>>

    @Query("SELECT * FROM moods WHERE userEmail = :userEmail AND dateKey = :dateKey LIMIT 1")
    suspend fun getMoodForUserOnDate(userEmail: String, dateKey: String): MoodEntity?

    @Insert
    suspend fun insertMood(mood: MoodEntity)

    @Update
    suspend fun updateMood(mood: MoodEntity)

    @Query("DELETE FROM moods WHERE userEmail = :userEmail")
    suspend fun deleteMoodsForUser(userEmail: String)

    @Query("DELETE FROM moods")
    suspend fun deleteAllMoods()
}