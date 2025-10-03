package com.example.notapp.domain.model

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class Note(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    companion object {
        fun create(
            title: String,
            content: String
        ): Note {
            val now = LocalDateTime.now()
            return Note(
                id = generateId(),
                title = title,
                content = content,
                createdAt = now,
                updatedAt = now
            )
        }
        
        private fun generateId(): String {
            return System.currentTimeMillis().toString()
        }
    }
    
    fun update(
        title: String = this.title,
        content: String = this.content
    ): Note {
        return this.copy(
            title = title,
            content = content,
            updatedAt = LocalDateTime.now()
        )
    }
    
    fun getFormattedCreatedAt(): String {
        return createdAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
    }
    
    fun getFormattedUpdatedAt(): String {
        return updatedAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
    }
}
