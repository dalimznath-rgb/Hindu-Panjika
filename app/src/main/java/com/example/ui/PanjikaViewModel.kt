package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DailyPanchang
import com.example.data.PanjikaDatabase
import com.example.data.PanjikaEngine
import com.example.data.PanjikaNote
import com.example.data.PanjikaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class PanjikaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PanjikaRepository

    init {
        val database = PanjikaDatabase.getDatabase(application)
        repository = PanjikaRepository(database.panjikaNoteDao())
    }

    // Date representation
    private val _selectedYear = MutableStateFlow(2026)
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _selectedMonth = MutableStateFlow(7) // July is 7 (1-indexed)
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    private val _selectedDay = MutableStateFlow(20)
    val selectedDay: StateFlow<Int> = _selectedDay.asStateFlow()

    // Active daily panchang
    private val _panchang = MutableStateFlow(PanjikaEngine.getPanchangForDate(2026, 7, 20))
    val panchang: StateFlow<DailyPanchang> = _panchang.asStateFlow()

    // Format selected date as YYYY-MM-DD
    val selectedDateString: StateFlow<String> = MutableStateFlow("2026-07-20").apply {
        viewModelScope.launch {
            launch {
                selectedYear.collect { updateDateString() }
            }
            launch {
                selectedMonth.collect { updateDateString() }
            }
            launch {
                selectedDay.collect { updateDateString() }
            }
        }
    }

    private val _selectedDateString = MutableStateFlow("2026-07-20")
    val dateString: StateFlow<String> = _selectedDateString.asStateFlow()

    private fun updateDateString() {
        val y = _selectedYear.value
        val m = _selectedMonth.value
        val d = _selectedDay.value
        val formatted = String.format("%04d-%02d-%02d", y, m, d)
        _selectedDateString.value = formatted
        _panchang.value = PanjikaEngine.getPanchangForDate(y, m, d)
    }

    // Load notes for selected date dynamically using flatMapLatest
    @OptIn(ExperimentalCoroutinesApi::class)
    val notesForSelectedDate: StateFlow<List<PanjikaNote>> = _selectedDateString
        .flatMapLatest { date ->
            repository.getNotesForDate(date)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allNotes: StateFlow<List<PanjikaNote>> = repository.allNotes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Mantra media play states
    private val _isMantraPlaying = MutableStateFlow(false)
    val isMantraPlaying: StateFlow<Boolean> = _isMantraPlaying.asStateFlow()

    private val _activeMantraTitle = MutableStateFlow("Ganesha Mantra")
    val activeMantraTitle: StateFlow<String> = _activeMantraTitle.asStateFlow()

    private val _activeMantraText = MutableStateFlow("ॐ श्री गणेशाय नमः॥")
    val activeMantraText: StateFlow<String> = _activeMantraText.asStateFlow()

    private val _activeMantraMeaning = MutableStateFlow("Obeisance to Lord Ganesha, the remover of obstacles.")
    val activeMantraMeaning: StateFlow<String> = _activeMantraMeaning.asStateFlow()

    // Active Horoscope Rashi state
    private val _selectedRashi = MutableStateFlow("Mesha (Aries)")
    val selectedRashi: StateFlow<String> = _selectedRashi.asStateFlow()

    init {
        // Initialize with current system date
        val now = Calendar.getInstance()
        val currYear = now.get(Calendar.YEAR)
        val currMonth = now.get(Calendar.MONTH) + 1 // 1-indexed
        val currDay = now.get(Calendar.DAY_OF_MONTH)

        _selectedYear.value = currYear
        _selectedMonth.value = currMonth
        _selectedDay.value = currDay
        updateDateString()
    }

    fun selectDate(year: Int, month: Int, day: Int) {
        _selectedYear.value = year
        _selectedMonth.value = month
        _selectedDay.value = day
        updateDateString()
    }

    fun selectPreviousDay() {
        val cal = Calendar.getInstance()
        cal.set(_selectedYear.value, _selectedMonth.value - 1, _selectedDay.value)
        cal.add(Calendar.DAY_OF_MONTH, -1)
        _selectedYear.value = cal.get(Calendar.YEAR)
        _selectedMonth.value = cal.get(Calendar.MONTH) + 1
        _selectedDay.value = cal.get(Calendar.DAY_OF_MONTH)
        updateDateString()
    }

    fun selectNextDay() {
        val cal = Calendar.getInstance()
        cal.set(_selectedYear.value, _selectedMonth.value - 1, _selectedDay.value)
        cal.add(Calendar.DAY_OF_MONTH, 1)
        _selectedYear.value = cal.get(Calendar.YEAR)
        _selectedMonth.value = cal.get(Calendar.MONTH) + 1
        _selectedDay.value = cal.get(Calendar.DAY_OF_MONTH)
        updateDateString()
    }

    fun addNote(title: String, description: String) {
        viewModelScope.launch {
            val note = PanjikaNote(
                dateString = _selectedDateString.value,
                title = title,
                description = description
            )
            repository.insert(note)
        }
    }

    fun deleteNote(noteId: Int) {
        viewModelScope.launch {
            repository.deleteById(noteId)
        }
    }

    fun setMantra(title: String, text: String, meaning: String) {
        _activeMantraTitle.value = title
        _activeMantraText.value = text
        _activeMantraMeaning.value = meaning
        _isMantraPlaying.value = true
    }

    fun toggleMantraPlayback() {
        _isMantraPlaying.value = !_isMantraPlaying.value
    }

    fun selectRashi(rashi: String) {
        _selectedRashi.value = rashi
    }

    // Factory pattern to simplify construction
    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PanjikaViewModel::class.java)) {
                return PanjikaViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
