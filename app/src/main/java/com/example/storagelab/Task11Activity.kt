package com.example.storagelab

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.storagelab.databinding.ActivityTask11Binding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class Task11Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask11Binding

    private val helper by lazy {
        NotesDbHelper(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask11Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Save note
        b.btnSave.setOnClickListener {

            val title = b.etTitle.text.toString().trim()
            val content = b.etText.text.toString().trim()

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(
                    this,
                    "Enter the title and content",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val result = withContext(Dispatchers.IO) {
                    helper.insertNote(title, content)
                }

                b.tvOutput.text = if (result != -1L) {
                    "Note saved successfully. ID: $result"
                } else {
                    "Failed to save note"
                }

                b.etTitle.text.clear()
                b.etText.text.clear()
            }
        }

        // View notes or search by title
        b.btnView.setOnClickListener {

            val searchTitle = b.etTitle.text.toString().trim()

            lifecycleScope.launch {
                val notes = withContext(Dispatchers.IO) {
                    if (searchTitle.isEmpty()) {
                        helper.getAllNotes()
                    } else {
                        helper.searchNotes(searchTitle)
                    }
                }

                b.tvOutput.text = if (notes.isEmpty()) {
                    "No notes found"
                } else {
                    notes.joinToString("\n\n")
                }
            }
        }

        // Export notes to private internal storage
        b.btnExport.setOnClickListener {

            val title = b.etTitle.text.toString().trim()
            val content = b.etText.text.toString().trim()

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(
                    this,
                    "Enter the title and content to export",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {

                val filePath = withContext(Dispatchers.IO) {
                    val file = File(filesDir, "notes.txt")

                    file.outputStream().use { output ->
                        output.write(
                            "Title: $title\nContent: $content".toByteArray()
                        )
                    }

                    file.absolutePath
                }

                b.tvOutput.text =
                    "Note exported to private storage:\n$filePath"
            }
        }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}