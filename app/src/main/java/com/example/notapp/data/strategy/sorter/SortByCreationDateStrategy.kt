package com.example.notapp.data.strategy.sorter

import com.example.notapp.domain.model.Note

class SortByCreationDateStrategy : SortStrategy {
    override fun sort(notes: List<Note>): List<Note> {
        return notes.sortedByDescending { it.createdAt }
    }
}
