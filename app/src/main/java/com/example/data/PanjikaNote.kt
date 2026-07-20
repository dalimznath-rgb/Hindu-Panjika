package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "panjika_notes")
data class PanjikaNote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateString: String, // format "YYYY-MM-DD"
    val title: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)
