package com.elysium369.payasaarco.core.media.di

import com.elysium369.payasaarco.core.domain.MusicController
import com.elysium369.payasaarco.core.media.MediaControllerManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MediaModule {

    @Binds
    @Singleton
    abstract fun bindMusicController(
        mediaControllerManager: MediaControllerManager
    ): MusicController
}
