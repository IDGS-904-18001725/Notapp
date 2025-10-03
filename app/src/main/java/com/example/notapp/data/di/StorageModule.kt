package com.example.notapp.data.di

import com.example.notapp.data.strategy.storage.JsonFileStorageStrategy
import com.example.notapp.data.strategy.storage.RoomStorageStrategy
import com.example.notapp.data.strategy.storage.StorageStrategy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RoomStorage

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class JsonFileStorage

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    
    @Provides
    @Singleton
    @RoomStorage
    fun provideRoomStorageStrategy(roomStorageStrategy: RoomStorageStrategy): StorageStrategy {
        return roomStorageStrategy
    }
    
    @Provides
    @Singleton
    @JsonFileStorage
    fun provideJsonFileStorageStrategy(jsonFileStorageStrategy: JsonFileStorageStrategy): StorageStrategy {
        return jsonFileStorageStrategy
    }
}
