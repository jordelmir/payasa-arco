package com.elysium369.payasaarco.core.data.di

import com.elysium369.payasaarco.core.data.repository.EventRepositoryImpl
import com.elysium369.payasaarco.core.data.repository.MusicRepositoryImpl
import com.elysium369.payasaarco.core.domain.repository.EventRepository
import com.elysium369.payasaarco.core.domain.repository.MusicRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindMusicRepository(
        musicRepositoryImpl: MusicRepositoryImpl
    ): MusicRepository

    @Binds
    @Singleton
    abstract fun bindEventRepository(
        eventRepositoryImpl: EventRepositoryImpl
    ): EventRepository
}
