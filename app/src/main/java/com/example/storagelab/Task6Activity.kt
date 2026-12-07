package com.example.storagelab

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask6Binding

class Task6Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask6Binding
    private lateinit var db: SQLiteDatabase

    private var databaseDeleted = false

    private fun show(msg: String) {
        b.tvOutput.append("\n$msg")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask6Binding.inflate(layoutInflater)
        setContentView(b.root)

        // STEP 1: Open or create the database
        db = openOrCreateDatabase("school", MODE_PRIVATE, null)

        // STEP 2: Create students table
        b.btnCreate.setOnClickListener {
            try {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS students (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "name TEXT, email TEXT)"
                )

                show("Table students is ready")

            } catch (e: SQLiteException) {
                show("Error: ${e.message}")
            }
        }

        // STEP 3: Insert four students

        b.btnInsert.setOnClickListener {
            try {
                db.beginTransaction()

                try {
                    db.execSQL(
                        "INSERT INTO students (name, email) " +
                                "VALUES ('Bart', 'bart@fox.com')"
                    )

                    db.execSQL(
                        "INSERT INTO students (name, email) " +
                                "VALUES ('Milhouse', 'milhouse@fox.com')"
                    )

                    db.execSQL(
                        "INSERT INTO students (name, email) " +
                                "VALUES ('Lisa', 'lisa@fox.com')"
                    )

                    db.execSQL(
                        "INSERT INTO students (name, email) " +
                                "VALUES ('Ralph', 'ralph@fox.com')"
                    )

                    db.setTransactionSuccessful()

                } finally {
                    db.endTransaction()
                }

                show("4 rows inserted successfully")

            } catch (e: SQLiteException) {
                show("Transaction failed: ${e.message}")
            }
        }


        // STEP 4: Count students
        b.btnCount.setOnClickListener {
            if (databaseDeleted || !db.isOpen) {
                show("Database is closed. Reopen the app to create it again.")
                return@setOnClickListener
            }

            try {
                db.rawQuery(
                    "SELECT COUNT(*) FROM students",
                    null
                ).use { c ->
                    if (c.moveToFirst()) {
                        show("Row count: ${c.getInt(0)}")
                    }
                }

            } catch (e: SQLiteException) {
                show("Error: ${e.message}")
            }
        }

        // MODIFICATION A: Broken SQL
        b.btnBad.setOnClickListener {
            try {
                db.execSQL("CREATE TABLE x (id INTEGER)")

            } catch (e: SQLiteException) {
                show("SQL Error: ${e.message}")
            }
        }

        // MODIFICATION C: Delete database
        b.btnDrop.setOnClickListener {
            if (db.isOpen) {
                db.close()
            }

            val deleted = deleteDatabase("school")
            databaseDeleted = true

            show("Database deleted: $deleted")
        }
    }

    override fun onDestroy() {
        if (::db.isInitialized && db.isOpen) {
            db.close()
        }

        super.onDestroy()
    }
}
