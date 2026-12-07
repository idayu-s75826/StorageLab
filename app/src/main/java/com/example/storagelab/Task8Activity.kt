package com.example.storagelab

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask8Binding
import android.widget.ArrayAdapter
import android.database.sqlite.SQLiteException

class Task8Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask8Binding

    private val helper by lazy { DbHelper(this) }
    private val db by lazy { helper.writableDatabase }

    private fun show(msg: String) {
        b.tvOutput.append("\n$msg")
        Log.d("LAB", msg)
    }

    // STEP 1: Insert sample data if the table is empty
    private fun seedIfEmpty() {

        val empty = db.rawQuery(
            "SELECT COUNT(*) FROM students",
            null
        ).use {
            it.moveToFirst() && it.getInt(0) == 0
        }

        if (!empty) return

        listOf(
            "Bart" to "bart@fox.com",
            "Milhouse" to "milhouse@fox.com",
            "Lisa" to "lisa@fox.com",
            "Ralph" to "ralph@fox.com"
        ).forEach { (name, email) ->

            val values = android.content.ContentValues().apply {
                put("name", name)
                put("email", email)
            }

            db.insert("students", null, values)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask8Binding.inflate(layoutInflater)
        setContentView(b.root)

        seedIfEmpty()

        // STEP 2: Standard Cursor loop
        b.btnLoop.setOnClickListener {

            b.tvOutput.text = "Cursor Loop:"

            val cr = db.rawQuery(
                "SELECT id, email FROM students",
                null
            )

            cr.use {
                if (it.moveToFirst()) {

                    do {
                        val id = it.getInt(
                            it.getColumnIndexOrThrow("id")
                        )

                        val email = it.getString(
                            it.getColumnIndexOrThrow("email")
                        )

                        show("$id: $email")

                    } while (it.moveToNext())

                } else {
                    show("No rows")
                }
            }
        }

        // STEP 3: Trace Cursor position
        b.btnTrace.setOnClickListener {

            b.tvOutput.text = "Cursor Trace:"

            db.rawQuery(
                "SELECT id, email FROM students",
                null
            ).use { c ->

                show("count=${c.count} pos=${c.position} beforeFirst=${c.isBeforeFirst}")

                show("moveToFirst=${c.moveToFirst()} pos=${c.position} isFirst=${c.isFirst}")

                show("moveToLast=${c.moveToLast()} pos=${c.position} isLast=${c.isLast}")

                show(
                    "moveToPosition(2)=${c.moveToPosition(2)} " +
                            "email=${c.getString(1)}"
                )

                show(
                    "moveToPosition(99)=${c.moveToPosition(99)} " +
                            "pos=${c.position}"
                )

                show("column 0 name = ${c.getColumnName(0)}")
            }
        }

        // STEP 4: Deliberately cause Cursor errors
        b.btnCrash.setOnClickListener {

            b.tvOutput.text = "Cursor Errors:"

            db.rawQuery(
                "SELECT id, email FROM students",
                null
            ).use { c ->

                try {
                    show(c.getString(1))

                } catch (e: Exception) {
                    show("${e.javaClass.simpleName}: ${e.message}")
                }

                try {
                    c.getColumnIndexOrThrow("nama")

                } catch (e: Exception) {
                    show("${e.javaClass.simpleName}: ${e.message}")
                }
            }
        }


        b.btnQuery.setOnClickListener {

            b.tvOutput.text = "Query Results:"

            db.query(
                "students",
                arrayOf("id", "email"),
                "name LIKE ?",
                arrayOf("L%"),
                null,
                null,
                "id DESC"
            ).use { c ->

                show("Total results: ${c.count}")

                while (c.moveToNext()) {
                    val id = c.getInt(
                        c.getColumnIndexOrThrow("id")
                    )

                    val email = c.getString(
                        c.getColumnIndexOrThrow("email")
                    )

                    show("$id: $email")
                }
            }
        }


        b.btnReverse.setOnClickListener {

            b.tvOutput.text = "Reverse Cursor Results:"

            db.rawQuery(
                "SELECT id, email FROM students",
                null
            ).use { c ->

                if (c.moveToLast()) {

                    do {
                        val id = c.getInt(0)
                        val email = c.getString(1)

                        show("$id: $email")

                    } while (c.moveToPrevious())

                } else {
                    show("No rows")
                }
            }
        }


        b.btnSearch.setOnClickListener {

            b.tvOutput.text = "Empty Result Test:"

            db.rawQuery(
                "SELECT id, email FROM students WHERE name LIKE 'Z%'",
                null
            ).use { c ->

                show("Count: ${c.count}")

                val first = c.moveToFirst()

                show("moveToFirst(): $first")

                if (first) {
                    do {
                        show("${c.getInt(0)}: ${c.getString(1)}")
                    } while (c.moveToNext())
                } else {
                    show("No rows found")
                }
            }
        }

    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}
