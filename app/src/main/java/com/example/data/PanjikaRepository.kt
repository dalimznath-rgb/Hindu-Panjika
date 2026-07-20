package com.example.data

import kotlinx.coroutines.flow.Flow

class PanjikaRepository(private val dao: PanjikaNoteDao) {
    val allNotes: Flow<List<PanjikaNote>> = dao.getAllNotes()

    fun getNotesForDate(dateString: String): Flow<List<PanjikaNote>> {
        return dao.getNotesForDate(dateString)
    }

    suspend fun insert(note: PanjikaNote) {
        dao.insertNote(note)
    }

    suspend fun deleteById(id: Int) {
        dao.deleteNoteById(id)
    }
}
