package com.example.notapp.ui.note_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notapp.data.di.JsonFileStorage
import com.example.notapp.data.di.RoomStorage
import com.example.notapp.data.di.SortByCreationDate
import com.example.notapp.data.di.SortByLastModified
import com.example.notapp.data.di.SortByTitle
import com.example.notapp.data.repository.NotesRepository
import com.example.notapp.data.strategy.sorter.SortStrategy
import com.example.notapp.data.strategy.sorter.SortType
import com.example.notapp.data.strategy.storage.StorageStrategy
import com.example.notapp.domain.model.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteListViewModel @Inject constructor(
    private val repository: NotesRepository,
    @RoomStorage private val roomStorageStrategy: StorageStrategy,
    @JsonFileStorage private val jsonFileStorageStrategy: StorageStrategy,
    @SortByCreationDate private val sortByCreationDateStrategy: SortStrategy,
    @SortByTitle private val sortByTitleStrategy: SortStrategy,
    @SortByLastModified private val sortByLastModifiedStrategy: SortStrategy
) : ViewModel() {
    
    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _currentSortType = MutableStateFlow(SortType.CREATION_DATE)
    val currentSortType: StateFlow<SortType> = _currentSortType.asStateFlow()
    
    private val _isUsingRoomStorage = MutableStateFlow(true)
    val isUsingRoomStorage: StateFlow<Boolean> = _isUsingRoomStorage.asStateFlow()
    
    init {
        setupRepository()
        loadNotes()
    }
    
    private fun setupRepository() {
        // Configurar estrategia de almacenamiento por defecto (Room)
        repository.setStorageStrategy(roomStorageStrategy)
        repository.setSortStrategy(sortByCreationDateStrategy)
    }
    
    fun loadNotes() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                repository.getNotes().collect { notesList ->
                    _notes.value = notesList
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar las notas: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    
    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            try {
                val result = repository.deleteNote(noteId)
                if (result.isFailure) {
                    _errorMessage.value = "Error al eliminar la nota: ${result.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error al eliminar la nota: ${e.message}"
            }
        }
    }
    
    fun changeSortType(sortType: SortType) {
        _currentSortType.value = sortType
        
        val strategy = when (sortType) {
            SortType.CREATION_DATE -> sortByCreationDateStrategy
            SortType.TITLE -> sortByTitleStrategy
            SortType.LAST_MODIFIED -> sortByLastModifiedStrategy
        }
        
        repository.setSortStrategy(strategy)
        loadNotes()
    }
    
    fun toggleStorageStrategy() {
        _isUsingRoomStorage.value = !_isUsingRoomStorage.value
        
        val strategy = if (_isUsingRoomStorage.value) {
            roomStorageStrategy
        } else {
            jsonFileStorageStrategy
        }
        
        repository.setStorageStrategy(strategy)
        loadNotes()
    }
    
    fun clearError() {
        _errorMessage.value = null
    }
}
