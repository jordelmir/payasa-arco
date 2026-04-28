package com.elysium369.payasaarco.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.elysium369.payasaarco.core.database.dao.EventDao
import com.elysium369.payasaarco.core.database.dao.PlaylistDao
import com.elysium369.payasaarco.core.database.dao.SongDao
import com.elysium369.payasaarco.core.database.entity.EventEntity
import com.elysium369.payasaarco.core.database.entity.PlaylistEntity
import com.elysium369.payasaarco.core.database.entity.PlaylistSongCrossRef
import com.elysium369.payasaarco.core.database.entity.SongEntity

@Database(
    entities = [
        SongEntity::class,
        PlaylistEntity::class,
        PlaylistSongCrossRef::class,
        EventEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class PayasaDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun eventDao(): EventDao
}
