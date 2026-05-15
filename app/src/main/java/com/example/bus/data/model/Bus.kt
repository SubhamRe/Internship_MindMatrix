package com.example.bus.data.model

data class Bus(
    val id: String = "",
    val busNumber: String = "",
    val driverName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val totalSeats: Int = 40,
    val occupiedSeats: Int = 0,
    val status: String = "On Route" // On Route, Scheduled, Delayed
)

data class Seat(
    val number: Int,
    val isOccupied: Boolean
)
