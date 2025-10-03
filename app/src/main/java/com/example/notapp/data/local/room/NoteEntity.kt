package com.example.notapp.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.notapp.domain.model.Note
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val content: String,
    val createdAt: String,
    val updatedAt: String
) {
    fun toDomainModel(): Note {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        return Note(
            id = id,
            title = title,
            content = content,
            createdAt = LocalDateTime.parse(createdAt, formatter),
            updatedAt = LocalDateTime.parse(updatedAt, formatter)
        )
    }
    
    companion object {
        fun fromDomainModel(note: Note): NoteEntity {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
            return NoteEntity(
                id = note.id,
                title = note.title,
                content = note.content,
                createdAt = note.createdAt.format(formatter),
                updatedAt = note.updatedAt.format(formatter)
            )
        }
    }
}
