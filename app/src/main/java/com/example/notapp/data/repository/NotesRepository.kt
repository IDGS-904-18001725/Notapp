package com.example.notapp.data.repository

import com.example.notapp.data.strategy.sorter.SortStrategy
import com.example.notapp.data.strategy.sorter.SortType
import com.example.notapp.data.strategy.storage.StorageStrategy
import com.example.notapp.domain.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotesRepository @Inject constructor() {
    
    private var storageStrategy: StorageStrategy? = null
    private var sortStrategy: SortStrategy? = null
    
    fun setStorageStrategy(strategy: StorageStrategy) {
        this.storageStrategy = strategy
    }
    
    fun setSortStrategy(strategy: SortStrategy) {
        this.sortStrategy = strategy
    }
    
    suspend fun getNotes(): Flow<List<Note>> {
        val strategy = storageStrategy ?: throw IllegalStateException("Storage strategy not set")
        return strategy.getNotes().map { notes ->
            sortStrategy?.sort(notes) ?: notes
        }
    }
    
    suspend fun getNote(id: String): Note? {
        val strategy = storageStrategy ?: throw IllegalStateException("Storage strategy not set")
        return strategy.getNote(id)
    }
    
    suspend fun saveNote(note: Note): Result<Note> {
        val strategy = storageStrategy ?: throw IllegalStateException("Storage strategy not set")
        return strategy.upsert(note)
    }
    
    suspend fun deleteNote(id: String): Result<Unit> {
        val strategy = storageStrategy ?: throw IllegalStateException("Storage strategy not set")
        return strategy.delete(id)
    }
    
    suspend fun deleteAllNotes(): Result<Unit> {
        val strategy = storageStrategy ?: throw IllegalStateException("Storage strategy not set")
        return strategy.deleteAll()
    }
}
