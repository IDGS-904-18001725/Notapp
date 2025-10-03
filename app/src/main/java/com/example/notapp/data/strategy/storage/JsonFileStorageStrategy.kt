package com.example.notapp.data.strategy.storage

import com.example.notapp.data.local.file.JsonFileManager
import com.example.notapp.domain.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JsonFileStorageStrategy @Inject constructor(
    private val jsonFileManager: JsonFileManager
) : StorageStrategy {
    
    private var notesCache: List<Note> = emptyList()
    
    override suspend fun getNotes(): Flow<List<Note>> = flow {
        notesCache = jsonFileManager.readNotes()
        emit(notesCache)
    }
    
    override suspend fun getNote(id: String): Note? {
        return notesCache.find { it.id == id }
    }
    
    override suspend fun upsert(note: Note): Result<Note> {
        return try {
            val updatedNotes = if (notesCache.any { it.id == note.id }) {
                notesCache.map { if (it.id == note.id) note else it }
            } else {
                notesCache + note
            }
            
            val result = jsonFileManager.writeNotes(updatedNotes)
            if (result.isSuccess) {
                notesCache = updatedNotes
                Result.success(note)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Error writing to file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun delete(id: String): Result<Unit> {
        return try {
            val updatedNotes = notesCache.filter { it.id != id }
            val result = jsonFileManager.writeNotes(updatedNotes)
            if (result.isSuccess) {
                notesCache = updatedNotes
                Result.success(Unit)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Error writing to file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun deleteAll(): Result<Unit> {
        return try {
            val result = jsonFileManager.writeNotes(emptyList())
            if (result.isSuccess) {
                notesCache = emptyList()
                Result.success(Unit)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Error writing to file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
