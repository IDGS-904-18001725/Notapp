package com.example.notapp.data.strategy.storage

import com.example.notapp.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface StorageStrategy {
    suspend fun getNotes(): Flow<List<Note>>
    suspend fun getNote(id: String): Note?
    suspend fun upsert(note: Note): Result<Note>
    suspend fun delete(id: String): Result<Unit>
    suspend fun deleteAll(): Result<Unit>
}
