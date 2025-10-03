package com.example.notapp.data.di

import com.example.notapp.data.strategy.sorter.SortByCreationDateStrategy
import com.example.notapp.data.strategy.sorter.SortByLastModifiedStrategy
import com.example.notapp.data.strategy.sorter.SortByTitleStrategy
import com.example.notapp.data.strategy.sorter.SortStrategy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SortByCreationDate

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SortByTitle

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SortByLastModified

@Module
@InstallIn(SingletonComponent::class)
object SortModule {
    
    @Provides
    @Singleton
    @SortByCreationDate
    fun provideSortByCreationDateStrategy(): SortStrategy {
        return SortByCreationDateStrategy()
    }
    
    @Provides
    @Singleton
    @SortByTitle
    fun provideSortByTitleStrategy(): SortStrategy {
        return SortByTitleStrategy()
    }
    
    @Provides
    @Singleton
    @SortByLastModified
    fun provideSortByLastModifiedStrategy(): SortStrategy {
        return SortByLastModifiedStrategy()
    }
}
