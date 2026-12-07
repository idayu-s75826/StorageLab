package com.example.storagelab

import android.content.ContentValues
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask7Binding

class Task7Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask7Binding

    private val helper by lazy { DbHelper(this) }
    private val db by lazy { helper.writableDatabase }

    private fun show(msg: String) {
        b.tvOutput.append("\n$msg")
        Log.d("LAB", msg)
    }

    private fun listStudents() {
        b.tvOutput.text = "Student Records:"

        db.rawQuery(
            "SELECT id, name, email FROM students ORDER BY id",
            null
        ).use { c ->

            show("--- ${c.count} rows ---")

            while (c.moveToNext()) {
                show(
                    "${c.getInt(0)} | ${c.getString(1)} | ${c.getString(2)}"
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask7Binding.inflate(layoutInflater)
        setContentView(b.root)

        // STEP 3: Create / Insert
        b.btnInsert.setOnClickListener {
            val cv = ContentValues().apply {
                put("name", b.etName.text.toString())
                put("email", b.etEmail.text.toString())
            }

            val rowId = db.insert("students", null, cv)

            show(
                if (rowId == -1L) {
                    "Insert failed"
                } else {
                    "New row, id = $rowId"
                }
            )
        }

        // STEP 4: Read
        b.btnList.setOnClickListener {
            listStudents()
        }

        // STEP 5: Update

        b.btnUpdate.setOnClickListener {

            val email = b.etEmail.text.toString()
            val id = b.etId.text.toString()

            db.execSQL(
                "UPDATE students SET email = ? WHERE id = ?",
                arrayOf(email, id)
            )

            show("Update command executed")
        }

        // STEP 5: Delete
        b.btnDelete.setOnClickListener {
            val n = db.delete(
                "students",
                "id = ?",
                arrayOf(b.etId.text.toString())
            )

            show("$n rows deleted")
        }

        // INVESTIGATION 3: Unsafe search
        b.btnSearchUnsafe.setOnClickListener {
            val q = b.etName.text.toString()

            try {
                db.rawQuery(
                    "SELECT id, name FROM students WHERE name = '$q'",
                    null
                ).use { c ->
                    show("[unsafe] ${c.count} results")
                }
            } catch (e: SQLiteException) {
                show("Unsafe search error: ${e.message}")
            }
        }

        // INVESTIGATION 3: Safe search
        b.btnSearchSafe.setOnClickListener {
            val q = b.etName.text.toString()

            db.rawQuery(
                "SELECT id, name FROM students WHERE name = ?",
                arrayOf(q)
            ).use { c ->
                show("[safe] ${c.count} results")
            }
        }


        b.btnReplace.setOnClickListener {

            val id = b.etId.text.toString().toIntOrNull()

            if (id == null) {
                show("Enter a valid student ID")
                return@setOnClickListener
            }

            val cv = ContentValues().apply {
                put("id", id)
                put("name", b.etName.text.toString())
                put("email", b.etEmail.text.toString())
            }

            val rowId = db.replace("students", null, cv)

            show(
                if (rowId == -1L) {
                    "Replace failed"
                } else {
                    "Replaced row, id = $rowId"
                }
            )
        }

    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}
