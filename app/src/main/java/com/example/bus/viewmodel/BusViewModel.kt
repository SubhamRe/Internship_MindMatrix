package com.example.bus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bus.data.model.Bus
import com.example.bus.data.repository.BusRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BusViewModel(private val repository: BusRepository = BusRepository()) : ViewModel() {

    private val _buses = MutableStateFlow<List<Bus>>(emptyList())
    val buses: StateFlow<List<Bus>> = _buses.asStateFlow()

    private val _selectedBus = MutableStateFlow<Bus?>(null)
    val selectedBus: StateFlow<Bus?> = _selectedBus.asStateFlow()

    init {
        fetchBuses()
    }

    private fun fetchBuses() {
        viewModelScope.launch {
            try {
                repository.getBuses().collect { busList ->
                    if (busList.isEmpty()) {
                        // Load Mock Data if Firestore is empty
                        _buses.value = listOf(
                            Bus("1", "Bus 101", "Ramesh Kumar", 28.6139, 77.2090, 40, 15, "On Route"),
                            Bus("2", "Bus 202", "Suresh Singh", 28.5355, 77.3910, 40, 38, "Delayed"),
                            Bus("3", "Bus 303", "Mahesh Pal", 28.7041, 77.1025, 40, 5, "On Route"),
                        )
                    } else {
                        _buses.value = busList
                    }
                }
            } catch (_: Exception) {
                // Fallback to mock data on failure (e.g. missing google-services.json)
                _buses.value = listOf(
                    Bus("1", "Bus 101", "Ramesh Kumar", 28.6139, 77.2090, 40, 15, "On Route"),
                    Bus("2", "Bus 202", "Suresh Singh", 28.5355, 77.3910, 40, 38, "Delayed"),
                    Bus("3", "Bus 303", "Mahesh Pal", 28.7041, 77.1025, 40, 5, "On Route"),
                )
            }
        }
    }

    fun getBusDetails(busId: String) {
        viewModelScope.launch {
            try {
                repository.getBusById(busId).collect { bus ->
                    if (bus == null) {
                        _selectedBus.value = Bus(busId, "Mock Bus", "Unknown", 28.0, 77.0, 40, 10, "On Route")
                    } else {
                        _selectedBus.value = bus
                    }
                }
            } catch (_: Exception) {
                _selectedBus.value = Bus(busId, "Mock Bus", "Unknown", 28.0, 77.0, 40, 10, "On Route")
            }
        }
    }
}
