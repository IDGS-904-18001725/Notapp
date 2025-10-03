package com.example.notapp.data.strategy.sorter

import com.example.notapp.domain.model.Note

interface SortStrategy {
    fun sort(notes: List<Note>): List<Note>
}

enum class SortType {
    CREATION_DATE,
    TITLE,
    LAST_MODIFIED
}
