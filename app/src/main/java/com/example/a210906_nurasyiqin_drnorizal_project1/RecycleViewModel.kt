package com.example.a210906_nurasyiqin_drnorizal_project1

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// DATA CLASS: one recycling entry (5 fields)
data class RecycleItem(
    val id: Int,
    val material: String,
    val weightKg: Double,
    val location: String,
    val date: String
)

// UI STATE: everything the screens need to display
data class RecycleUiState(
    val items: List<RecycleItem> = emptyList(),
    val goalKg: Double = 10.0
)

// VIEWMODEL: ONE ViewModel shared by all five screens
class RecycleViewModel : ViewModel() {

    // private: only the ViewModel can change the data
    private val _uiState = MutableStateFlow(RecycleUiState())

    // public read-only: screens can only watch it
    val uiState: StateFlow<RecycleUiState> = _uiState.asStateFlow()

    private var nextId = 1

    // ADD an item to the list
    fun addItem(material: String, weightKg: Double, location: String) {
        val date = SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault()).format(Date())
        val newItem = RecycleItem(nextId, material, weightKg, location, date)
        nextId++
        _uiState.update { current -> current.copy(items = current.items + newItem) }
    }

    // REMOVE an item by id
    fun removeItem(id: Int) {
        _uiState.update { current ->
            current.copy(items = current.items.filter { it.id != id })
        }
    }

    // CHANGE the recycling goal
    fun setGoal(kg: Double) {
        _uiState.update { current -> current.copy(goalKg = kg) }
    }
}