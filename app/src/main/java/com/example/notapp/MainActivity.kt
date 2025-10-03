package com.example.notapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.notapp.ui.note_edit.NoteEditScreen
import com.example.notapp.ui.note_list.NoteListScreen
import com.example.notapp.ui.theme.NotappTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NotappTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NotesApp()
                }
            }
        }
    }
}

@Composable
fun NotesApp() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = "note_list"
    ) {
        composable("note_list") {
            NoteListScreen(
                onNoteClick = { noteId ->
                    if (noteId != null) {
                        navController.navigate("note_edit/$noteId")
                    } else {
                        navController.navigate("note_edit/new")
                    }
                }
            )
        }
        
        composable("note_edit/{noteId}") { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")
            val actualNoteId = if (noteId == "new") null else noteId
            
            NoteEditScreen(
                noteId = actualNoteId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}