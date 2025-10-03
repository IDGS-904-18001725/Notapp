package com.example.notapp.data.local.file

import android.content.Context
import com.example.notapp.domain.model.Note
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JsonFileManager @Inject constructor(
    private val context: Context
) {
    private val fileName = "notes.json"
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
    
    private fun getNotesFile(): File {
        return File(context.filesDir, fileName)
    }
    
    suspend fun readNotes(): List<Note> = withContext(Dispatchers.IO) {
        try {
            val file = getNotesFile()
            if (!file.exists()) {
                return@withContext emptyList<Note>()
            }
            
            val jsonString = file.readText()
            val jsonArray = JSONArray(jsonString)
            val notes = mutableListOf<Note>()
            
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val note = Note(
                    id = jsonObject.getString("id"),
                    title = jsonObject.getString("title"),
                    content = jsonObject.getString("content"),
                    createdAt = LocalDateTime.parse(jsonObject.getString("createdAt"), formatter),
                    updatedAt = LocalDateTime.parse(jsonObject.getString("updatedAt"), formatter)
                )
                notes.add(note)
            }
            
            notes
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun writeNotes(notes: List<Note>): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val jsonArray = JSONArray()
            notes.forEach { note ->
                val jsonObject = JSONObject().apply {
                    put("id", note.id)
                    put("title", note.title)
                    put("content", note.content)
                    put("createdAt", note.createdAt.format(formatter))
                    put("updatedAt", note.updatedAt.format(formatter))
                }
                jsonArray.put(jsonObject)
            }
            
            val file = getNotesFile()
            file.writeText(jsonArray.toString())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
