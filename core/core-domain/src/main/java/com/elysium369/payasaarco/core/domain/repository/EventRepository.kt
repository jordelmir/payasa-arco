package com.elysium369.payasaarco.core.domain.repository

import com.elysium369.payasaarco.core.domain.model.Event
import com.elysium369.payasaarco.core.domain.model.EventStatus
import kotlinx.coroutines.flow.Flow

interface EventRepository {
    fun getAllEvents(): Flow<List<Event>>
    suspend fun getEventById(id: Long): Event?
    suspend fun insertEvent(event: Event)
    suspend fun updateEvent(event: Event)
    suspend fun deleteEvent(event: Event)
    suspend fun updateEventStatus(id: Long, status: EventStatus)
}
