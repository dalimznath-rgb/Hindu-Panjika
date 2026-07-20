package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PanjikaNoteDao {
    @Query("SELECT * FROM panjika_notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<PanjikaNote>>

    @Query("SELECT * FROM panjika_notes WHERE dateString = :dateString ORDER BY timestamp DESC")
    fun getNotesForDate(dateString: String): Flow<List<PanjikaNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: PanjikaNote)

    @Query("DELETE FROM panjika_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Int)
}
