package com.elysium369.payasaarco.core.domain.model

data class Event(
    val id: Long = 0,
    val title: String,
    val clientName: String,
    val clientContact: String,
    val date: Long, // Timestamp
    val location: String,
    val description: String,
    val price: Double = 0.0,
    val deposit: Double = 0.0,
    val status: EventStatus = EventStatus.PENDING,
    val type: String = "Show" // e.g., Birthday, Corporate, Wedding
)

enum class EventStatus {
    PENDING,
    CONFIRMED,
    COMPLETED,
    CANCELLED
}
