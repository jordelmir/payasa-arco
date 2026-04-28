package com.elysium369.payasaarco.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val clientName: String,
    val clientContact: String,
    val date: Long,
    val location: String,
    val description: String,
    val price: Double,
    val deposit: Double,
    val status: String,
    val type: String
)
