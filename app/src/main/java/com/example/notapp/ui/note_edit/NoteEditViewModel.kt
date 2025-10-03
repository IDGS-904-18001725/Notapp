package com.example.notapp.ui.note_edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notapp.data.repository.NotesRepository
import com.example.notapp.domain.model.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteEditViewModel @Inject constructor(
    private val repository: NotesRepository
) : ViewModel() {
    
    private val _note = MutableStateFlow<Note?>(null)
    val note: StateFlow<Note?> = _note.asStateFlow()
    
    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()
    
    private val _content = MutableStateFlow("")
    val content: StateFlow<String> = _content.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _isSaved = MutableStateFlow(false)
    val isSaved: StateFlow<Boolean> = _isSaved.asStateFlow()
    
    fun loadNote(noteId: String?) {
        if (noteId == null) {
            // Crear nueva nota
            _note.value = null
            _title.value = ""
            _content.value = ""
            return
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val loadedNote = repository.getNote(noteId)
                _note.value = loadedNote
                _title.value = loadedNote?.title ?: ""
                _content.value = loadedNote?.content ?: ""
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar la nota: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun updateTitle(title: String) {
        _title.value = title
    }
    
    fun updateContent(content: String) {
        _content.value = content
    }
    
    fun saveNote() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                val noteToSave = if (_note.value != null) {
                    // Actualizar nota existente
                    _note.value!!.update(
                        title = _title.value,
                        content = _content.value
                    )
                } else {
                    // Crear nueva nota
                    Note.create(
                        title = _title.value,
                        content = _content.value
                    )
                }
                
                val result = repository.saveNote(noteToSave)
                if (result.isSuccess) {
                    _isSaved.value = true
                } else {
                    _errorMessage.value = "Error al guardar la nota: ${result.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error al guardar la nota: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun clearError() {
        _errorMessage.value = null
    }
    
    fun resetSavedState() {
        _isSaved.value = false
    }
}
