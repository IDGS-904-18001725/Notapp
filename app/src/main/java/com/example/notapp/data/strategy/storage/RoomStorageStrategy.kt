package com.example.notapp.data.strategy.storage

import com.example.notapp.data.local.room.NoteDao
import com.example.notapp.data.local.room.NoteEntity
import com.example.notapp.domain.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomStorageStrategy @Inject constructor(
    private val noteDao: NoteDao
) : StorageStrategy {
    
    override suspend fun getNotes(): Flow<List<Note>> {
        return noteDao.getAllNotes().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }
    
    override suspend fun getNote(id: String): Note? {
        return noteDao.getNoteById(id)?.toDomainModel()
    }
    
    override suspend fun upsert(note: Note): Result<Note> {
        return try {
            val entity = NoteEntity.fromDomainModel(note)
            noteDao.insertNote(entity)
            Result.success(note)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun delete(id: String): Result<Unit> {
        return try {
            noteDao.deleteNoteById(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun deleteAll(): Result<Unit> {
        return try {
            noteDao.deleteAllNotes()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
