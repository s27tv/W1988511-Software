package com.example.mindtrackapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalDao {

    @Query("SELECT * FROM journal WHERE userEmail = :userEmail ORDER BY dateKey DESC, id DESC")
    fun getEntriesForUser(userEmail: String): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journal WHERE id = :id LIMIT 1")
    suspend fun getEntryById(id: Long): JournalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: JournalEntity)

    @Update
    suspend fun updateEntry(entry: JournalEntity)

    @Query("DELETE FROM journal WHERE id = :id")
    suspend fun deleteEntry(id: Long)

    @Query("DELETE FROM journal WHERE userEmail = :userEmail")
    suspend fun deleteEntriesForUser(userEmail: String)

    @Query("DELETE FROM journal")
    suspend fun deleteAllEntries()
}