package com.elysium369.payasaarco.core.database.di

import android.content.Context
import androidx.room.Room
import com.elysium369.payasaarco.core.database.PayasaDatabase
import com.elysium369.payasaarco.core.database.dao.EventDao
import com.elysium369.payasaarco.core.database.dao.PlaylistDao
import com.elysium369.payasaarco.core.database.dao.SongDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PayasaDatabase {
        return Room.databaseBuilder(
            context,
            PayasaDatabase::class.java,
            "payasa_arco.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideSongDao(database: PayasaDatabase): SongDao = database.songDao()

    @Provides
    fun providePlaylistDao(database: PayasaDatabase): PlaylistDao = database.playlistDao()

    @Provides
    fun provideEventDao(database: PayasaDatabase): EventDao = database.eventDao()
}
