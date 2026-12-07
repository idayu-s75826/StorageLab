package com.example.storagelab

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class NotesDbHelper(context: Context) :
    SQLiteOpenHelper(context, "task11_notes.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE notes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                content TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // Database upgrade logic will be added when needed.
    }

    fun insertNote(title: String, content: String): Long {
        val values = ContentValues().apply {
            put("title", title)
            put("content", content)
        }

        return writableDatabase.insert("notes", null, values)
    }

    fun getAllNotes(): List<String> {
        val notes = mutableListOf<String>()

        readableDatabase.rawQuery(
            "SELECT id, title, content FROM notes ORDER BY id DESC",
            null
        ).use { cursor ->

            while (cursor.moveToNext()) {
                val id = cursor.getInt(0)
                val title = cursor.getString(1)
                val content = cursor.getString(2)

                notes.add("$id. $title\n$content")
            }
        }

        return notes
    }

    fun searchNotes(title: String): List<String> {
        val notes = mutableListOf<String>()

        readableDatabase.rawQuery(
            "SELECT id, title, content FROM notes WHERE title LIKE ? ORDER BY id DESC",
            arrayOf("%$title%")
        ).use { cursor ->

            while (cursor.moveToNext()) {
                val id = cursor.getInt(0)
                val noteTitle = cursor.getString(1)
                val content = cursor.getString(2)

                notes.add("$id. $noteTitle\n$content")
            }
        }

        return notes
    }
}
