package com.example.notapp.ui.note_list

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notapp.data.strategy.sorter.SortType
import com.example.notapp.domain.model.Note
import com.example.notapp.ui.theme.DeleteButtonColor
import com.example.notapp.ui.theme.NoteCardBackground
import com.example.notapp.ui.theme.NoteCardBorder
import com.example.notapp.ui.theme.NoteContentColor
import com.example.notapp.ui.theme.NoteTitleColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(
    onNoteClick: (String?) -> Unit,
    viewModel: NoteListViewModel = hiltViewModel()
) {
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val currentSortType by viewModel.currentSortType.collectAsStateWithLifecycle()
    val isUsingRoomStorage by viewModel.isUsingRoomStorage.collectAsStateWithLifecycle()
    
    var showSortMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf<Note?>(null) }
    
    // Mostrar error si existe
    errorMessage?.let { error ->
        LaunchedEffect(error) {
            // Aquí podrías mostrar un SnackBar
            viewModel.clearError()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Notas") },
                actions = {
                    // Botón para cambiar estrategia de almacenamiento
                    IconButton(
                        onClick = { viewModel.toggleStorageStrategy() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Cambiar almacenamiento",
                            tint = if (isUsingRoomStorage) Color.Blue else Color.Gray
                        )
                    }
                    
                    // Menú de ordenamiento
                    Box {
                        IconButton(
                            onClick = { showSortMenu = true }
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Opciones de ordenamiento"
                            )
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            SortType.values().forEach { sortType ->
                                DropdownMenuItem(
                                    text = { Text(getSortTypeText(sortType)) },
                                    onClick = {
                                        viewModel.changeSortType(sortType)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNoteClick(null) }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar nota"
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (notes.isEmpty()) {
                Text(
                    text = "No hay notas. ¡Crea tu primera nota!",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notes) { note ->
                        NoteCard(
                            note = note,
                            onNoteClick = { onNoteClick(note.id) },
                            onDeleteClick = { showDeleteDialog = note }
                        )
                    }
                }
            }
        }
    }
    
    // Diálogo de confirmación para eliminar
    showDeleteDialog?.let { note ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Eliminar nota") },
            text = { Text("¿Estás seguro de que quieres eliminar esta nota?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteNote(note.id)
                        showDeleteDialog = null
                    }
                ) {
                    Text("Eliminar", color = DeleteButtonColor)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = null }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun NoteCard(
    note: Note,
    onNoteClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = NoteCardBackground
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.foundation.BorderStroke(1.dp, NoteCardBorder).brush
        ),
        onClick = onNoteClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = note.title.ifEmpty { "Sin título" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NoteTitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NoteContentColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Creada: ${note.getFormattedCreatedAt()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NoteContentColor
                )
            }
            
            IconButton(
                onClick = onDeleteClick
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar nota",
                    tint = DeleteButtonColor
                )
            }
        }
    }
}

private fun getSortTypeText(sortType: SortType): String {
    return when (sortType) {
        SortType.CREATION_DATE -> "Por fecha de creación"
        SortType.TITLE -> "Por título"
        SortType.LAST_MODIFIED -> "Por última edición"
    }
}
