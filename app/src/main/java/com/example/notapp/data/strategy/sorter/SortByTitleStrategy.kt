package com.example.notapp.data.strategy.sorter

import com.example.notapp.domain.model.Note

class SortByTitleStrategy : SortStrategy {
    override fun sort(notes: List<Note>): List<Note> {
        return notes.sortedBy { it.title.lowercase() }
    }
}
