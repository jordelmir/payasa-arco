package com.elysium369.payasaarco.core.database.model

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.elysium369.payasaarco.core.database.entity.PlaylistEntity
import com.elysium369.payasaarco.core.database.entity.PlaylistSongCrossRef
import com.elysium369.payasaarco.core.database.entity.SongEntity

data class PlaylistWithSongs(
    @Embedded val playlist: PlaylistEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = PlaylistSongCrossRef::class,
            parentColumn = "playlistId",
            entityColumn = "songId"
        )
    )
    val songs: List<SongEntity>
)
