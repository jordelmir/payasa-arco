package com.elysium369.payasaarco.core.data.repository

import com.elysium369.payasaarco.core.database.dao.EventDao
import com.elysium369.payasaarco.core.database.entity.EventEntity
import com.elysium369.payasaarco.core.domain.model.Event
import com.elysium369.payasaarco.core.domain.model.EventStatus
import com.elysium369.payasaarco.core.domain.repository.EventRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventRepositoryImpl @Inject constructor(
    private val eventDao: EventDao
) : EventRepository {

    override fun getAllEvents(): Flow<List<Event>> = eventDao.getAllEvents().map { entities ->
        entities.map { it.toDomain() }
    }

    override suspend fun getEventById(id: Long): Event? = withContext(Dispatchers.IO) {
        eventDao.getEventById(id)?.toDomain()
    }

    override suspend fun insertEvent(event: Event) = withContext(Dispatchers.IO) {
        eventDao.insertEvent(event.toEntity())
    }

    override suspend fun updateEvent(event: Event) = withContext(Dispatchers.IO) {
        eventDao.updateEvent(event.toEntity())
    }

    override suspend fun deleteEvent(event: Event) = withContext(Dispatchers.IO) {
        eventDao.deleteEvent(event.toEntity())
    }

    private fun EventEntity.toDomain() = Event(
        id = id,
        title = title,
        clientName = clientName,
        clientContact = clientContact,
        date = date,
        location = location,
        description = description,
        price = price,
        deposit = deposit,
        status = try { EventStatus.valueOf(status) } catch (e: Exception) { EventStatus.PENDING },
        type = type
    )

    private fun Event.toEntity() = EventEntity(
        id = id,
        title = title,
        clientName = clientName,
        clientContact = clientContact,
        date = date,
        location = location,
        description = description,
        price = price,
        deposit = deposit,
        status = status.name,
        type = type
    )

    override suspend fun updateEventStatus(id: Long, status: EventStatus) = withContext(Dispatchers.IO) {
        eventDao.updateEventStatus(id, status.name)
    }
}
